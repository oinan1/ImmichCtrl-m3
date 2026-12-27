package com.oinanleo.immichctrl.m3.ui.viewer

import android.util.Log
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.util.lerp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.oinanleo.immichctrl.m3.ui.photos.LocalThumbBounds
import kotlinx.coroutines.launch

private const val TAG = "ViewerOverlay"
private const val BUILD_MARKER = "animfix-20261227-2"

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
        Log.w(TAG, "BUILD=$BUILD_MARKER show assetId=$assetId bounds=$thumbBounds")
    }

    fun hide() {
        open = false
        Log.w(TAG, "hide")
    }
}

@Composable
fun rememberViewerOverlayState() = remember { ViewerOverlayState() }

/** 全局 viewer 覆盖层状态（MainScaffold 提供，所有页面共享打开照片动画）。 */
val LocalViewerOverlay = staticCompositionLocalOf<ViewerOverlayState?> { null }

/** viewer 打开/关闭的生命周期阶段。 */
private enum class Phase { Opening, Shown, Closing, Fading }

/**
 * 网格页面内的 viewer 覆盖层：黑底 + 照片从缩略图位置展开到全屏、退出时缩回缩略图。
 * 全程渲染同一个 ViewerScreen（顶底栏因此在打开动画里同步淡入），
 * 用同一个 graphicsLayer 做「打开展开 / 预测返回缩回」，避免进场退场坐标不一致。
 */
@Composable
fun ViewerOverlay(state: ViewerOverlayState) {
    if (!state.open) return
    // 网格记录的缩略图窗口位置（翻页后用于缩回到「当前照片」的位置）
    val thumbMap = LocalThumbBounds.current

    val scope = rememberCoroutineScope()
    val openProgress = remember { Animatable(0f) }
    val backAnim = remember { Animatable(0f) }
    val blackFade = remember { Animatable(0f) }
    var phase by remember { mutableStateOf(Phase.Opening) }
    var currentAssetId by remember { mutableStateOf(state.assetId) }

    LaunchedEffect(state.open) {
        phase = Phase.Opening
        currentAssetId = state.assetId
        openProgress.snapTo(0f)
        backAnim.snapTo(0f)
        blackFade.snapTo(0f)
        openProgress.animateTo(1f, tween(300, easing = FastOutSlowInEasing))
        phase = Phase.Shown
        Log.w(TAG, "opened")
    }

    // 关闭：从当前位置连续缩回缩略图（250ms）→ 黑底淡出（250ms）→ 移除
    fun close() {
        if (phase == Phase.Closing || phase == Phase.Fading) return
        Log.w(TAG, "close backAnim=${backAnim.value} currentAssetId=$currentAssetId state.assetId=${state.assetId}")
        scope.launch {
            phase = Phase.Closing
            backAnim.animateTo(1f, tween(250, easing = FastOutSlowInEasing))
            phase = Phase.Fading
            blackFade.animateTo(1f, tween(250))
            state.hide()
        }
    }

    // 预测返回：手势跟手驱动 backAnim，取消回弹、完成走 close()
    val navState = rememberNavigationEventState(
        NavigationEventInfo.None,
        listOf(NavigationEventInfo.None),
    )
    val transition = navState.transitionState
    LaunchedEffect(transition) {
        if (transition is NavigationEventTransitionState.InProgress && phase == Phase.Shown) {
            backAnim.snapTo(transition.latestEvent.progress)
        }
    }
    NavigationBackHandler(
        state = navState,
        isBackEnabled = phase == Phase.Shown,
        onBackCancelled = {
            Log.w(TAG, "onBackCancelled backAnim=${backAnim.value}")
            scope.launch { backAnim.animateTo(0f, tween(220, easing = FastOutSlowInEasing)) }
        },
        onBackCompleted = {
            Log.w(TAG, "onBackCompleted backAnim=${backAnim.value}")
            close()
        },
    )

    var windowOffset by remember { mutableStateOf(Offset.Zero) }
    BoxWithConstraints(Modifier.fillMaxSize().onGloballyPositioned { windowOffset = it.positionInWindow() }) {
        val winW = constraints.maxWidth.toFloat()
        val winH = constraints.maxHeight.toFloat()

        // 统一把窗口坐标转成本地坐标（打开起点与关闭终点用同一套换算，不重复减也不漏减）
        fun toLocal(r: Rect) = Rect(
            r.left - windowOffset.x, r.top - windowOffset.y,
            r.right - windowOffset.x, r.bottom - windowOffset.y,
        )

        // 打开起点：tap 时快照的缩略图 bounds
        val tb = state.thumbBounds
        val start = if (tb != null && tb.width >= 8f && tb.height >= 8f) toLocal(tb) else Rect(0f, 0f, winW, winH)

        // 关闭终点：翻页后「当前照片」的缩略图实时 bounds；取不到时缩小淡出（85% 居中）
        val cb = thumbMap?.get(currentAssetId)
        val end = if (cb != null && cb.width >= 8f && cb.height >= 8f) toLocal(cb) else {
            val m = 0.075f
            Rect(winW * m, winH * m, winW * (1f - m), winH * (1f - m))
        }

        val startW = (start.right - start.left).coerceAtLeast(1f)
        val startH = (start.bottom - start.top).coerceAtLeast(1f)
        val startCx = (start.left + start.right) / 2f
        val startCy = (start.top + start.bottom) / 2f
        val endW = (end.right - end.left).coerceAtLeast(1f)
        val endH = (end.bottom - end.top).coerceAtLeast(1f)
        val endCx = (end.left + end.right) / 2f
        val endCy = (end.top + end.bottom) / 2f

        LaunchedEffect(phase, currentAssetId) {
            Log.w(
                TAG,
                "phase=$phase currentAssetId=$currentAssetId state.assetId=${state.assetId} " +
                    "winW=$winW winH=$winH windowOffset=$windowOffset start=$start end=$end",
            )
        }

        // 黑底：打开淡入（openProgress）、手势/缩回随 backAnim 淡出、最后 blackFade 收尾
        val blackAlpha = when (phase) {
            Phase.Opening -> openProgress.value
            Phase.Fading -> (1f - blackFade.value).coerceIn(0f, 1f)
            else -> (1f - backAnim.value * 2.5f).coerceIn(0.15f, 1f)
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black)
                .graphicsLayer { alpha = blackAlpha },
        )

        // 同一个 ViewerScreen：打开时从缩略图展开、关闭时缩回缩略图
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (phase == Phase.Opening) {
                        val p = openProgress.value
                        scaleX = lerp(startW / winW, 1f, p)
                        scaleY = lerp(startH / winH, 1f, p)
                        translationX = lerp(startCx - winW / 2f, 0f, p)
                        translationY = lerp(startCy - winH / 2f, 0f, p)
                    } else {
                        val p = backAnim.value
                        scaleX = lerp(1f, endW / winW, p)
                        scaleY = lerp(1f, endH / winH, p)
                        translationX = lerp(0f, endCx - winW / 2f, p)
                        translationY = lerp(0f, endCy - winH / 2f, p)
                    }
                },
        ) {
            ViewerScreen(
                state.sourceKey,
                state.index,
                state.assetId,
                onDismiss = { close() },
                backProgress = { backAnim.value },
                onCurrentAsset = { currentAssetId = it },
            )
        }
    }
}
