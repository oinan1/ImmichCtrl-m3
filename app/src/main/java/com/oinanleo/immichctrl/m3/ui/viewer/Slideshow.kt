package com.oinanleo.immichctrl.m3.ui.viewer
import com.oinanleo.immichctrl.m3.ui.theme.EggKind
import com.oinanleo.immichctrl.m3.ui.theme.rememberEgg

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.LibraryAdd
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.oinanleo.immichctrl.m3.MainActivity
import com.oinanleo.immichctrl.m3.container
import com.oinanleo.immichctrl.m3.data.api.Asset
import com.oinanleo.immichctrl.m3.data.api.MemoryDto
import com.oinanleo.immichctrl.m3.data.api.createAlbum
import com.oinanleo.immichctrl.m3.data.api.memories
import com.oinanleo.immichctrl.m3.data.api.memory
import com.oinanleo.immichctrl.m3.data.timeline.Sources
import com.oinanleo.immichctrl.m3.ui.components.ErrorView
import com.oinanleo.immichctrl.m3.ui.components.Load
import com.oinanleo.immichctrl.m3.ui.components.LoadingView
import com.oinanleo.immichctrl.m3.ui.components.glass
import com.oinanleo.immichctrl.m3.ui.components.rememberLoader
import com.oinanleo.immichctrl.m3.ui.components.shortDate
import com.oinanleo.immichctrl.m3.ui.components.yearsAgo
import com.oinanleo.immichctrl.m3.ui.nav.LocalNavigator
import com.oinanleo.immichctrl.m3.ui.photos.AlbumPickerSheet
import com.oinanleo.immichctrl.m3.ui.photos.ShareFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import androidx.compose.ui.res.stringResource
import com.oinanleo.immichctrl.m3.R
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import com.oinanleo.immichctrl.m3.ui.components.DragToOpenMenu
import com.oinanleo.immichctrl.m3.ui.components.MenuEntry
import com.oinanleo.immichctrl.m3.ui.photos.SharedLinkDialog
import com.oinanleo.immichctrl.m3.ui.photos.download
import com.oinanleo.immichctrl.m3.ui.photos.setFavorite
import com.oinanleo.immichctrl.m3.ui.photos.shareLink
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.Orientation
import kotlinx.coroutines.Job
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.media3.common.Player
import com.oinanleo.immichctrl.m3.Strings
import kotlin.math.abs

/** One photo or video filling the screen, without zoom (slideshow and memories). */
@Composable
private fun Slide(asset: Asset, playing: Boolean, muted: Boolean = false, onPlayer: ((Player, Boolean) -> Unit)? = null, onVideoEnd: () -> Unit) {
    val c = LocalContext.current.container
    val localFile = asset.localUri?.takeIf { asset.isLocalOnly || it.startsWith("file:") }
    if (asset.isVideo) {
        VideoPlayer(
            videoAssetId = localFile ?: asset.id,
            isUri = localFile != null,
            active = playing,
            autoPlay = true,
            loop = false,
            showControls = false,
            muted = muted,
            onEnded = onVideoEnd,
            onPlayer = onPlayer,
        )
    } else {
        AsyncImage(
            model = localFile ?: c.api.thumbnailUrl(asset.id, "preview", asset.thumbhash?.take(12)),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun KeepScreenOn() {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
}

/** Photos and videos one after another, full screen. Tap for controls and timing. */
@Composable
fun SlideshowScreen(sourceKey: String, startIndex: Int) {
    val c = LocalContext.current.container
    val nav = LocalNavigator.current
    val scope = rememberCoroutineScope()
    val settings by c.settings.settings.collectAsStateWithLifecycle()
    val source = Sources[sourceKey]
    if (source == null) {
        LaunchedEffect(Unit) { nav.back() }
        return
    }
    val total = source.total
    val order = remember(settings.slideShuffle, total) {
        val all = (0 until total).toMutableList()
        if (settings.slideShuffle) {
            all.remove(startIndex)
            all.shuffle()
            listOf(startIndex) + all
        } else {
            all.drop(startIndex) + all.take(startIndex)
        }
    }
    var pos by remember { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(true) }
    var controls by remember { mutableStateOf(false) }
    KeepScreenOn()

    fun next() {
        if (pos + 1 < order.size) pos++ else if (settings.slideLoop) pos = 0 else nav.back()
    }
    fun prev() {
        if (pos > 0) pos-- else if (settings.slideLoop) pos = order.lastIndex
    }

    val asset = order.getOrNull(pos)?.let { source.assetAt(it) }
    LaunchedEffect(pos, playing, asset?.id) {
        val a = asset ?: run {
            // Not loaded yet: wait for its month to arrive.
            delay(400)
            return@LaunchedEffect
        }
        if (!playing || a.isVideo) return@LaunchedEffect
        delay(settings.slideSeconds * 1000L)
        next()
    }

    Box(
        Modifier.fillMaxSize().background(Color.Black).pointerInput(Unit) {
            detectTapGestures(onTap = { controls = !controls })
        },
    ) {
        Box(Modifier.fillMaxSize()) {
            Crossfade(asset, animationSpec = tween(600), label = "slide") { a ->
                if (a != null) Slide(a, playing) { if (playing) next() } else LoadingView()
            }
        }
        AnimatedVisibility(controls, enter = fadeIn(), exit = fadeOut(), modifier = Modifier.align(Alignment.BottomCenter)) {
Column(
    Modifier.navigationBarsPadding().padding(16.dp).glass(com.oinanleo.immichctrl.m3.ui.theme.CtrlShapes.Card).padding(12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { nav.back() }) { Icon(Icons.Filled.Close, stringResource(R.string.close)) }
        IconButton(onClick = ::prev) { Icon(Icons.Filled.SkipPrevious, stringResource(R.string.previous)) }
        IconButton(onClick = { playing = !playing }) { Icon(if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow, if (playing) stringResource(R.string.pause) else stringResource(R.string.play)) }
        IconButton(onClick = ::next) { Icon(Icons.Filled.SkipNext, stringResource(R.string.lock_next)) }
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
            val seconds = listOf(3, 5, 10, 20)
            seconds.forEachIndexed { index, s ->
                ToggleButton(
                    checked = settings.slideSeconds == s,
                    onCheckedChange = { scope.launch { c.settings.update { it.copy(slideSeconds = s) } } },
                    shapes = when (index) {
                        0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                        seconds.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                        else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                    },
                ) { Text(stringResource(R.string.seconds_short, s)) }
            }
        }
        FilterChip(settings.slideShuffle, onClick = { scope.launch { c.settings.update { it.copy(slideShuffle = !it.slideShuffle) } } }, label = { Text(stringResource(R.string.shuffle)) }, leadingIcon = { Icon(Icons.Outlined.Shuffle, null) })
        FilterChip(settings.slideLoop, onClick = { scope.launch { c.settings.update { it.copy(slideLoop = !it.slideLoop) } } }, label = { Text(stringResource(R.string.loop)) }, leadingIcon = { Icon(Icons.Outlined.Repeat, null) })
    }
    Text(stringResource(R.string.of, pos + 1, order.size), style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 4.dp))
}
        }
    }
}

/**
 * Memories as full-screen stories: each photo for a few seconds (videos to the end), with progress
 * bars. Tap the right side for next, left for back, hold to pause; it moves on to the next memory.
 */
@Composable
fun MemoryScreen(id: String) {
    val c = LocalContext.current.container
    val nav = LocalNavigator.current
    val all = rememberLoader("memory-story:$id") {
        val list = runCatching { c.api.memories(OffsetDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE)) }.getOrDefault(emptyList())
            .filter { it.assets.isNotEmpty() }
        if (list.any { it.id == id }) list else listOf(c.api.memory(id)) + list
    }
    when (val s = all.state) {
        is Load.Loading -> Box(Modifier.fillMaxSize().background(Color.Black)) { LoadingView() }
        is Load.Err -> ErrorView(s.message) { all.reload() }
        is Load.Ok -> Story(s.value, s.value.indexOfFirst { it.id == id }.coerceAtLeast(0), onDone = { nav.back() })
    }
}

@Composable
private fun Story(memories: List<MemoryDto>, start: Int, onDone: () -> Unit) {
    val c = LocalContext.current.container
    val scope = rememberCoroutineScope()
    var m by remember { mutableIntStateOf(start) }
    var i by remember { mutableIntStateOf(0) }
    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }
    var settleJob by remember { mutableStateOf<Job?>(null) }
    var paused by remember { mutableStateOf(false) }
    var dragging by remember { mutableStateOf(false) }
    var muted by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var favOverrides by remember { mutableStateOf(emptyMap<String, Boolean>()) }
    var linkOptions by remember { mutableStateOf(false) }
    var videoPlayer by remember { mutableStateOf<Player?>(null) }
    val shareFlow = remember { ShareFlow() }
    val egg = rememberEgg()
    val oneYear = stringResource(R.string.egg_one_year)
    KeepScreenOn()

    val memory = memories.getOrNull(m) ?: return
    val assetsByMemory = remember(memories) { memories.associate { mem -> mem.id to mem.assets.map { it.toAsset() } } }
    val assets = assetsByMemory[memory.id] ?: emptyList()
    val asset = assets.getOrNull(i)
    val ctx = LocalContext.current
    val viewConfig = LocalViewConfiguration.current

    LaunchedEffect(m) {
        val mem = memories.getOrNull(m)
        if (mem?.type == "on_this_day" && mem.data.year == java.time.LocalDate.now().year - 1) egg.fire(oneYear, EggKind.Confetti)
    }

    fun autoAdvance() {
        if (i + 1 < assets.size) { i++; progress = 0f }
        else if (m + 1 < memories.size) { m++; i = 0; progress = 0f }
        else onDone()
    }
    fun stepMedia(target: Int) { if (target in assets.indices) { i = target; progress = 0f } }

    LaunchedEffect(m, i, paused, dragging) {
        progress = 0f
        val a = assets.getOrNull(i) ?: return@LaunchedEffect
        if (a.isVideo || paused || dragging) return@LaunchedEffect
        val steps = 100
        repeat(steps) {
            delay(50)
            progress = (it + 1) / steps.toFloat()
        }
        autoAdvance()
    }

    LaunchedEffect(videoPlayer, i, m, paused, dragging) {
        val p = videoPlayer ?: return@LaunchedEffect
        val a = assets.getOrNull(i)
        if (a?.isVideo != true || paused || dragging) return@LaunchedEffect
        while (true) {
            val dur = p.duration
            progress = if (dur > 0) (p.currentPosition.toFloat() / dur).coerceIn(0f, 1f) else 0f
            delay(100)
        }
    }

    LaunchedEffect(m, i) {
        val nextA = assets.getOrNull(i + 1)
        if (nextA != null && nextA.isImage && !nextA.isLocalOnly) {
            try {
                coil3.SingletonImageLoader.get(ctx).enqueue(
                    coil3.request.ImageRequest.Builder(ctx)
                        .data(c.api.thumbnailUrl(nextA.id, "preview", nextA.thumbhash?.take(12)))
                        .build()
                )
            } catch (_: Throwable) {}
        }
    }

    BackHandler { onDone() }

    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black)) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()
        val minFling = 800f

        fun settleX(velocityX: Float) {
            val d = dragX
            val threshold = widthPx * 0.25f
            val goNext = d < -threshold || velocityX < -minFling
            val goPrev = d > threshold || velocityX > minFling
            settleJob?.cancel()
            settleJob = scope.launch {
                when {
                    goNext && i + 1 < assets.size -> {
                        animate(d, -widthPx, animationSpec = tween(250)) { value, _ -> dragX = value }
                        i++; progress = 0f
                        dragX = 0f
                    }
                    goPrev && i > 0 -> {
                        animate(d, widthPx, animationSpec = tween(250)) { value, _ -> dragX = value }
                        i--; progress = 0f
                        dragX = 0f
                    }
                    else -> animate(d, 0f, animationSpec = spring()) { value, _ -> dragX = value }
                }
            }
        }
        fun settleY(velocityY: Float) {
            val d = dragY
            val threshold = heightPx * 0.25f
            val goNext = d < -threshold || velocityY < -minFling
            val goPrev = d > threshold || velocityY > minFling
            settleJob?.cancel()
            settleJob = scope.launch {
                when {
                    goNext && m + 1 < memories.size -> {
                        animate(d, -heightPx, animationSpec = tween(250)) { value, _ -> dragY = value }
                        m++; i = 0; progress = 0f
                        dragY = 0f
                    }
                    goPrev && m > 0 -> {
                        animate(d, heightPx, animationSpec = tween(250)) { value, _ -> dragY = value }
                        m--; i = 0; progress = 0f
                        dragY = 0f
                    }
                    else -> animate(d, 0f, animationSpec = spring()) { value, _ -> dragY = value }
                }
            }
        }

        val dy = dragY
        val adjacent = when {
            dy < 0f && m + 1 < memories.size -> memories[m + 1]
            dy > 0f && m > 0 -> memories[m - 1]
            else -> null
        }
        val adjacentAssets = adjacent?.let { assetsByMemory[it.id] ?: emptyList() }

        Box(
            Modifier.fillMaxSize().pointerInput(i, m, assets.size, memories.size) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var orientation: Orientation? = null
                    var moved = false
                    var longPressFired = false
                    var total = Offset.Zero
                    val velocityTracker = VelocityTracker()

                    val longPressJob = scope.launch {
                        delay(viewConfig.longPressTimeoutMillis.toLong())
                        if (!moved) { longPressFired = true; paused = true }
                    }

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        val delta = change.positionChange()
                        total += delta
                        velocityTracker.addPosition(change.uptimeMillis, change.position)
                        if (!moved && total.getDistance() > viewConfig.touchSlop) {
                            moved = true
                            orientation = if (abs(total.x) > abs(total.y)) Orientation.Horizontal else Orientation.Vertical
                            longPressJob.cancel()
                            dragging = true
                            settleJob?.cancel()
                        }
                        if (moved) {
                            if (orientation == Orientation.Horizontal) {
                                val atStart = i == 0
                                val atEnd = i == assets.size - 1
                                val damp = if ((delta.x > 0 && atStart) || (delta.x < 0 && atEnd)) delta.x * 0.35f else delta.x
                                dragX += damp
                            } else {
                                val atStart = m == 0
                                val atEnd = m == memories.size - 1
                                val damp = if ((delta.y > 0 && atStart) || (delta.y < 0 && atEnd)) delta.y * 0.35f else delta.y
                                dragY += damp
                            }
                        }
                        change.consume()
                    }
                    longPressJob.cancel()
                    dragging = false

                    if (moved) {
                        val vel = velocityTracker.calculateVelocity()
                        if (orientation == Orientation.Horizontal) settleX(vel.x) else settleY(vel.y)
                    } else if (longPressFired) {
                        paused = false
                    }
                }
            }
        ) {
            Box(Modifier.fillMaxSize().graphicsLayer { translationY = dragY }) {
                Box(Modifier.fillMaxSize()) {
                    Box(Modifier.fillMaxSize().graphicsLayer { translationX = dragX }) {
                        if (asset != null) Slide(asset, !paused && !dragging, muted, onVideoEnd = { if (!dragging) autoAdvance() }, onPlayer = { pl, active -> videoPlayer = if (active) pl else null })
                    }
                    val dx = dragX
                    if (dx < 0f && i + 1 < assets.size) {
                        Box(Modifier.fillMaxSize().graphicsLayer { translationX = dx + widthPx }) {
                            Slide(assets[i + 1], false, muted, onVideoEnd = {}, onPlayer = null)
                        }
                    } else if (dx > 0f && i > 0) {
                        Box(Modifier.fillMaxSize().graphicsLayer { translationX = dx - widthPx }) {
                            Slide(assets[i - 1], false, muted, onVideoEnd = {}, onPlayer = null)
                        }
                    }
                }
                MemoryTopBar(memory, asset, assets.size, i, progress, onDone)
                asset?.let { a ->
                    val fav = favOverrides[a.id] ?: a.isFavorite
                    MemoryBottomBar(
                        Modifier.align(Alignment.BottomCenter), fav, muted, paused,
                        onToggleFav = { favOverrides = favOverrides + (a.id to !fav); c.setFavorite(listOf(a), !fav) },
                        onToggleMute = { muted = !muted },
                        onTogglePause = { paused = !paused },
                        onShare = { paused = true; shareFlow.start(c, listOf(a)) },
                        onSave = { c.download(listOf(a)) },
                        onShareLink = { linkOptions = true },
                    )
                }
            }
            adjacent?.let { mem ->
                Box(Modifier.fillMaxSize().graphicsLayer { translationY = dy + if (dy < 0f) heightPx else -heightPx }) {
                    val first = adjacentAssets?.firstOrNull()
                    Box(Modifier.fillMaxSize()) {
                        if (first != null) Slide(first, false, muted, onVideoEnd = {}, onPlayer = null)
                    }
                    MemoryTopBar(mem, first, adjacentAssets?.size ?: 0, 0, 0f, onDone)
                }
            }
        }
    }

    if (linkOptions && asset != null) {
        SharedLinkDialog(stringResource(R.string.share_a_link), allowUploadOption = false, onDismiss = { linkOptions = false }) { o ->
            linkOptions = false
            c.shareLink(listOf(asset), o)
        }
    }
    shareFlow.Dialog()
}

/** 回忆顶部：分段进度条 + 返回 + 标题 + 日期。 */
@Composable
private fun MemoryTopBar(memory: MemoryDto, asset: Asset?, segmentCount: Int, currentIndex: Int, progress: Float, onBack: () -> Unit) {
    Column(
        Modifier.fillMaxWidth()
            .background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.6f), Color.Transparent)))
            .statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            repeat(segmentCount) { k ->
                // 自绘矩形段：彻底消除 LinearProgressIndicator 末尾的 gap/端点小白点
                val frac = if (k < currentIndex) 1f else if (k == currentIndex) progress else 0f
                Box(
                    Modifier.weight(1f).height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.White.copy(alpha = 0.3f)),
                ) {
                    Box(
                        Modifier.fillMaxWidth(frac.coerceIn(0f, 1f))
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color.White),
                    )
                }
            }
        }
        Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.close), tint = Color.White) }
            Column(Modifier.weight(1f)) {
                Text(
                    if (memory.type == "on_this_day") yearsAgo(memory.data.year) else memory.data.personName ?: Strings.str(R.string.memory),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                )
                asset?.let { Text(shortDate(java.time.Instant.ofEpochMilli(it.takenAtMs).toString()).orEmpty(), style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f)) }
            }
        }
    }
}

/** 回忆底部：收藏/声音/暂停/分享/更多。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MemoryBottomBar(
    modifier: Modifier,
    fav: Boolean, muted: Boolean, paused: Boolean,
    onToggleFav: () -> Unit, onToggleMute: () -> Unit, onTogglePause: () -> Unit,
    onShare: () -> Unit, onSave: () -> Unit, onShareLink: () -> Unit,
) {
    HorizontalFloatingToolbar(
        modifier = modifier.offset(y = -FloatingToolbarDefaults.ScreenOffset),
        expanded = true,
        leadingContent = {
            IconButton(onClick = onToggleFav) {
                Icon(if (fav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, stringResource(if (fav) R.string.unfavourite else R.string.favourite), tint = Color.White)
            }
            IconButton(onClick = onToggleMute) {
                Icon(if (muted) Icons.Outlined.VolumeOff else Icons.Outlined.VolumeUp, stringResource(if (muted) R.string.unmute else R.string.mute), tint = Color.White)
            }
            IconButton(onClick = onShare) { Icon(Icons.Outlined.Share, stringResource(R.string.share), tint = Color.White) }
            DragToOpenMenu(
                entries = listOf(
                    MenuEntry.Item(stringResource(R.string.save_to_phone), onClick = onSave),
                    MenuEntry.Item(stringResource(R.string.share_a_link), onClick = onShareLink),
                ),
            ) {
                IconButton(onClick = {}) { Icon(Icons.Filled.MoreVert, stringResource(R.string.more), tint = Color.White) }
            }
        },
        content = {
            FilledIconButton(
                onClick = onTogglePause,
                shape = if (paused) RoundedCornerShape(14.dp) else CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = if (paused) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    contentColor = if (paused) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Icon(if (paused) Icons.Filled.PlayArrow else Icons.Filled.Pause, stringResource(if (paused) R.string.play else R.string.pause))
            }
        },
    )
}

/** A photo or video another app opened with ImmichCtrl: look, then upload or share. */
@Composable
fun ExternalViewScreen() {
    val context = LocalContext.current
    val c = context.container
    val nav = LocalNavigator.current
    val uris by c.externalUris.collectAsStateWithLifecycle()
    val uri = uris?.firstOrNull()
    var pickAlbum by remember { mutableStateOf(false) }
    if (uri == null) {
        LaunchedEffect(Unit) { nav.back() }
        return
    }
    val mime = remember(uri) { context.contentResolver.getType(uri).orEmpty() }
    val asset = remember(uri) {
        Asset(
            id = "external:$uri", isImage = !mime.startsWith("video/"), ratio = 1f, isFavorite = false, isTrashed = false,
            visibility = "timeline", durationMs = null, thumbhash = null, takenAtMs = System.currentTimeMillis(),
            localOffsetHours = 0.0, livePhotoVideoId = null, stackCount = 0, ownerId = "", localUri = uri.toString(), isLocalOnly = true,
        )
    }
    fun close() {
        c.externalUris.value = null
        nav.back()
    }
    BackHandler { close() }
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        Box(Modifier.fillMaxSize()) {
            if (asset.isVideo) {
                VideoPlayer(uri.toString(), active = true, autoPlay = true, loop = true, showControls = true, isUri = true)
            } else {
                ZoomableImage(asset, loadOriginal = false, onTap = {}, onDismiss = ::close, onSwipeUp = {}, onZoomChange = {})
            }
        }
        IconButton(onClick = ::close, modifier = Modifier.statusBarsPadding().padding(4.dp)) { Icon(Icons.Filled.Close, stringResource(R.string.close), tint = Color.White) }
Row(
    Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = if (asset.isVideo) 72.dp else 20.dp)
        .glass(com.oinanleo.immichctrl.m3.ui.theme.CtrlShapes.Card).padding(horizontal = 8.dp, vertical = 4.dp),
    horizontalArrangement = Arrangement.spacedBy(2.dp),
) {
    if (!c.settings.settings.value.readOnly) {
        IconButton(onClick = { (context as? MainActivity)?.uploadShared(listOf(uri)); close() }) { Icon(Icons.Outlined.CloudUpload, stringResource(R.string.upload)) }
        IconButton(onClick = { pickAlbum = true }) { Icon(Icons.Outlined.LibraryAdd, stringResource(R.string.upload_to_an_album)) }
    }
    IconButton(onClick = {
        val send = Intent(Intent.ACTION_SEND).setType(mime.ifBlank { "*/*" }).putExtra(Intent.EXTRA_STREAM, uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        com.oinanleo.immichctrl.m3.data.security.expectAppReturn(context)
        context.startActivity(Intent.createChooser(send, null))
    }) { Icon(Icons.Outlined.Share, stringResource(R.string.share)) }
}
    }
    if (pickAlbum) {
        AlbumPickerSheet(onDismiss = { pickAlbum = false }) { id, name ->
            pickAlbum = false
            val activity = context as? MainActivity
            if (id != null) {
                activity?.uploadShared(listOf(uri), id)
                close()
            } else {
                c.appScope.launch {
                    runCatching { c.api.createAlbum(name) }.onSuccess { album ->
                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) { activity?.uploadShared(listOf(uri), album.id) }
                    }
                }
                close()
            }
        }
    }
}
