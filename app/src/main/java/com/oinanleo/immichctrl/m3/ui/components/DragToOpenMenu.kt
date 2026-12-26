package com.oinanleo.immichctrl.m3.ui.components

import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.ContextThemeWrapper
import android.view.View
import androidx.appcompat.widget.PopupMenu
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorNode
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.Density
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView

/**
 * 原生 PopupMenu 的菜单项模型：Item 是可点击项，Divider 是分隔线。
 * 用于 Drag-to-Open 手势（Android 14+ 按住拖动选择，低版本回退为普通点击）。
 */
sealed interface MenuEntry {
    data class Item(
        val label: String,
        val onClick: () -> Unit,
        val error: Boolean = false,
        val checked: Boolean? = null,
        val icon: ImageVector? = null,
    ) : MenuEntry
    data object Divider : MenuEntry
}

/**
 * 用原生 PopupMenu 承载菜单，锚点是一个透明的原生 View，覆盖在 [content]（视觉按钮）之上，
 * 通过 PopupMenuCompat.getDragToOpenListener 实现按住拖动打开；API < 34 回退为点击打开。
 *
 * [content] 里的按钮只负责视觉（触摸被上方透明锚点拦截，onClick 不会触发）。
 */
private fun ImageVector.toBitmapDrawable(context: android.content.Context): BitmapDrawable {
    val density = Density(context)
    val w = with(density) { defaultWidth.toPx() }.toInt().coerceAtLeast(1)
    val h = with(density) { defaultHeight.toPx() }.toInt().coerceAtLeast(1)
    val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    val sx = w / viewportWidth
    val sy = h / viewportHeight
    fun toAndroidPath(pathData: List<PathNode>): android.graphics.Path {
        val p = android.graphics.Path()
        var cx = 0f; var cy = 0f
        pathData.forEach { node ->
            when (node) {
                is PathNode.MoveTo -> { p.moveTo(node.x * sx, node.y * sy); cx = node.x; cy = node.y }
                is PathNode.RelativeMoveTo -> { cx += node.dx; cy += node.dy; p.moveTo(cx * sx, cy * sy) }
                is PathNode.LineTo -> { p.lineTo(node.x * sx, node.y * sy); cx = node.x; cy = node.y }
                is PathNode.RelativeLineTo -> { cx += node.dx; cy += node.dy; p.lineTo(cx * sx, cy * sy) }
                is PathNode.HorizontalTo -> { p.lineTo(node.x * sx, cy * sy); cx = node.x }
                is PathNode.RelativeHorizontalTo -> { cx += node.dx; p.lineTo(cx * sx, cy * sy) }
                is PathNode.VerticalTo -> { p.lineTo(cx * sx, node.y * sy); cy = node.y }
                is PathNode.RelativeVerticalTo -> { cy += node.dy; p.lineTo(cx * sx, cy * sy) }
                is PathNode.CurveTo -> { p.cubicTo(node.x1 * sx, node.y1 * sy, node.x2 * sx, node.y2 * sy, node.x3 * sx, node.y3 * sy); cx = node.x3; cy = node.y3 }
                is PathNode.RelativeCurveTo -> { p.rCubicTo(node.dx1 * sx, node.dy1 * sy, node.dx2 * sx, node.dy2 * sy, node.dx3 * sx, node.dy3 * sy); cx += node.dx3; cy += node.dy3 }
                is PathNode.ReflectiveCurveTo -> { p.rCubicTo(0f, 0f, node.x1 * sx, node.y1 * sy, node.x2 * sx, node.y2 * sy); cx += node.x2; cy += node.y2 }
                is PathNode.RelativeReflectiveCurveTo -> { p.rCubicTo(0f, 0f, node.dx1 * sx, node.dy1 * sy, node.dx2 * sx, node.dy2 * sy); cx += node.dx2; cy += node.dy2 }
                is PathNode.QuadTo -> { p.quadTo(node.x1 * sx, node.y1 * sy, node.x2 * sx, node.y2 * sy); cx = node.x2; cy = node.y2 }
                is PathNode.RelativeQuadTo -> { p.rQuadTo(node.dx1 * sx, node.dy1 * sy, node.dx2 * sx, node.dy2 * sy); cx += node.dx2; cy += node.dy2 }
                is PathNode.Close -> p.close()
                else -> {}
            }
        }
        return p
    }
    fun drawNode(node: VectorNode) {
        when (node) {
            is VectorGroup -> node.forEach { drawNode(it) }
            is VectorPath -> {
                val path = toAndroidPath(node.pathData)
                (node.fill as? SolidColor)?.value?.let { color ->
                    val paint = android.graphics.Paint().apply {
                        isAntiAlias = true
                        style = android.graphics.Paint.Style.FILL
                        this.color = color.toArgb()
                        alpha = (node.fillAlpha * 255).toInt().coerceIn(0, 255)
                    }
                    canvas.drawPath(path, paint)
                }
                (node.stroke as? SolidColor)?.value?.let { color ->
                    val sw = node.strokeLineWidth
                    if (sw > 0f) {
                        val paint = android.graphics.Paint().apply {
                            isAntiAlias = true
                            style = android.graphics.Paint.Style.STROKE
                            this.color = color.toArgb()
                            strokeWidth = sw * sx
                            alpha = (node.strokeAlpha * 255).toInt().coerceIn(0, 255)
                        }
                        canvas.drawPath(path, paint)
                    }
                }
            }
        }
    }
    drawNode(root)
    return BitmapDrawable(context.resources, bitmap)
}

@Composable
fun DragToOpenMenu(
    entries: List<MenuEntry>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val context = LocalContext.current
    // Material3 动态色完整主题：Android 12+ 跟随壁纸取色，低版本回退到 Material3 基线色。
    // parent 链最终到 AppCompat，PopupMenu 能正常渲染。
    val themed = remember(context) {
        ContextThemeWrapper(context, com.google.android.material.R.style.Theme_Material3_DynamicColors_DayNight)
    }
    val anchor = remember { View(context) }
    val popup = remember(themed, anchor) {
        PopupMenu(themed, anchor).apply {
            // 原生 PopupMenu 默认不显示 MenuItem 图标，反射强制显示（否则 icon 看不到）
            try {
                val field = PopupMenu::class.java.getDeclaredField("mPopup")
                field.isAccessible = true
                val helper = field.get(this)
                val method = helper.javaClass.getDeclaredMethod("setForceShowIcon", Boolean::class.javaPrimitiveType)
                method.isAccessible = true
                method.invoke(helper, true)
            } catch (_: Throwable) {}
        }
    }
    val errorColor = MaterialTheme.colorScheme.error.toArgb()
    val iconDrawables = remember(entries, context) {
        entries.mapIndexed { i, e ->
            i to ((e as? MenuEntry.Item)?.icon?.let { it.toBitmapDrawable(context) })
        }.toMap()
    }

    LaunchedEffect(entries, errorColor) {
        popup.menu.clear()
        entries.forEachIndexed { i, e ->
            when (e) {
                is MenuEntry.Item -> {
                    val mi = popup.menu.add(android.view.Menu.NONE, i, i, e.label)
                    iconDrawables[i]?.let { mi.icon = it }
                    if (e.error) {
                        val sp = SpannableString(e.label)
                        sp.setSpan(ForegroundColorSpan(errorColor), 0, e.label.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                        mi.title = sp
                    }
                    if (e.checked != null) {
                        mi.isCheckable = true
                        mi.isChecked = e.checked
                    }
                }
                MenuEntry.Divider -> popup.menu.add(android.view.Menu.NONE, i, i, "").isEnabled = false
            }
        }
        popup.setOnMenuItemClickListener { mi ->
            val e = entries.getOrNull(mi.itemId)
            if (e is MenuEntry.Item) { e.onClick(); true } else false
        }
    }

    DisposableEffect(anchor, popup, enabled) {
        anchor.isClickable = enabled
        if (enabled) {
            anchor.setOnClickListener { popup.show() }
            anchor.setOnTouchListener(popup.getDragToOpenListener())
        }
        onDispose {
            anchor.setOnTouchListener(null)
            anchor.setOnClickListener(null)
        }
    }

    Box(modifier) {
        content()
        AndroidView(
            factory = { anchor },
            modifier = Modifier.matchParentSize(),
        )
    }
}
