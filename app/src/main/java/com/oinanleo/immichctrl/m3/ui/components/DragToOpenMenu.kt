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
import androidx.compose.ui.graphics.vector.VectorPainter
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.AndroidCanvas
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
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
private fun ImageVector.asDrawable(context: android.content.Context): BitmapDrawable {
    val density = Density(context)
    val w = with(density) { defaultWidth.toPx() }.coerceAtLeast(1f).toInt()
    val h = with(density) { defaultHeight.toPx() }.coerceAtLeast(1f).toInt()
    val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val painter = VectorPainter(this)
    val drawScope = CanvasDrawScope()
    drawScope.draw(
        density = density,
        layoutDirection = LayoutDirection.Ltr,
        canvas = AndroidCanvas(bitmap),
        size = Size(w.toFloat(), h.toFloat()),
    ) {
        painter.draw(painter.intrinsicSize)
    }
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
    val popup = remember(themed, anchor) { PopupMenu(themed, anchor) }
    val errorColor = MaterialTheme.colorScheme.error.toArgb()
    val iconDrawables = remember(entries, context) {
        entries.mapIndexed { i, e ->
            i to ((e as? MenuEntry.Item)?.icon?.let { it.asDrawable(context) })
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
