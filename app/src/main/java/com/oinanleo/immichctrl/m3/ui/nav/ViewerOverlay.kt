package com.oinanleo.immichctrl.m3.ui.nav

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.zIndex
import androidx.navigation.NavHostController
import coil3.compose.AsyncImagePainter
import coil3.compose.asPainter
import coil3.compose.rememberAsyncImagePainter
import coil3.imageLoader
import coil3.memory.MemoryCache
import coil3.request.ImageRequest
import com.oinanleo.immichctrl.m3.container
import com.oinanleo.immichctrl.m3.ui.viewer.ViewerScreen
import kotlin.math.max
import kotlin.math.min
import kotlinx.coroutines.launch
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState

/** 打开的大图状态。entered=true 表示飞入已到位：从编辑器/幻灯片返回时据此不重播飞入。 */
@Stable
data class ViewerState(
    val source: String,
    val index: Int,
    val assetId: String,
    val hostEntryId: String?,
    val token: Long,
    val entered: Boolean = false,
)

private val ViewerStateSaver = listSaver<MutableState<ViewerState?>, Any>(
    save = { s ->
        val v = s.value
        if (v == null) listOf("", 0, "", "", 0L, false)
        else listOf(v.source, v.index, v.assetId, v.hostEntryId ?: "", v.token, v.entered)
    },
    restore = { l ->
        val source = l.getOrNull(0) as? String ?: ""
        mutableStateOf(
            if (source.isEmpty()) null
            else ViewerState(
                source = source,
                index = (l.getOrNull(1) as? Int) ?: 0,
                assetId = l.getOrNull(2) as? String ?: "",
                hostEntryId = (l.getOrNull(3) as? String)?.ifBlank { null },
                token = (l.getOrNull(4) as? Long) ?: 0L,
                entered = l.getOrNull(5) as? Boolean ?: false,
            ),
        )
    },
)

/** 打开/关闭大图覆盖层；翻页写回当前照片。 */
@Stable
class ViewerController(
    private val nav: NavHostController,
    private val state: MutableState<ViewerState?>,
) {
    val current: ViewerState? get() = state.value

    fun open(source: String, index: Int, assetId: String) {
        val entryId = nav.currentBackStackEntry?.id
        state.value = ViewerState(source, index, assetId, entryId, token = (state.value?.token ?: 0L) + 1L, entered = false)
    }

    /** 翻页后写回当前照片（返回时落回当前照片的格子）。 */
    fun setCurrent(index: Int, assetId: String) {
        state.value = state.value?.copy(index = index, assetId = assetId)
    }

    fun markEntered() {
        state.value = state.value?.copy(entered = true)
    }

    /** 飞回动画完成后真正移除覆盖层。 */
    fun dismiss() {
        state.value = null
    }
}

val LocalViewerController = staticCompositionLocalOf<ViewerController> { error("No ViewerController") }

/** 创建并跨配置/进程保存 ViewerController（应用锁解锁后恢复打开的大图）。 */
@Composable
fun rememberViewerController(nav: NavHostController): ViewerController {
    val state = rememberSaveable(saver = ViewerStateSaver) { mutableStateOf<ViewerState?>(null) }
    return remember(nav) { ViewerController(nav, state) }
}

/** 网格缩略图的 LayoutCoordinates 与缓存键，按 assetId 登记；打开/关闭时现取 Rect。 */
@Stable
class CellBounds {
    private val coords = mutableMapOf<String, LayoutCoordinates>()
    private val thumbKeys = mutableMapOf<String, String>()

    fun register(assetId: String, c: LayoutCoordinates, thumbKey: String) {
        coords[assetId] = c
        thumbKeys[assetId] = thumbKey
    }

    fun unregister(assetId: String) {
        coords.remove(assetId)
        thumbKeys.remove(assetId)
    }

    fun rect(assetId: String): Rect? =
        coords[assetId]?.let { Rect(it.positionInRoot(), it.size.toSize()) }

    fun thumbKey(assetId: String): String? = thumbKeys[assetId]
}

val LocalCellBounds = staticCompositionLocalOf<CellBounds> { error("No CellBounds") }

/**
 * 大图覆盖层：盖在 NavHost 之上，取代原来的 ViewerRoute 页面。
 * 底层 Canvas 只画黑底 + 飞行中的照片；上层 ViewerScreen 停稳后 alpha=1。
 */
@Composable
fun ViewerOverlay(controller: ViewerController, cellBounds: CellBounds, nav: NavHostController) {
    val state = controller.current ?: return
    // 当前导航条目不是打开 viewer 时的那个（进了编辑器/幻灯片），覆盖层整体隐藏；返回后恢复。
    val hostEntry = nav.currentBackStackEntry?.id
    if (hostEntry != null && hostEntry != state.hostEntryId) return

    key(state.token) {
        val scope = rememberCoroutineScope()

        val open = remember { Animatable(if (state.entered) 1f else 0f) }
        val peel = remember { Animatable(0f) }
        var closing by remember { mutableStateOf(false) }
        var direction by remember { mutableFloatStateOf(1f) }
        var startY by remember { mutableFloatStateOf(Float.NaN) }
        var dragY by remember { mutableFloatStateOf(0f) }

        val flight = spring(dampingRatio = 1f, stiffness = 700f, visibilityThreshold = 0.001f)

        if (!state.entered) {
            LaunchedEffect(Unit) {
                open.animateTo(1f, flight)
                controller.markEntered()
            }
        }

        val navState = rememberNavigationEventState(NavigationEventInfo.None, listOf(NavigationEventInfo.None))
        LaunchedEffect(navState) {
            snapshotFlow { navState.transitionState }.collect { st ->
                if (st is NavigationEventTransitionState.InProgress) {
                    val e = st.latestEvent
                    if (startY.isNaN()) startY = e.touchY
                    dragY = e.touchY - startY
                    direction = if (e.swipeEdge == NavigationEvent.EDGE_RIGHT) -1f else 1f
                    peel.snapTo(e.progress)
                }
            }
        }

        fun close() {
            if (closing) return
            closing = true
            scope.launch {
                open.animateTo(0f, flight)
                controller.dismiss()
            }
        }

        NavigationBackHandler(
            state = navState,
            isBackEnabled = !closing,
            onBackCancelled = {
                startY = Float.NaN
                scope.launch { peel.animateTo(0f, spring(stiffness = 600f, visibilityThreshold = 0.001f)) }
            },
            onBackCompleted = { close() },
        )

        // 关闭动画一开始就恢复系统栏（不等覆盖层销毁），网格据此不跳
        val view = LocalView.current
        LaunchedEffect(closing) {
            if (closing) {
                val w = (view.context as? android.app.Activity)?.window
                w?.let { androidx.core.view.WindowCompat.getInsetsController(it, view) }
                    ?.show(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            }
        }

        val flying by remember {
            derivedStateOf { closing || open.value < 0.999f || peel.value > 0f }
        }

        Box(Modifier.fillMaxSize()) {
            // 黑底层：始终画，黑底 alpha 随飞行进度连续渐变（停稳=1、手势→0.55、飞回→0），无切换
            Canvas(Modifier.fillMaxSize()) {
                val t = open.value
                val p = 1f - (1f - peel.value) * (1f - peel.value)
                drawRect(Color.Black, alpha = (t * (1f - 0.45f * p)).coerceIn(0f, 1f))
            }
            FlightCanvas(
                assetId = state.assetId,
                cell = cellBounds.rect(state.assetId),
                cellBounds = cellBounds,
                open = { open.value },
                peel = { peel.value },
                direction = { direction },
                dragY = { dragY },
                closing = closing,
                visible = flying,
            )
            Box(
                Modifier.fillMaxSize().graphicsLayer { alpha = if (flying) 0f else 1f },
            ) {
                ViewerScreen(
                    sourceKey = state.source,
                    startIndex = state.index,
                    startId = state.assetId,
                    onDismiss = { close() },
                    onCloseImmediate = { controller.dismiss() },
                    suppressVideo = flying,
                    onCurrentAsset = { index, id -> controller.setCurrent(index, id) },
                )
            }
        }
    }
}

/** 覆盖层底层 Canvas：只画黑底 + 飞行中的照片，全应用唯一画黑底的地方。 */
@Composable
private fun FlightCanvas(
    assetId: String,
    cell: Rect?,
    cellBounds: CellBounds,
    open: () -> Float,
    peel: () -> Float,
    direction: () -> Float,
    dragY: () -> Float,
    closing: Boolean,
    visible: Boolean,
) {
    if (cell == null || !visible) return
    val context = LocalContext.current
    val c = context.container
    val screen = LocalWindowInfo.current.containerSize
    val thumb = remember(assetId) {
        context.imageLoader.memoryCache
            ?.get(MemoryCache.Key(cellBounds.thumbKey(assetId) ?: "thumb-$assetId"))
            ?.image?.asPainter(context)
    }
    val full = rememberAsyncImagePainter(
        remember(assetId) {
            ImageRequest.Builder(context)
                .data(c.api.thumbnailUrl(assetId, "preview", null))
                .size(screen.width, screen.height)
                .build()
        }
    )
    var origin by remember { mutableStateOf(Offset.Zero) }

    Canvas(
        Modifier.fillMaxSize().zIndex(10f).onGloballyPositioned { origin = it.positionInRoot() },
    ) {
        val painter = if (closing) (thumb ?: full)
                      else if (full.state.value is AsyncImagePainter.State.Success) full
                      else thumb ?: full
        val image = painter.intrinsicSize.takeIf {
            it != Size.Unspecified && it.width > 0 && it.height > 0
        } ?: cell.size
        val target = cell.translate(-origin)

        val fitSize = image * min(size.width / image.width, size.height / image.height)
        val p = 1f - (1f - peel()) * (1f - peel())
        val peeledSize = fitSize * (1f - 0.12f * p)
        val peeledCenter = center + Offset(direction() * 24.dp.toPx() * p, dragY() * 0.15f * p)
        val peeled = Rect(peeledCenter - Offset(peeledSize.width / 2, peeledSize.height / 2), peeledSize)

        val t = open()
        val rect = lerp(target, peeled, t)

        val crop = max(rect.width / image.width, rect.height / image.height)
        val drawSize = image * crop
        clipRect(rect.left, rect.top, rect.right, rect.bottom) {
            translate(rect.center.x - drawSize.width / 2, rect.center.y - drawSize.height / 2) {
                with(painter) { draw(drawSize) }
            }
        }
    }
}
