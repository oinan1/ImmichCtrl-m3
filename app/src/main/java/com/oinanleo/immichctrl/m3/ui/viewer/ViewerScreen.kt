package com.oinanleo.immichctrl.m3.ui.viewer

import com.oinanleo.immichctrl.m3.ui.theme.CtrlShapes
import com.oinanleo.immichctrl.m3.data.api.users
import com.oinanleo.immichctrl.m3.ui.components.rememberLoader
import com.oinanleo.immichctrl.m3.ui.components.UserAvatar
import androidx.compose.foundation.layout.size
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import android.app.Activity
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Crop
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LibraryAdd
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.MotionPhotosOn
import androidx.compose.material.icons.outlined.MotionPhotosPaused
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.RemoveCircleOutline
import androidx.compose.material.icons.outlined.RestoreFromTrash
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material.icons.outlined.ViewCarousel
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ButtonGroupMenuState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.material3.Surface
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.oinanleo.immichctrl.m3.container
import com.oinanleo.immichctrl.m3.data.api.Asset
import com.oinanleo.immichctrl.m3.data.api.FaceDto
import com.oinanleo.immichctrl.m3.data.api.OcrDto
import com.oinanleo.immichctrl.m3.data.api.StackDto
import com.oinanleo.immichctrl.m3.data.api.asset
import com.oinanleo.immichctrl.m3.data.api.createAlbum
import com.oinanleo.immichctrl.m3.data.api.deleteStack
import com.oinanleo.immichctrl.m3.data.api.faces
import com.oinanleo.immichctrl.m3.data.api.ocr
import com.oinanleo.immichctrl.m3.data.api.removeFromStack
import com.oinanleo.immichctrl.m3.data.api.runAssetJob
import com.oinanleo.immichctrl.m3.data.api.setStackPrimary
import com.oinanleo.immichctrl.m3.data.api.stack
import com.oinanleo.immichctrl.m3.data.api.updateAlbum
import com.oinanleo.immichctrl.m3.data.timeline.ListSource
import com.oinanleo.immichctrl.m3.data.timeline.Sources
import com.oinanleo.immichctrl.m3.ui.components.ActionItem
import com.oinanleo.immichctrl.m3.ui.components.ConfirmDialog
import com.oinanleo.immichctrl.m3.ui.components.SheetTitle
import com.oinanleo.immichctrl.m3.ui.components.glass
import com.oinanleo.immichctrl.m3.ui.components.runTask
import com.oinanleo.immichctrl.m3.ui.components.toast
import com.oinanleo.immichctrl.m3.ui.nav.EditorRoute
import com.oinanleo.immichctrl.m3.ui.nav.LocalAnimatedScope
import com.oinanleo.immichctrl.m3.ui.nav.LocalSharedTransitionScope
import androidx.compose.material.icons.outlined.ContentCut
import com.oinanleo.immichctrl.m3.ui.nav.LocalNavigator
import com.oinanleo.immichctrl.m3.ui.nav.SlideshowRoute
import com.oinanleo.immichctrl.m3.ui.photos.AlbumPickerSheet
import com.oinanleo.immichctrl.m3.ui.photos.DateTimeDialog
import com.oinanleo.immichctrl.m3.ui.photos.LocationDialog
import com.oinanleo.immichctrl.m3.ui.photos.ShareFlow
import com.oinanleo.immichctrl.m3.ui.photos.SharedLinkDialog
import com.oinanleo.immichctrl.m3.ui.photos.TagPickerSheet
import com.oinanleo.immichctrl.m3.ui.photos.addToAlbum
import com.oinanleo.immichctrl.m3.ui.photos.deleteFromPhone
import com.oinanleo.immichctrl.m3.ui.photos.download
import com.oinanleo.immichctrl.m3.ui.photos.rememberSource
import com.oinanleo.immichctrl.m3.ui.photos.removeFromAlbum
import com.oinanleo.immichctrl.m3.ui.photos.restore
import com.oinanleo.immichctrl.m3.ui.photos.setDate
import com.oinanleo.immichctrl.m3.ui.photos.setFavorite
import com.oinanleo.immichctrl.m3.ui.photos.setLocation
import com.oinanleo.immichctrl.m3.ui.photos.setVisibility
import com.oinanleo.immichctrl.m3.ui.photos.shareLink
import com.oinanleo.immichctrl.m3.ui.photos.trash
import com.oinanleo.immichctrl.m3.ui.photos.upload
import java.time.format.DateTimeFormatter
import androidx.compose.ui.res.stringResource
import com.oinanleo.immichctrl.m3.Strings
import com.oinanleo.immichctrl.m3.R

private val titleDate = com.oinanleo.immichctrl.m3.ui.components.LocalFormat("EEE d MMM yyyy")
private val titleTime = DateTimeFormatter.ofPattern("HH:mm")

private enum class Overlay { NONE, TEXT, FACES }

/**
 * Full-screen photos and videos, swiping through the grid they were opened from.
 * Tap to show or hide the controls; swipe down to close, up for details.
 */
@Composable
fun ViewerScreen(sourceKey: String, startIndex: Int, startId: String) {
    val c = LocalContext.current.container
    val nav = LocalNavigator.current
    val settings by c.settings.settings.collectAsStateWithLifecycle()
    val features by c.features.collectAsStateWithLifecycle()
    // After the app was killed the grid's source is gone; fall back to just this photo.
    val source = Sources[sourceKey] ?: rememberSource("single:$startId") { scope ->
        ListSource("single:$startId", scope) { listOf(c.api.asset(startId).toAsset()) }
    }
    val fallback = Sources[sourceKey] == null
    val initial = remember { if (fallback) 0 else source.indexOf(startId).takeIf { it >= 0 } ?: startIndex }
    val pager = rememberPagerState(initialPage = initial) { source.total }
    val shareFlow = remember { ShareFlow() }
    // The player of the video on screen, for the seekbar above the island.
    var videoPlayer by remember { mutableStateOf<androidx.media3.common.Player?>(null) }
    // Names of the other users on the server, to say whose photo this is.
    val ownerNames = rememberLoader("user-names") {
        runCatching { c.api.users().associate { it.id to it.name.ifBlank { it.email } } }.getOrDefault(emptyMap())
    }.value.orEmpty()
    var chrome by remember { mutableStateOf(true) }
    var zoomed by remember { mutableStateOf(false) }
    var info by remember { mutableStateOf(false) }
    var more by remember { mutableStateOf(false) }
    var pickAlbum by remember { mutableStateOf(false) }
    var pickTag by remember { mutableStateOf(false) }
    var pickDate by remember { mutableStateOf(false) }
    var pickPlace by remember { mutableStateOf(false) }
    var linkOptions by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf<Boolean?>(null) }
    var playLive by remember { mutableStateOf(false) }
    var overlay by remember { mutableStateOf(Overlay.NONE) }
    var ocrLines by remember { mutableStateOf<List<OcrDto>?>(null) }
    var faces by remember { mutableStateOf<List<FaceDto>?>(null) }
    var stack by remember { mutableStateOf<StackDto?>(null) }
    var stackShown by remember { mutableStateOf<Asset?>(null) }

    val pageAsset: Asset? = source.assetAt(pager.currentPage)
    // A photo picked from the stack strip takes the place of the stack's cover.
    val current: Asset? = stackShown ?: pageAsset
    val isTrash = sourceKey == "trash"
    val isLocked = sourceKey == "locked"
    val albumId = sourceKey.removePrefix("album:").takeIf { sourceKey.startsWith("album:") }
    val readOnly = settings.readOnly
    val mine = current != null && current.isRemote && (current.ownerId.isEmpty() || current.ownerId == c.me)

    LaunchedEffect(pager.currentPage) {
        playLive = false
        overlay = Overlay.NONE
        stackShown = null
        stack = null
    }
    // Load the stack for photos that have one.
    LaunchedEffect(pageAsset?.id) {
        val a = pageAsset ?: return@LaunchedEffect
        if (a.stackCount > 1 && a.isRemote) {
            stack = runCatching { c.api.asset(a.id).stack?.id?.let { c.api.stack(it) } }.getOrNull()
        }
    }
    LaunchedEffect(overlay, current?.id) {
        val a = current ?: return@LaunchedEffect
        when (overlay) {
            Overlay.TEXT -> ocrLines = runCatching { c.api.ocr(a.id) }.getOrDefault(emptyList())
            Overlay.FACES -> faces = runCatching { c.api.faces(a.id) }.getOrDefault(emptyList())
            Overlay.NONE -> Unit
        }
    }
    // Close when the last photo was deleted.
    LaunchedEffect(source.total) { if (source.total == 0 && !fallback) nav.back() }

    // Hide the system bars with the controls.
    val view = LocalView.current
    DisposableEffect(chrome) {
        val window = (view.context as? Activity)?.window
        val ctl = window?.let { WindowCompat.getInsetsController(it, view) }
        ctl?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (chrome) ctl?.show(WindowInsetsCompat.Type.systemBars()) else ctl?.hide(WindowInsetsCompat.Type.systemBars())
        onDispose { ctl?.show(WindowInsetsCompat.Type.systemBars()) }
    }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Box(Modifier.fillMaxSize()) {
            HorizontalPager(
                state = pager,
                userScrollEnabled = !zoomed && overlay == Overlay.NONE,
                beyondViewportPageCount = 1,
                key = { page -> source.assetAt(page)?.id ?: "page-$page" },
                modifier = Modifier.fillMaxSize(),
            ) { page ->
                val base = source.assetAt(page)
                val a = if (page == pager.currentPage && stackShown != null) stackShown else base
                if (a == null) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularWavyProgressIndicator() }
                } else if (a.isVideo) {
                    val localFile = a.localUri?.takeIf { a.isLocalOnly || it.startsWith("file:") }
                    VideoPlayer(
                        videoAssetId = localFile ?: a.id,
                        isUri = localFile != null,
                        active = pager.settledPage == page,
                        autoPlay = settings.autoPlayVideos,
                        loop = settings.loopVideos,
                        showControls = chrome,
                        onTap = { chrome = !chrome },
                        onPlayer = { p, on -> if (on) videoPlayer = p else if (videoPlayer === p) videoPlayer = null },
                    )
                } else {
                    Box(Modifier.fillMaxSize()) {
                        val animatedScope = LocalAnimatedScope.current
                        val sharedScope = LocalSharedTransitionScope.current
                        ZoomableImage(
                            asset = a,
                            loadOriginal = settings.loadOriginal,
                            onTap = { chrome = !chrome },
                            onDismiss = { nav.back() },
                            onSwipeUp = { info = true },
                            onZoomChange = { zoomed = it },
                            modifier = if (animatedScope != null && sharedScope != null && !SHARED_DISABLED) {
                                with(sharedScope) {
                                    Modifier.sharedElement(
                                        rememberSharedContentState(key = "asset:${a.id}"),
                                        animatedVisibilityScope = animatedScope,
                                    )
                                }
                            } else Modifier,
                        )
                        val motion = a.livePhotoVideoId
                        if (motion != null && playLive && pager.settledPage == page) {
                            VideoPlayer(motion, active = true, autoPlay = true, loop = true, showControls = false, onTap = { playLive = false })
                        }
                    }
                }
            }
        }

        // ---- Text and faces drawn over the photo ----
        val shown = current
        if (shown != null && overlay == Overlay.TEXT && ocrLines != null) {
            OcrOverlay(shown, ocrLines.orEmpty(), onClose = { overlay = Overlay.NONE })
        }
        if (shown != null && overlay == Overlay.FACES && faces != null) {
            FacesOverlay(shown, faces.orEmpty(), onChanged = { faces = null; overlay = Overlay.FACES }, onClose = { overlay = Overlay.NONE })
        }

        // ---- Top bar ----
        AnimatedVisibility(chrome && overlay == Overlay.NONE, enter = fadeIn(), exit = fadeOut(), modifier = Modifier.align(Alignment.TopCenter)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(com.oinanleo.immichctrl.m3.ui.theme.CtrlColors.Background.copy(alpha = 0.7f), Color.Transparent)))
                    .statusBarsPadding()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                com.oinanleo.immichctrl.m3.ui.components.CtrlSquareButton(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    stringResource(R.string.back),
                    onClick = { nav.back() },
                    modifier = Modifier.padding(start = 12.dp, end = 12.dp),
                )
                Column(Modifier.weight(1f)) {
                    if (current != null) {
                        val dt = current.localDateTime
                        Text(dt.format(titleDate.get()), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(
                            listOfNotNull(dt.format(titleTime), current.city, current.country, if (current.isLocalOnly) Strings.str(R.string.only_on_this_phone) else null).joinToString(Strings.str(R.string.list_separator_wide)),
                            style = com.oinanleo.immichctrl.m3.ui.theme.CtrlType.Mono,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        // Someone else's photo (a partner's, or from a shared album): say whose.
                        if (current.isRemote && current.ownerId.isNotBlank() && current.ownerId != c.me) {
                            val owner = ownerNames[current.ownerId]
                            Row(
                                Modifier
                                    .padding(top = 4.dp)
                                    .clip(com.oinanleo.immichctrl.m3.ui.theme.CtrlShapes.Badge)
                                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
                                    .padding(start = 3.dp, end = 10.dp, top = 3.dp, bottom = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                UserAvatar(current.ownerId, owner ?: "?", true, null, null, Modifier.size(18.dp))
                                Text(
                                    if (owner != null) stringResource(R.string.s_photo, owner) else stringResource(R.string.shared_with_you),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(start = 6.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
                if (current?.livePhotoVideoId != null) {
                    IconButton(onClick = { playLive = !playLive }) {
                        Icon(if (playLive) Icons.Outlined.MotionPhotosPaused else Icons.Outlined.MotionPhotosOn, stringResource(R.string.live_photo), tint = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        // ---- Bottom: stack strip and the glass island ----
        AnimatedVisibility(
            chrome && current != null && overlay == Overlay.NONE,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            val a = current ?: return@AnimatedVisibility
            Column(
                Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                stack?.let { s ->
                    StackStrip(s, a.id, onPick = { picked -> stackShown = if (picked.id == pageAsset?.id) null else picked })
                    Spacer(Modifier.height(10.dp))
                }
                // Videos: the seekbar sits on its own glass bar above the island.
                val vp = videoPlayer
                if (a.isVideo && vp != null) {
VideoControls(
    vp,
    Modifier.fillMaxWidth().padding(horizontal = 16.dp).glass(com.oinanleo.immichctrl.m3.ui.theme.CtrlShapes.Card).padding(horizontal = 4.dp),
)
                    Spacer(Modifier.height(10.dp))
                }
    // 底部操作按钮：官方 ButtonGroup。1.5.0 的 content 是非 composable 收集器，
    // 字符串和 composable lambda 必须在这个可组合上下文里先组装成列表。
    fun click(icon: ImageVector, label: String, primary: Boolean = false, block: () -> Unit) = VItem.Click(icon, label, block, primary = primary)
    val mainActions = buildList {
        when {
            readOnly -> {
                add(click(Icons.Outlined.Info, stringResource(R.string.details)) { info = true })
            }
            a.isLocalOnly -> {
                if (c.sessions.active.value != null) add(click(Icons.Outlined.CloudUpload, stringResource(R.string.upload)) { c.upload(listOf(a)) })
                add(click(Icons.Outlined.Share, stringResource(R.string.share)) { shareFlow.start(c, listOf(a)) })
                if (a.isVideo && a.localUri != null) add(click(Icons.Outlined.ContentCut, stringResource(R.string.trim_title)) { nav.navigate(com.oinanleo.immichctrl.m3.ui.nav.TrimRoute(localUri = a.localUri, name = a.fileName, takenMs = a.takenAtMs)) })
                add(click(Icons.Outlined.Info, stringResource(R.string.details)) { info = true })
                add(click(Icons.Outlined.Delete, stringResource(R.string.lock_delete), primary = true) { confirmDelete = false })
            }
            isTrash -> {
                add(click(Icons.Outlined.RestoreFromTrash, stringResource(R.string.restore)) { c.restore(listOf(a)) })
                add(click(Icons.Outlined.Info, stringResource(R.string.details)) { info = true })
                add(click(Icons.Outlined.DeleteForever, stringResource(R.string.lock_delete), primary = true) { confirmDelete = true })
            }
            isLocked -> {
                val moved = stringResource(R.string.moved_out_of_the_locked_folder)
                add(click(Icons.Outlined.LockOpen, stringResource(R.string.lock_unlock)) { c.setVisibility(listOf(a), "timeline", moved) })
                add(click(Icons.Outlined.Info, stringResource(R.string.details)) { info = true })
                add(click(Icons.Outlined.Delete, stringResource(R.string.lock_delete), primary = true) { confirmDelete = false })
            }
            else -> {
                add(click(Icons.Outlined.Share, stringResource(R.string.share)) { shareFlow.start(c, listOf(a)) })
                if (mine) {
                    add(VItem.Toggle(a.isFavorite, if (a.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, if (a.isFavorite) stringResource(R.string.unfavourite) else stringResource(R.string.favourite)) { c.setFavorite(listOf(a), it) })
                    if (a.isImage) add(click(Icons.Outlined.Crop, stringResource(R.string.edit)) { nav.navigate(EditorRoute(a.id)) })
                    else add(click(Icons.Outlined.ContentCut, stringResource(R.string.trim_title)) { nav.navigate(com.oinanleo.immichctrl.m3.ui.nav.TrimRoute(assetId = a.id, localUri = a.localUri, name = a.fileName, takenMs = a.takenAtMs)) })
                }
                add(click(Icons.Outlined.Info, stringResource(R.string.details)) { info = true })
                if (mine) add(click(Icons.Outlined.Delete, stringResource(R.string.lock_delete), primary = true) { if (settings.confirmDelete) confirmDelete = false else c.trash(listOf(a), false) })
            }
        }
    }
    val moreActions = buildList {
        add(click(Icons.Outlined.LibraryAdd, stringResource(R.string.add_to_album)) { pickAlbum = true })
        add(click(Icons.Outlined.Download, stringResource(R.string.save_to_phone)) { c.download(listOf(a)) })
        add(click(Icons.Outlined.Link, stringResource(R.string.share_a_link)) { linkOptions = true })
        add(click(Icons.Outlined.SmartDisplay, stringResource(R.string.slideshow)) { nav.navigate(SlideshowRoute(source.key, pager.currentPage)) })
        if (a.isImage && features.ocr) add(click(Icons.Outlined.TextFields, stringResource(R.string.text_in_this_photo)) { overlay = Overlay.TEXT; ocrLines = null })
        if (a.isImage) add(click(Icons.Outlined.Face, stringResource(R.string.people_in_this_photo)) { overlay = Overlay.FACES; faces = null })
        if (mine) {
            add(VItem.Divider)
            add(click(Icons.Outlined.Sell, stringResource(R.string.tag)) { pickTag = true })
            add(click(Icons.Outlined.CalendarMonth, stringResource(R.string.change_date_and_time)) { pickDate = true })
            add(click(Icons.Outlined.Place, stringResource(R.string.change_location)) { pickPlace = true })
            if (a.visibility == "archive") {
                val back = stringResource(R.string.moved_back_to_photos)
                add(click(Icons.Outlined.Unarchive, stringResource(R.string.unarchive)) { c.setVisibility(listOf(a), "timeline", back) })
            } else if (!isLocked) {
                val archived = stringResource(R.string.archived_2)
                add(click(Icons.Outlined.Archive, stringResource(R.string.archive)) { c.setVisibility(listOf(a), "archive", archived) })
            }
            if (!isLocked) {
                val locked = stringResource(R.string.moved_to_the_locked_folder)
                add(click(Icons.Outlined.Lock, stringResource(R.string.move_to_locked_folder)) { c.setVisibility(listOf(a), "locked", locked) })
            }
        }
        stack?.let { st ->
            if (mine) {
                add(VItem.Divider)
                if (st.primaryAssetId != a.id) {
                    val cover = stringResource(R.string.stack_cover_changed)
                    add(click(Icons.Outlined.ViewCarousel, stringResource(R.string.show_this_on_top_of_the_stack)) { c.runTask(cover) { c.api.setStackPrimary(st.id, a.id); Sources.refreshAll() } })
                }
                val outStack = stringResource(R.string.removed_from_the_stack)
                add(click(Icons.Outlined.RemoveCircleOutline, stringResource(R.string.take_out_of_the_stack)) { c.runTask(outStack) { c.api.removeFromStack(st.id, a.id); Sources.refreshAll() } })
                val unstack = stringResource(R.string.unstacked)
                add(click(Icons.Outlined.Collections, stringResource(R.string.unstack_all)) { c.runTask(unstack) { c.api.deleteStack(st.id); Sources.refreshAll() } })
            }
        }
        if (albumId != null) {
            add(VItem.Divider)
            val cover = stringResource(R.string.album_cover_changed)
            add(click(Icons.Outlined.Image, stringResource(R.string.use_as_album_cover)) { c.runTask(cover) { c.api.updateAlbum(albumId, "albumThumbnailAssetId" to a.id); Sources.refreshAll() } })
            add(click(Icons.Outlined.RemoveCircleOutline, stringResource(R.string.remove_from_album)) { c.removeFromAlbum(albumId, listOf(a)) })
        }
        if (a.onDevice) {
            add(click(Icons.Outlined.PhoneAndroid, stringResource(R.string.delete_from_this_phone_only)) { c.deleteFromPhone(listOf(a)) })
        }
        if (mine) {
            add(VItem.Divider)
            val meta = stringResource(R.string.metadata_refresh_queued)
            add(click(Icons.Outlined.Refresh, stringResource(R.string.refresh_metadata)) { c.runTask(meta) { c.api.runAssetJob(listOf(a.id), "refresh-metadata") } })
            val thumb = stringResource(R.string.thumbnails_queued)
            add(click(Icons.Outlined.Refresh, stringResource(R.string.regenerate_thumbnails)) { c.runTask(thumb) { c.api.runAssetJob(listOf(a.id), "regenerate-thumbnail") } })
            if (!isTrash) {
                val delForever = stringResource(R.string.delete_permanently)
                add(VItem.Click(Icons.Outlined.DeleteForever, delForever, { confirmDelete = true }, error = true))
            }
        }
    }
    // 底部工具栏：官方 ButtonGroup（Google 通话式圆形/胶囊按钮，动态取色，按下联动）。
    // 主操作进组；省略号在组外，点开更多菜单。组内按钮少，不会触发溢出。
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ButtonGroup(
            overflowIndicator = { menuState ->
                ButtonGroupDefaults.OverflowIndicator(menuState = menuState)
            },
        ) {
            mainActions.forEach { item ->
                when (item) {
                    is VItem.Click -> customItem(
                        buttonGroupContent = {
                            ToggleButton(
                                checked = false,
                                onCheckedChange = { item.onClick() },
                                shapes = callButtonShapes(primary = item.primary),
                                colors = callButtonColors(primary = item.primary),
                                contentPadding = if (item.primary) PaddingValues(horizontal = 28.dp, vertical = 14.dp) else PaddingValues(14.dp),
                            ) { Icon(item.icon, item.label) }
                        },
                        menuContent = { state ->
                            DropdownMenuItem(
                                text = { Text(item.label) },
                                leadingIcon = { Icon(item.icon, null) },
                                onClick = { item.onClick(); state.dismiss() },
                            )
                        },
                    )
                    is VItem.Toggle -> customItem(
                        buttonGroupContent = {
                            ToggleButton(
                                checked = item.checked,
                                onCheckedChange = item.onToggle,
                                shapes = callButtonShapes(primary = false),
                                colors = callButtonColors(primary = false),
                                contentPadding = PaddingValues(14.dp),
                            ) { Icon(item.icon, item.label) }
                        },
                        menuContent = { state ->
                            DropdownMenuItem(
                                text = { Text(item.label) },
                                leadingIcon = { Icon(item.icon, null) },
                                onClick = { item.onToggle(!item.checked); state.dismiss() },
                            )
                        },
                    )
                    else -> Unit
                }
            }
        }
        Surface(
            onClick = { more = true },
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Icon(Icons.Filled.MoreHoriz, stringResource(R.string.more), Modifier.padding(14.dp), tint = MaterialTheme.colorScheme.onSurface)
        }
    }
    Box {
        DropdownMenu(
            expanded = more,
            onDismissRequest = { more = false },
            scrollState = rememberScrollState(),
        ) {
            moreActions.forEach { item ->
                when (item) {
                    is VItem.Divider -> HorizontalDivider()
                    is VItem.Click -> DropdownMenuItem(
                        text = { Text(item.label) },
                        onClick = { more = false; item.onClick() },
                        leadingIcon = { Icon(item.icon, null) },
                        colors = if (item.error) MenuDefaults.itemColors(
                            textColor = MaterialTheme.colorScheme.error,
                            leadingIconColor = MaterialTheme.colorScheme.error,
                        ) else MenuDefaults.itemColors(),
                    )
                    else -> Unit
                }
            }
        }
    }
        }
    }

    shareFlow.Dialog()

    val a = current
    if (info && a != null) {
        InfoSheet(
            a,
            onDismiss = { info = false },
            onEditDate = { info = false; pickDate = true },
            onEditLocation = { info = false; pickPlace = true },
        )
    }


    if (pickAlbum && a != null) {
        AlbumPickerSheet(onDismiss = { pickAlbum = false }) { id, name ->
            pickAlbum = false
            if (id == null) {
                c.runTask {
                    val album = c.api.createAlbum(name, if (a.isRemote) listOf(a.id) else emptyList())
                    if (a.isLocalOnly) c.addToAlbum(album.id, name, listOf(a))
                    c.toast(Strings.str(R.string.created, name))
                    Sources.refreshAll()
                }
            } else c.addToAlbum(id, name, listOf(a))
        }
    }
    if (pickTag && a != null) TagPickerSheet(listOf(a), onDismiss = { pickTag = false })
    if (pickDate && a != null) {
        DateTimeDialog(a.localDateTime, onDismiss = { pickDate = false }) { iso ->
            pickDate = false
            c.setDate(listOf(a), iso)
        }
    }
    if (pickPlace && a != null) {
        LocationDialog(onDismiss = { pickPlace = false }) { lat, lon, _ ->
            pickPlace = false
            c.setLocation(listOf(a), lat, lon)
        }
    }
    if (linkOptions && a != null) {
        SharedLinkDialog(stringResource(R.string.share_a_link), allowUploadOption = false, onDismiss = { linkOptions = false }) { o ->
            linkOptions = false
            c.shareLink(listOf(a), o)
        }
    }

    confirmDelete?.let { permanent ->
        if (a == null) {
            confirmDelete = null
            return@let
        }
        if (permanent) {
            ConfirmDialog(
                stringResource(R.string.delete_permanently_3),
                stringResource(R.string.it_ll_be_removed_from_the_server_for),
                stringResource(R.string.lock_delete),
                onDismiss = { confirmDelete = null },
            ) { c.trash(listOf(a), true); confirmDelete = null }
        } else if (a.isLocalOnly) {
            ConfirmDialog(
                stringResource(R.string.delete_from_this_phone_2),
                stringResource(R.string.it_isn_t_backed_up_so_it_s_gone_for),
                stringResource(R.string.lock_delete),
                onDismiss = { confirmDelete = null },
            ) { c.trash(listOf(a), false); confirmDelete = null }
        } else {
            ConfirmDialog(
                stringResource(R.string.move_to_the_trash_2),
                stringResource(R.string.you_can_restore_it_from_the_trash_in, c.serverConfig.value.trashDays),
                stringResource(R.string.move_to_trash),
                onDismiss = { confirmDelete = null },
            ) { c.trash(listOf(a), false); confirmDelete = null }
        }
    }
}
}

/** 查看器底部按钮组的操作项：普通点击 / 收藏切换 / 自定义（带错误色）。 */
/** 通话式按钮形状：普通圆形，主操作胶囊。 */
@Composable
private fun callButtonShapes(primary: Boolean): ToggleButtonShapes {
    val shape: Shape = if (primary) RoundedCornerShape(percent = 50) else CircleShape
    val pressed = RoundedCornerShape(percent = 35)
    return ToggleButtonShapes(
        shape = shape,
        pressedShape = pressed,
        checkedShape = shape,
    )
}

/** 通话式按钮配色：普通为浅容器色，主操作（删除）为错误色胶囊，选中为次要容器色。 */
@Composable
private fun callButtonColors(primary: Boolean) =
    if (primary) {
        ToggleButtonDefaults.colors(
            checkedContainerColor = MaterialTheme.colorScheme.error,
            checkedContentColor = MaterialTheme.colorScheme.onError,
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError,
        )
    } else {
        ToggleButtonDefaults.colors(
            checkedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
            checkedContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
        )
    }

private const val SHARED_DISABLED = false // 打开共享元素放大动画

private sealed interface VItem {
    data class Click(val icon: ImageVector, val label: String, val onClick: () -> Unit, val error: Boolean = false, val primary: Boolean = false) : VItem
    data class Toggle(val checked: Boolean, val icon: ImageVector, val label: String, val onToggle: (Boolean) -> Unit) : VItem
    data object Divider : VItem
}
