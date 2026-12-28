package com.oinanleo.immichctrl.m3.ui.viewer

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.animateDecay
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.oinanleo.immichctrl.m3.container
import com.oinanleo.immichctrl.m3.data.api.Asset
import com.oinanleo.immichctrl.m3.ui.components.ThumbHash
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * A photo that fills the screen: blur, then preview, then (when zoomed in, if enabled) the original.
 * Pinch or double-tap to zoom, drag to pan. At normal size, horizontal swipes go to the pager and a
 * vertical swipe down closes the viewer ([onDismiss]); swipe up opens the details ([onSwipeUp]).
 */
@Composable
fun ZoomableImage(
    asset: Asset,
    loadOriginal: Boolean,
    onTap: () -> Unit,
    onDismiss: () -> Unit,
    onSwipeUp: () -> Unit,
    onZoomChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    isCurrent: Boolean = true,
    onPage: (Int) -> Unit = {},
) {
    val c = LocalContext.current.container
    val scope = rememberCoroutineScope()
    var size by remember { mutableStateOf(IntSize.Zero) }
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val dismissY = remember { Animatable(0f) }
    var wantOriginal by remember { mutableStateOf(false) }
    val density = LocalDensity.current
    val dismissPx = with(density) { 140.dp.toPx() }
    val slop = LocalViewConfiguration.current.touchSlop
    val onZoom by rememberUpdatedState(onZoomChange)
    val dismiss by rememberUpdatedState(onDismiss)
    val swipeUp by rememberUpdatedState(onSwipeUp)

    var pull by remember { mutableFloatStateOf(0f) }   // 超出边缘的原始距离
    var settle by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    var fling by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    val decay = androidx.compose.animation.rememberSplineBasedDecay<Float>()
    val page by rememberUpdatedState(onPage)
    val flingPx = with(density) { 800.dp.toPx() }
    val resistance = 0.55f
    val minPageScale = 0.9f
    val threshold = 0.25f

    LaunchedEffect(isCurrent) {
        if (!isCurrent) { settle?.cancel(); fling?.cancel(); scale = 1f; offset = Offset.Zero; pull = 0f }
    }

    fun damped(x: Float): Float {
        val w = size.width.toFloat()
        if (w == 0f) return 0f
        return kotlin.math.sign(x) * w * (1f - 1f / (abs(x) * resistance / w + 1f))
    }

    LaunchedEffect(scale > 1.01f) { onZoom(scale > 1.01f) }
    LaunchedEffect(scale) { if (scale > 1.6f) wantOriginal = true }

    fun clamp(o: Offset, s: Float): Offset {
        val maxX = (size.width * (s - 1f)) / 2f
        val maxY = (size.height * (s - 1f)) / 2f
        return Offset(o.x.coerceIn(-maxX, maxX), o.y.coerceIn(-maxY, maxY))
    }

    fun zoomTo(target: Float, focus: Offset) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val newOffset = (focus - center) - (focus - center - offset) * (target / scale)
        scale = target
        offset = clamp(newOffset, target)
    }

    Box(
        modifier
            .fillMaxSize()
            .onSizeChanged { size = it }
            .pointerInput(asset.id) {
                detectTapGestures(
                    onTap = { onTap() },
                    onDoubleTap = { p ->
                        fling?.cancel()
                        scope.launch {
                            val startScale = scale
                            val startOffset = offset
                            val targetScale: Float
                            val targetOffset: Offset
                            if (scale > 1.01f) {
                                targetScale = 1f
                                targetOffset = Offset.Zero
                            } else {
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val t = 2.5f
                                val newOffset = clamp((p - center) - (p - center - offset) * (t / scale), t)
                                targetScale = t
                                targetOffset = newOffset
                            }
                            val anim = Animatable(0f)
                            anim.animateTo(1f, tween(220, easing = FastOutSlowInEasing)) {
                                val t = value
                                scale = androidx.compose.ui.util.lerp(startScale, targetScale, t)
                                offset = androidx.compose.ui.geometry.lerp(startOffset, targetOffset, t)
                            }
                        }
                    },
                )
            }
            .pointerInput(asset.id) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    settle?.cancel()
                    fling?.cancel()
                    var multi = false
                    val tracker = androidx.compose.ui.input.pointer.util.VelocityTracker()
                    tracker.addPosition(down.uptimeMillis, down.position)
                    var vertical = false
                    var total = Offset.Zero
                    do {
                        val ev = awaitPointerEvent()
                        val pointers = ev.changes.count { it.pressed }
                        if (pointers >= 2 || scale > 1.01f) {
                            val zoom = ev.calculateZoom()
                            val pan = ev.calculatePan()
                            val centroid = ev.calculateCentroid(useCurrent = true)
                            val target = (scale * zoom).coerceIn(1f, 8f)
                            if (centroid != Offset.Unspecified) zoomTo(target, centroid)
                            ev.changes.firstOrNull { it.id == down.id }?.let { tracker.addPosition(it.uptimeMillis, it.position) }
                            if (pointers >= 2) { multi = true; pull = 0f }
                            var dx = pan.x
                            if (pull != 0f) {
                                val next = pull + dx
                                if (next * pull > 0f) { pull = next; dx = 0f } else { dx = next; pull = 0f }
                            }
                            val wanted = offset.x + dx
                            offset = clamp(Offset(wanted, offset.y + pan.y), scale)
                            if (!multi && abs(pan.x) > abs(pan.y)) pull += wanted - offset.x
                            if (scale <= 1.01f) {
                                scale = 1f
                                offset = Offset.Zero
                            }
                            ev.changes.forEach { if (it.positionChanged()) it.consume() }
                        } else {
                            // Not zoomed, one finger: vertical drags close or open details; horizontal ones page.
                            val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                            total += ch.position - ch.previousPosition
                            if (!vertical && abs(total.y) > slop && abs(total.y) > abs(total.x) * 1.5f) vertical = true
                            if (vertical) {
                                ch.consume()
                                scope.launch { dismissY.snapTo((dismissY.value + (ch.position.y - ch.previousPosition.y))) }
                            }
                        }
                    } while (ev.changes.any { it.pressed })
                    if (pull != 0f) {
                        val vx = tracker.calculateVelocity().x
                        val go = !multi && (abs(pull) > size.width * threshold || (abs(vx) > flingPx && vx * pull > 0f))
                        if (go) page(if (pull < 0f) 1 else -1)
                        settle = scope.launch {
                            androidx.compose.animation.core.animate(pull, 0f, animationSpec = spring()) { v, _ -> pull = v }
                        }
                    } else if (!multi && scale > 1.01f) {
                        // 惯量：松手后按速度继续滑动并减速，碰到边缘停；手指一按 fling?.cancel() 立即停。
                        val v = tracker.calculateVelocity()
                        fling = scope.launch {
                            launch {
                                AnimationState(offset.x, v.x).animateDecay(decay) {
                                    val x = clamp(Offset(value, offset.y), scale).x
                                    offset = offset.copy(x = x)
                                    if (x != value) cancelAnimation()
                                }
                            }
                            launch {
                                AnimationState(offset.y, v.y).animateDecay(decay) {
                                    val y = clamp(Offset(offset.x, value), scale).y
                                    offset = offset.copy(y = y)
                                    if (y != value) cancelAnimation()
                                }
                            }
                        }
                    }
                    if (vertical) {
                        val dy = dismissY.value
                        when {
                            dy > dismissPx -> dismiss()
                            dy < -dismissPx / 2 -> {
                                swipeUp()
                                scope.launch { dismissY.animateTo(0f, spring()) }
                            }
                            else -> scope.launch { dismissY.animateTo(0f, spring()) }
                        }
                    }
                }
            }
            .graphicsLayer {
                val progress = if (size.width > 0) (abs(damped(pull)) / (size.width * 0.3f)).coerceIn(0f, 1f) else 0f
                val pageScale = 1f - (1f - minPageScale) * progress
                scaleX = scale * pageScale
                scaleY = scale * pageScale
                translationX = offset.x + damped(pull)
                translationY = offset.y + dismissY.value
                val fade = (abs(dismissY.value) / (dismissPx * 3)).coerceIn(0f, 0.5f)
                alpha = 1f - fade
            },
    ) {
        // Photos on this phone (or saved offline) are shown from the file; the rest from the server.
        val localFile = asset.localUri?.takeIf { asset.isLocalOnly || it.startsWith("file:") }
        val isPrivate = asset.visibility == "locked"
        val platformContext = coil3.compose.LocalPlatformContext.current
        val previewModel = remember(asset.id, localFile, isPrivate) {
            val builder = coil3.request.ImageRequest.Builder(platformContext)
                .data(localFile ?: c.api.thumbnailUrl(asset.id, "preview", asset.thumbhash?.take(12)))
                .placeholderMemoryCacheKey("thumb-${asset.id}")
            if (isPrivate) builder.diskCachePolicy(coil3.request.CachePolicy.DISABLED)
            builder.build()
        }
        AsyncImage(
            model = previewModel,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit,
        )
        if (wantOriginal && (localFile != null || loadOriginal)) {
            val ctx = LocalContext.current
            val data = localFile ?: c.api.originalUrl(asset.id)
            val request = remember(data, isPrivate) {
                coil3.request.ImageRequest.Builder(ctx)
                    .data(data)
                    .size(coil3.size.Size.ORIGINAL)
                    .apply { if (isPrivate) diskCachePolicy(coil3.request.CachePolicy.DISABLED) }
                    .build()
            }
            AsyncImage(
                model = request,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
                onSuccess = { android.util.Log.d("HDPhoto", "${it.result.image.width}x${it.result.image.height}") },
                onError = { android.util.Log.e("HDPhoto", "load failed", it.result.throwable) },
            )
        }
    }
}
