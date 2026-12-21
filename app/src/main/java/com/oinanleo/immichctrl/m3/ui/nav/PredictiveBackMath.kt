package com.oinanleo.immichctrl.m3.ui.nav

// 照搬 InstallerX-Revived 的 AospNavTransition.kt / NavTransitionEasing.kt 动画数学
// （GPL-3.0，项目同为 GPL 兼容）。用于预测返回手势的页面变换。

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

internal val FastOutExtraSlowIn: Easing = run {
    val knotX = 0.166666f
    val knotY = 0.4f
    val first = CubicBezierEasing(0.05f / knotX, 0f, 0.133333f / knotX, 0.06f / knotY)
    val second = CubicBezierEasing(
        (0.208333f - knotX) / (1f - knotX),
        (0.82f - knotY) / (1f - knotY),
        (0.25f - knotX) / (1f - knotX),
        (1f - knotY) / (1f - knotY),
    )
    Easing { fraction ->
        if (fraction < knotX) knotY * first.transform(fraction / knotX)
        else knotY + (1f - knotY) * second.transform((fraction - knotX) / (1f - knotX))
    }
}

internal val BackGestureEasing: Easing = CubicBezierEasing(0.1f, 0.1f, 0f, 1f)

/** 手势进度 → 前景页缩放进度（AOSP 的 shapedTopProgress）。 */
internal fun shapedTopProgress(progress: Float): Float =
    1f - BackGestureEasing.transform((1f - progress).coerceIn(0f, 1f))

/** 前景页缩放：AOSP 0.9 起、随手势到 1。 */
internal fun aospScale(progress: Float): Float =
    0.9f + (1f - 0.9f) * shapedTopProgress(progress)

/** 前景页纵向位移：跟随手指纵向偏移、越靠边越阻尼（AOSP crossActivityYShift）。 */
internal fun aospYShift(
    gestureDy: Float,
    height: Float,
    scale: Float,
    density: Density,
): Float {
    if (height <= 0f) return 0f
    val half = height / 2f
    val ratio = min(half, abs(gestureDy)) / half
    val damped = 1f - (1f - ratio) * (1f - ratio)
    val marginPx = with(density) { 8.dp.toPx() }
    val maxShift = ((height - height * scale) / 2f - marginPx).coerceAtLeast(0f)
    return maxShift * damped * (if (gestureDy < 0f) -1f else 1f)
}

/** 前景页横向位移（贴像素，AOSP snapTranslationToPixelEdge 的简化：位移为主）。 */
internal fun aospXShift(
    progress: Float,
    width: Float,
    rightEdge: Boolean,
): Float {
    if (width <= 0f) return 0f
    // AOSP 的 hugMax = 页面缩放后露出的半宽差；方向随手势来源边缘镜像
    val hugMax = (width * (1f - 0.9f) / 2f).coerceAtLeast(0f)
    val eased = shapedTopProgress(progress)
    val magnitude = (1f - eased) * hugMax
    return if (rightEdge) magnitude else -magnitude
}

/** 前景页上的暗色遮罩（AOSP scrim 简化：随进度加深）。 */
internal fun aospScrimAlpha(progress: Float): Float = progress.coerceIn(0f, 1f) * 0.45f
