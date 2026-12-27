package com.oinanleo.immichctrl.m3.ui.viewer

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.util.lerp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.oinanleo.immichctrl.m3.data.timeline.Sources
import com.oinanleo.immichctrl.m3.ui.components.AssetThumb
import kotlinx.coroutines.launch

/** 打开 viewer 覆盖层的状态（网格页面内，覆盖在网格之上）。 */
@Stable
class ViewerOverlayState {
    var open by mutableStateOf(false)
        private set
    var sourceKey by mutableStateOf("")
        private set
    var index by mutableIntStateOf(0)
        private set
    var assetId by mutableStateOf("")
        private set
    var thumbBounds by mutableStateOf<Rect?>(null)
        private set

    fun show(sourceKey: String, index: Int, assetId: String, thumbBounds: Rect?) {
        this.sourceKey = sourceKey
        this.index = index
        this.assetId = assetId
        this.thumbBounds = thumbBounds
        this.open = true
    }

    fun hide() { open = false }
}

@Composable
fun rememberViewerOverlayState() = remember { ViewerOverlayState() }

/** 全局 viewer 覆盖层状态（MainScaffold 提供，所有页面共享打开照片动画）。 */
val LocalViewerOverlay = staticCompositionLocalOf<ViewerOverlayState?> { null }

/**
 * 网格页面内的 viewer 覆盖层：黑底 + 照片从缩略图位置展开到全屏的打开动画，
 * 以及预测返回时跟手飞回缩略图 + 松手取消回弹（第 2 步）。
 */
@Composable
fun ViewerOverlay(state: ViewerOverlayState) {
    if (!state.open) return
    val source = Sources[state.sourceKey]
    val asset = source?.assetAt(state.index)

    // 打开动画：0 -> 1；结束后切到完整的 viewer 页面
    val openProgress = remember { Animatable(0f) }
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(state.open) {
        openProgress.snapTo(0f)
        shown = false
        openProgress.animateTo(1f, tween(280, easing = FastOutSlowInEasing))
        shown = true
    }

    // 预测返回：手势跟手驱动 backAnim，取消回弹、完成关闭
    val scope = rememberCoroutineScope()
    val navState = rememberNavigationEventState(
        NavigationEventInfo.None,
        listOf(NavigationEventInfo.None),
    )
    val backAnim = remember { Animatable(0f) }
    val transition = navState.transitionState
    LaunchedEffect(transition) {
        if (transition is NavigationEventTransitionState.InProgress) {
            backAnim.snapTo(transition.latestEvent.progress)
        }
    }
    NavigationBackHandler(
        state = navState,
        isBackEnabled = shown,
        onBackCancelled = { scope.launch { backAnim.animateTo(0f, tween(220, easing = FastOutSlowInEasing)) } },
        onBackCompleted = { state.hide() },
    )

    var windowOffset by remember { mutableStateOf(Offset.Zero) }
    BoxWithConstraints(Modifier.fillMaxSize().onGloballyPositioned { windowOffset = it.positionInWindow() }) {
        val winW = constraints.maxWidth.toFloat()
        val winH = constraints.maxHeight.toFloat()
        // 缩框保护：缩略图 bounds 无效(宽高<8px，如首帧未布局)时降级为全屏，避免 scale 塌缩成中央小块
        val tb = state.thumbBounds
        val start = if (tb != null && tb.width >= 8f && tb.height >= 8f) {
            // thumbBounds 是窗口坐标，减去本容器在窗口中的偏移得到本地坐标
            Rect(tb.left - windowOffset.x, tb.top - windowOffset.y, tb.right - windowOffset.x, tb.bottom - windowOffset.y)
        } else Rect(0f, 0f, winW, winH)
        val startW = (start.right - start.left).coerceAtLeast(1f)
        val startH = (start.bottom - start.top).coerceAtLeast(1f)
        val centerX = (start.left + start.right) / 2f
        val centerY = (start.top + start.bottom) / 2f

        // 黑底：预测返回时随 backAnim 淡出，露出后面的网格
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black)
                .graphicsLayer { alpha = (1f - backAnim.value * 2.5f).coerceIn(0.15f, 1f) },
        )

        if (shown) {
            // 完整 viewer；预测返回时整体从全屏缩回缩略图位置
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val p = backAnim.value
                        scaleX = lerp(1f, startW / winW, p)
                        scaleY = lerp(1f, startH / winH, p)
                        translationX = lerp(0f, centerX - winW / 2f, p)
                        translationY = lerp(0f, centerY - winH / 2f, p)
                    },
            ) {
                ViewerScreen(state.sourceKey, state.index, state.assetId, onDismiss = { state.hide() }, backProgress = { backAnim.value })
            }
        } else if (asset != null) {
            // 打开过渡层：缩略图从它原来的位置放大到全屏（保持 Crop）
            AssetThumb(
                asset,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val p = openProgress.value
                        scaleX = lerp(startW / winW, 1f, p)
                        scaleY = lerp(startH / winH, 1f, p)
                        translationX = lerp(centerX - winW / 2f, 0f, p)
                        translationY = lerp(centerY - winH / 2f, 0f, p)
                    },
                size = "preview",
                contentScale = ContentScale.Fit,
                background = Color.Transparent,
            )
        }
    }
}
