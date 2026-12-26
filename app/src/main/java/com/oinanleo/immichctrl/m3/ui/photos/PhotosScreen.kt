package com.oinanleo.immichctrl.m3.ui.photos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Spacer
import com.oinanleo.immichctrl.m3.ui.components.CtrlAvatarButton
import com.oinanleo.immichctrl.m3.ui.components.CtrlLabel
import com.oinanleo.immichctrl.m3.ui.components.CtrlSquareButton
import com.oinanleo.immichctrl.m3.ui.components.CtrlTopBar
import com.oinanleo.immichctrl.m3.ui.components.LocalWideRail
import com.oinanleo.immichctrl.m3.ui.theme.CtrlColors
import com.oinanleo.immichctrl.m3.ui.theme.CtrlShapes
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.oinanleo.immichctrl.m3.ui.components.ConfirmDialog
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.CarouselItemDrawInfo
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Rect
import com.oinanleo.immichctrl.m3.ui.viewer.ViewerOverlay
import com.oinanleo.immichctrl.m3.ui.viewer.rememberViewerOverlayState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.WorkInfo
import com.oinanleo.immichctrl.m3.container
import com.oinanleo.immichctrl.m3.data.api.MemoryDto
import com.oinanleo.immichctrl.m3.data.api.TimelineQuery
import com.oinanleo.immichctrl.m3.data.api.memories
import com.oinanleo.immichctrl.m3.data.settings.GroupBy
import com.oinanleo.immichctrl.m3.data.settings.PhotoLayout
import com.oinanleo.immichctrl.m3.ui.components.AssetThumb
import com.oinanleo.immichctrl.m3.ui.components.MessageView
import com.oinanleo.immichctrl.m3.ui.components.UserAvatar
import com.oinanleo.immichctrl.m3.ui.components.ProfileAvatar
import com.oinanleo.immichctrl.m3.ui.components.rememberLoader
import com.oinanleo.immichctrl.m3.ui.components.yearsAgo
import com.oinanleo.immichctrl.m3.ui.nav.BackupRoute
import com.oinanleo.immichctrl.m3.ui.nav.LocalNavigator
import com.oinanleo.immichctrl.m3.ui.nav.MemoryRoute
import com.oinanleo.immichctrl.m3.ui.nav.YouRoute
import com.oinanleo.immichctrl.m3.ui.theme.Gutter
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import androidx.compose.ui.res.stringResource
import com.oinanleo.immichctrl.m3.Strings
import com.oinanleo.immichctrl.m3.R
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.input.nestedscroll.nestedScroll

/** The Photos tab: everything on the server, newest first, with memories on top. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotosScreen() {
    val c = LocalContext.current.container
    val nav = LocalNavigator.current
    val settings by c.settings.settings.collectAsStateWithLifecycle()
    val session by c.sessions.active.collectAsStateWithLifecycle()
    val work by c.backup.work.collectAsStateWithLifecycle(emptyList())
    val acc = session?.account
    val source = rememberTimeline(
        "photos:${settings.withPartners}",
        TimelineQuery(visibility = "timeline", withPartners = settings.withPartners, withStacked = true, order = "desc"),
        withLocal = true,
    )
    // New photos on the phone, a finished backup or the "show phone photos" setting: merge again.
    val localVersion by c.local.version.collectAsStateWithLifecycle()
    var seenVersion by remember { mutableIntStateOf(localVersion) }
    LaunchedEffect(localVersion, settings.showLocal) {
        if (localVersion != seenVersion) {
            seenVersion = localVersion
            source.refresh(silent = true)
        }
    }
    var toggleReadOnly by remember { mutableStateOf(false) }
    // 时间地点胶囊：当前网格顶部的分组 + 聚合地点
    var currentSection by remember { mutableStateOf<GridSection?>(null) }
    val selection = remember { Selection() }
    // viewer 覆盖层：打开的照片 + 缩略图位置（供打开缩放动画）
    val viewerState = rememberViewerOverlayState()
    val thumbBounds = remember { mutableStateMapOf<String, Rect>() }
    var pendingSelect by remember { mutableStateOf<GridSection?>(null) }
    val memories = rememberLoader("memories") {
        if (!settings.showMemories) emptyList()
        else c.api.memories(OffsetDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE)).filter { it.assets.isNotEmpty() }
    }
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val density = LocalDensity.current
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val topBarState = scrollBehavior.state
    // 顶栏展开高度 = 状态栏 + 内容（工具栏 + 大标题）。内容只在首次布局量一次，收起时不再重测，
    // 否则会越收越短、grid 的 topPadding 跟着漂移。
    val statusBarPx = with(density) { top.toPx() }
    var innerContentPx by remember { mutableFloatStateOf(with(density) { 100.dp.toPx() }) }
    var topBarMeasured by remember { mutableStateOf(false) }
    val expandedHeightPx = innerContentPx + statusBarPx
    val visibleHeightPx = (expandedHeightPx + topBarState.heightOffset).coerceIn(0f, expandedHeightPx)
    val pageBg = MaterialTheme.colorScheme.background
    val backingUp = work.any { it.state == WorkInfo.State.RUNNING }
    // 照片视图布局：标准/月 -> 按月分组，日 -> 按日分组
    val groupBy = when (settings.photoLayout) {
        PhotoLayout.DAY -> GroupBy.DAY
        else -> GroupBy.MONTH
    }
    fun sectionAssets(sec: GridSection): List<com.oinanleo.immichctrl.m3.data.api.Asset> {
        val b = source.buckets.getOrNull(sec.bucketIndex) ?: return emptyList()
        val assets = b.assets ?: return emptyList()
        return if (sec.date != null) assets.filter { it.localDate == sec.date } else assets
    }
    fun selectedSectionAll(sec: GridSection): Boolean {
        val target = sectionAssets(sec)
        return target.isNotEmpty() && target.all { it.id in selection }
    }
    fun toggleSection(sec: GridSection) {
        source.ensureLoaded(sec.bucketIndex)
        pendingSelect = sec
    }
    // 等分组照片加载完成后批量选中/取消（不依赖当前可见 Item）
    LaunchedEffect(source.buckets, pendingSelect) {
        val sec = pendingSelect ?: return@LaunchedEffect
        val target = sectionAssets(sec)
        if (target.isEmpty()) return@LaunchedEffect
        val allSelected = target.all { it.id in selection }
        if (allSelected) target.forEach { selection.items.remove(it.id) }
        else target.forEach { selection.items[it.id] = it }
        pendingSelect = null
    }

    CompositionLocalProvider(LocalThumbBounds provides thumbBounds) {
    Box(Modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection)) {
        SourceGrid(
            source = source,
        context = SelectionContext.TIMELINE,
        topPadding = with(density) { visibleHeightPx.toDp() },
        // The title row's backup and profile buttons sit where the fast scroller's strip would be.
        scrollerTopInset = with(density) { visibleHeightPx.toDp() } + 16.dp,
        groupBy = groupBy,
        onSectionChange = { currentSection = it },
        selection = selection,
        openViewer = { key, i, id -> viewerState.show(key, i, id, thumbBounds[id]) },
        empty = {
            MessageView(
                Icons.Outlined.PhotoLibrary,
                stringResource(R.string.no_photos_yet),
                stringResource(R.string.turn_on_backup_to_upload_this_phone),
                actionLabel = stringResource(R.string.set_up_backup),
                onAction = { nav.navigate(BackupRoute) },
            )
        },
        header = {
            item(key = "photos-header") {
                val list = memories.value.orEmpty()
                if (settings.showMemories && list.isNotEmpty()) {
                    val carouselState = rememberCarouselState { list.size }
                    HorizontalMultiBrowseCarousel(
                        state = carouselState,
                        modifier = Modifier.fillMaxWidth().height(205.dp),
                        preferredItemWidth = 186.dp,
                        itemSpacing = 8.dp,
                        contentPadding = PaddingValues(horizontal = 16.dp),
                    ) { index ->
                        MemoryCard(
                            list[index],
                            modifier = Modifier.maskClip(MaterialTheme.shapes.extraLarge),
                            itemDrawInfo = carouselItemDrawInfo,
                        ) { nav.navigate(MemoryRoute(list[index].id)) }
                    }
                }
            }
        },
    )

        // 顶栏真实布局折叠：测量高度随 heightOffset 收缩，内容被 clipToBounds 裁掉，背景用不透明页面色。
        // 不再用 graphicsLayer 位移（那只会移绘制层，不改变占位，导致内容穿透、文字按钮悬浮）。
        Column(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .then(if (topBarMeasured) Modifier.height(with(density) { visibleHeightPx.toDp() }) else Modifier)
                .clipToBounds()
                .background(pageBg)
                .statusBarsPadding(),
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    // onGloballyPositioned 放在 padding 之前，测的是「含 padding 的完整高度」；
                    // 之前放在 padding 之后，只测到内容（不含 8+4dp padding），少了 12dp，标题底部被裁。
                    .onGloballyPositioned { coords ->
                        val h = coords.size.height.toFloat()
                        if (h > 0f && !topBarMeasured) {
                            topBarMeasured = true
                            // +2dp 余量：避免 dp↔px 往返的 1px 舍入
                            innerContentPx = h + with(density) { 2.dp.toPx() }
                            topBarState.heightOffsetLimit = -(innerContentPx + statusBarPx)
                        }
                    }
                    .padding(start = Gutter, end = Gutter, top = 8.dp, bottom = 4.dp),
            ) {
                CtrlTopBar(
                    title = when {
                        settings.readOnly -> stringResource(R.string.read_only_mode)
                        backingUp -> stringResource(R.string.backing_up)
                        settings.backupEnabled -> stringResource(R.string.backup_is_on)
                        else -> stringResource(R.string.backup_is_off)
                    },
                    trailing = {
                        if (!LocalWideRail.current) {
                        if (settings.readOnly) {
                        Icon(Icons.Outlined.Lock, stringResource(R.string.read_only_mode), tint = CtrlColors.AccentText, modifier = Modifier.padding(end = 4.dp).size(20.dp))
                    } else {
                        val backupLabel = when {
                            backingUp -> stringResource(R.string.backing_up)
                            settings.backupEnabled -> stringResource(R.string.backup_is_on)
                            else -> stringResource(R.string.backup_is_off)
                        }
                        CtrlSquareButton(
                            when {
                                backingUp -> Icons.Outlined.CloudUpload
                                settings.backupEnabled -> Icons.Outlined.CloudDone
                                else -> Icons.Outlined.CloudOff
                            },
                            backupLabel,
                            onClick = { nav.navigate(BackupRoute) },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (backingUp) LinearProgressIndicator(Modifier.width(22.dp), strokeCap = StrokeCap.Round)
                                Icon(
                                    when {
                                        backingUp -> Icons.Outlined.CloudUpload
                                        settings.backupEnabled -> Icons.Outlined.CloudDone
                                        else -> Icons.Outlined.CloudOff
                                    },
                                    null,
                                    Modifier.size(if (backingUp) 14.dp else 20.dp),
                                    tint = if (settings.backupEnabled || backingUp) CtrlColors.AccentText else CtrlColors.Muted,
                                )
                            }
                        }
                    }
                    if (acc != null) {
                        // 长按头像进入/退出只读模式
                        CtrlAvatarButton(
                            stringResource(R.string.you),
                            onClick = {
                                if (settings.readOnly) toggleReadOnly = true else nav.navigate(YouRoute)
                            },
                            onLongClick = { toggleReadOnly = true },
                        ) { ProfileAvatar(acc.userId, acc.name) }
                    }
                        } else if (settings.readOnly) {
                        Icon(Icons.Outlined.Lock, stringResource(R.string.read_only_mode), tint = CtrlColors.AccentText, modifier = Modifier.padding(end = 4.dp).size(20.dp))
                    }
                })
                Spacer(Modifier.height(2.dp))
                Text(
                    stringResource(R.string.photos),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold),
                )
            }
        }
        // 悬浮层：时间地点胶囊（屏幕水平居中），点击选中/取消该分组
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(top = with(density) { maxOf(visibleHeightPx, statusBarPx).toDp() } + 8.dp),
        ) {
            currentSection?.let { sec ->
                DateLocationPill(
                    sec,
                    selected = selectedSectionAll(sec),
                    onClick = { toggleSection(sec) },
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        }
        ViewerOverlay(viewerState)
    }
    }

    if (toggleReadOnly) {
        ReadOnlyDialog(settings.readOnly, onDismiss = { toggleReadOnly = false })
    }
}

/** Turning read-only mode on is a tap; turning it off asks for the phone's lock when there is one. */
@Composable
private fun ReadOnlyDialog(on: Boolean, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val c = context.container
    val scope = rememberCoroutineScope()
    fun set(v: Boolean) = scope.launch { c.settings.update { it.copy(readOnly = v) } }
    ConfirmDialog(
        if (on) stringResource(R.string.leave_read_only_mode) else stringResource(R.string.turn_on_read_only_mode),
        if (on) stringResource(R.string.everything_can_be_changed_and) else stringResource(R.string.only_photos_can_be_browsed_and),
        if (on) stringResource(R.string.turn_off) else stringResource(R.string.turn_on),
        destructive = false,
        onDismiss = onDismiss,
    ) {
        onDismiss()
        set(!on)
    }
}

@Composable
private fun MemoryCard(
    m: MemoryDto,
    modifier: Modifier = Modifier,
    itemDrawInfo: CarouselItemDrawInfo? = null,
    onClick: () -> Unit,
) {
    val cover = m.assets.first()
    Box(modifier.fillMaxSize().clickable(onClick = onClick)) {
        AssetThumb(cover.id, cover.thumbhash, Modifier.fillMaxSize(), size = "preview")
        Box(
            Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.62f)))),
        )
        Text(
            if (m.type == "on_this_day") yearsAgo(m.data.year) else m.data.personName ?: stringResource(R.string.memory),
            style = MaterialTheme.typography.titleSmall,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Visible,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .graphicsLayer {
                    val info = itemDrawInfo
                    if (info != null) {
                        // 文字钉在 mask 左边界；窄卡时按宽度渐隐，避免显示残缺文字
                        translationX = info.maskRect.left
                        val range = info.maxSize - info.minSize
                        alpha = if (range > 0f) ((info.size - info.minSize) / range).coerceIn(0f, 1f) else 1f
                    }
                }
                .padding(horizontal = 12.dp, vertical = 10.dp),
        )
    }
}
