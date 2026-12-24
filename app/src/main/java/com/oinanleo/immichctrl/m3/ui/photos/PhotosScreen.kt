package com.oinanleo.immichctrl.m3.ui.photos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Spacer
import com.oinanleo.immichctrl.m3.ui.components.CtrlAvatarButton
import com.oinanleo.immichctrl.m3.ui.components.CtrlLabel
import com.oinanleo.immichctrl.m3.ui.components.CtrlSquareButton
import com.oinanleo.immichctrl.m3.ui.components.CtrlTopBar
import com.oinanleo.immichctrl.m3.ui.theme.CtrlColors
import com.oinanleo.immichctrl.m3.ui.theme.CtrlShapes
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
    val memories = rememberLoader("memories") {
        if (!settings.showMemories) emptyList()
        else c.api.memories(OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)).filter { it.assets.isNotEmpty() }
    }
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val density = LocalDensity.current
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val topBarState = scrollBehavior.state
    var topBarHeightPx by remember { mutableFloatStateOf(with(density) { (top + 64.dp).toPx() }) }
    val backingUp = work.any { it.state == WorkInfo.State.RUNNING }

    Box(Modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection)) {
        SourceGrid(
            source = source,
        context = SelectionContext.TIMELINE,
        topPadding = with(density) { (topBarHeightPx + topBarState.heightOffset).coerceAtLeast(0f).toDp() },
        // The title row's backup and profile buttons sit where the fast scroller's strip would be.
        scrollerTopInset = with(density) { (topBarHeightPx + topBarState.heightOffset).coerceAtLeast(0f).toDp() } + 16.dp,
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
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = Gutter, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(list, key = { it.id }) { m -> MemoryCard(m) { nav.navigate(MemoryRoute(m.id)) } }
                    }
                }
            }
        },
    )

        // 顶部悬浮条：跟随滚动手势收起/展开（Enter Always），背景渐变与页面融合、无硬分界
        Column(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .onGloballyPositioned { coords ->
                    val h = coords.size.height.toFloat()
                    if (h > 0f) topBarHeightPx = h
                },
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.surfaceContainer.copy(alpha = topBarState.collapsedFraction),
                    )
                    .statusBarsPadding(),
            ) {
            Column(Modifier.fillMaxWidth().padding(start = Gutter, end = Gutter, top = 8.dp, bottom = 4.dp)) {
                CtrlTopBar(
                    title = when {
                        settings.readOnly -> stringResource(R.string.read_only_mode)
                        backingUp -> stringResource(R.string.backing_up)
                        settings.backupEnabled -> stringResource(R.string.backup_is_on)
                        else -> stringResource(R.string.backup_is_off)
                    },
                    trailing = {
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
                })
            }
            }
            Text(
                stringResource(R.string.photos),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = Gutter, end = Gutter, top = 2.dp, bottom = 4.dp)
                    .onGloballyPositioned { coords ->
                        val h = coords.size.height.toFloat()
                        if (h > 0f) topBarState.heightOffsetLimit = -h
                    }
                    .graphicsLayer {
                        translationY = topBarState.heightOffset
                        alpha = 1f - topBarState.collapsedFraction
                    },
            )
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
private fun MemoryCard(m: MemoryDto, onClick: () -> Unit) {
    val cover = m.assets.first()
    Box(
        Modifier
            .width(112.dp)
            .height(160.dp)
            .clip(CtrlShapes.Card)
            .clickable(onClick = onClick),
    ) {
        AssetThumb(cover.id, cover.thumbhash, Modifier.fillMaxSize(), size = "preview")
        Box(
            Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.62f)))),
        )
        Text(
            if (m.type == "on_this_day") yearsAgo(m.data.year) else m.data.personName ?: stringResource(R.string.memory),
            style = MaterialTheme.typography.titleSmall,
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.BottomStart).padding(10.dp),
        )
    }
}
