@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package com.oinanleo.immichctrl.m3.ui.photos
import java.time.YearMonth

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardArrowDown
import com.oinanleo.immichctrl.m3.ui.nav.LocalAnimatedScope
import com.oinanleo.immichctrl.m3.ui.nav.LocalSharedTransitionScope
import com.oinanleo.immichctrl.m3.ui.theme.CtrlColors
import com.oinanleo.immichctrl.m3.ui.theme.CtrlShapes
import com.oinanleo.immichctrl.m3.ui.theme.CtrlType
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.MotionPhotosOn
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.oinanleo.immichctrl.m3.data.api.Asset
import com.oinanleo.immichctrl.m3.data.settings.GroupBy
import com.oinanleo.immichctrl.m3.data.timeline.AssetSource
import com.oinanleo.immichctrl.m3.data.timeline.PagedSource
import com.oinanleo.immichctrl.m3.data.timeline.SourceState
import com.oinanleo.immichctrl.m3.ui.components.AssetThumb
import com.oinanleo.immichctrl.m3.ui.components.Badge
import com.oinanleo.immichctrl.m3.ui.components.ErrorView
import com.oinanleo.immichctrl.m3.ui.components.LoadingView
import com.oinanleo.immichctrl.m3.ui.components.LocalBottomClearance
import com.oinanleo.immichctrl.m3.ui.components.MessageView
import com.oinanleo.immichctrl.m3.ui.components.dayLabel
import com.oinanleo.immichctrl.m3.ui.components.formatClock
import com.oinanleo.immichctrl.m3.ui.theme.Gutter
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import androidx.compose.ui.res.stringResource
import com.oinanleo.immichctrl.m3.container
import com.oinanleo.immichctrl.m3.R

// ---------------------------------------------------------------------------------------------
// Selection
// ---------------------------------------------------------------------------------------------

/** Selected assets, by id. Survives scrolling; cleared by the screen. */
class Selection {
    val items = mutableStateMapOf<String, Asset>()
    val active: Boolean get() = items.isNotEmpty()
    val size: Int get() = items.size
    val ids: Set<String> get() = items.keys.toSet()
    val assets: List<Asset> get() = items.values.toList()

    operator fun contains(id: String) = items.containsKey(id)
    fun toggle(a: Asset) {
        if (items.containsKey(a.id)) items.remove(a.id) else items[a.id] = a
    }
    fun set(a: Asset, selected: Boolean) {
        if (selected) items[a.id] = a else items.remove(a.id)
    }
    fun clear() = items.clear()
}

// ---------------------------------------------------------------------------------------------
// Layout
// ---------------------------------------------------------------------------------------------

// The rows themselves, and how they are worked out from the buckets, are in GridModel.kt.

// ---------------------------------------------------------------------------------------------
// The grid
// ---------------------------------------------------------------------------------------------

/**
 * Photo grid for any [AssetSource]. Tap opens, long-press starts selecting (keep dragging to select
 * a run), pinch changes the number of columns, the right edge has a fast scroller.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AssetGrid(
    source: AssetSource,
    selection: Selection,
    columns: Int,
    onColumnsChange: (Int) -> Unit,
    onOpen: (index: Int, asset: Asset) -> Unit,
    modifier: Modifier = Modifier,
    groupBy: GroupBy = GroupBy.DAY,
    state: LazyListState = rememberLazyListState(),
    topPadding: androidx.compose.ui.unit.Dp = 0.dp,
    /** Keeps the fast scroller's touch strip clear of buttons in a title row above the grid. */
    scrollerTopInset: androidx.compose.ui.unit.Dp = 0.dp,
    selectable: Boolean = true,
    /** Cloud icons for photos only on this phone, or backed up from it. */
    indicator: Boolean = false,
    empty: @Composable () -> Unit = { MessageView(Icons.Outlined.PhotoLibrary, stringResource(R.string.nothing_here_yet)) },
    header: (LazyListScope.() -> Unit)? = null,
    /** 当前分组（月/日 + 聚合地点）变化时回调，供顶部时间地点胶囊显示。 */
    onSectionChange: ((GridSection?) -> Unit)? = null,
) {
    val cols = columns.coerceIn(2, 7)
    // Only the months that changed are worked out again (see GridBuilder); the list is the same as a full rebuild.
    val gridBuilder = remember(source) { GridBuilder() }
    val gridItems = remember(gridBuilder, source.buckets, cols, groupBy) { gridBuilder.build(source.buckets, cols, groupBy) }
    val byKey = remember(gridItems) { gridItems.associateBy { it.key } }
    val headerCount = if (header != null) 1 else 0
    // 月份分组在网格中的位置（年份/月份 -> LazyColumn item index），供快速滚动定位
    val dateSections = remember(gridItems, source.buckets, headerCount) {
        buildList {
            gridItems.forEachIndexed { i, g ->
                if (g is MonthHeader) {
                    val bucket = source.buckets.getOrNull(g.bucket) ?: return@forEachIndexed
                    val ym = runCatching { YearMonth.parse(bucket.key.take(7)) }.getOrNull() ?: return@forEachIndexed
                    add(DateSection(ym.year, ym.monthValue, headerCount + i, bucket.label ?: g.label))
                }
            }
        }
    }
    // 当前分组（月/日），只在跨分组时变化，供时间地点胶囊监听
    val sectionKey by remember(gridItems, headerCount) {
        derivedStateOf {
            val gi = state.firstVisibleItemIndex - headerCount
            if (gi < 0) return@derivedStateOf null
            val ms = dateSections.lastOrNull { (it.itemIndex - headerCount) <= gi } ?: return@derivedStateOf null
            val monthGi = ms.itemIndex - headerCount
            var dayKey: String? = null
            for (i in gi downTo monthGi) {
                val g = gridItems.getOrNull(i)
                if (g is DayHeader) { dayKey = g.key; break }
            }
            ms.itemIndex to dayKey
        }
    }
    val currentOnSectionChange by rememberUpdatedState(onSectionChange)
    LaunchedEffect(sectionKey, gridItems) {
        val key = sectionKey
        if (key == null) { currentOnSectionChange?.invoke(null); return@LaunchedEffect }
        val (monthItemIndex, dayKey) = key
        val monthGi = monthItemIndex - headerCount
        val nextMonthGi = dateSections.firstOrNull { it.itemIndex - headerCount > monthGi }?.let { it.itemIndex - headerCount } ?: gridItems.size
        var day: DayHeader? = null
        var dayGi = -1
        if (dayKey != null) {
            for (i in monthGi until nextMonthGi) {
                val g = gridItems.getOrNull(i)
                if (g is DayHeader && g.key == dayKey) { day = g; dayGi = i; break }
            }
        }
        val from = if (day != null) dayGi else monthGi
        val to = if (day != null) {
            var t = nextMonthGi - 1
            for (i in dayGi + 1 until nextMonthGi) if (gridItems[i] is DayHeader) { t = i - 1; break }
            t
        } else nextMonthGi - 1
        val cities = mutableListOf<String>()
        for (i in from..to) {
            val g = gridItems.getOrNull(i) ?: continue
            if (g is AssetRow) g.assets.forEach { a -> a.city?.takeIf { it.isNotBlank() }?.let { c -> if (c !in cities && cities.size < 3) cities.add(c) } }
        }
        val ms = dateSections.firstOrNull { it.itemIndex == monthItemIndex }
        val monthHeader = gridItems.getOrNull(monthGi) as? MonthHeader
        currentOnSectionChange?.invoke(GridSection(
            year = ms?.year ?: 0,
            month = ms?.month ?: 0,
            date = day?.date,
            cities = cities,
            bucketIndex = monthHeader?.bucket ?: -1,
        ))
    }

    // 从查看器的日期行点进来的：滚动到这张照片（时间轴预览）
    val focusContainer = LocalContext.current.container
    val focus = focusContainer.focusAsset.collectAsStateWithLifecycle()
    LaunchedEffect(focus.value, gridItems) {
        val id = focus.value ?: return@LaunchedEffect
        val idx = gridItems.indexOfFirst { it is AssetRow && it.assets.any { x -> x.id == id } }
        if (idx >= 0) {
            state.scrollToItem(idx + headerCount)
            focusContainer.focusAsset.value = null
        }
    }
    val clearance = LocalBottomClearance.current
    val navBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottom = (if (clearance > 0.dp) clearance else navBar) + 24.dp
    val haptics = LocalHapticFeedback.current

    // Load month buckets as they come near the screen.
    LaunchedEffect(source, gridItems) {
        snapshotFlow {
            val vis = state.layoutInfo.visibleItemsInfo
            if (vis.isEmpty()) null else (vis.first().index to vis.last().index)
        }.distinctUntilChanged().collect { range ->
            range ?: return@collect
            val from = (range.first - headerCount - 30).coerceAtLeast(0)
            val to = (range.second - headerCount + 30).coerceAtMost(gridItems.lastIndex)
            if (from > to) return@collect
            val wanted = (from..to).mapNotNullTo(HashSet()) { gridItems.getOrNull(it)?.takeIf { g -> g is PlaceholderRow }?.bucket }
            wanted.forEach { source.ensureLoaded(it) }
            if (source.canLoadMore && range.second >= headerCount + gridItems.size - 8) source.loadMore()
        }
    }

    // ---- drag-to-select state ----
    var gridWidth by remember { mutableIntStateOf(1) }
    var dragAnchor by remember { mutableStateOf<Int?>(null) }
    var dragBase by remember { mutableStateOf<Map<String, Asset>>(emptyMap()) }
    var dragPos by remember { mutableStateOf<Offset?>(null) }
    var autoScroll by remember { mutableFloatStateOf(0f) }
    val currentItems by rememberUpdatedState(gridItems)
    val currentByKey by rememberUpdatedState(byKey)
    val currentCols by rememberUpdatedState(cols)
    val currentSelection by rememberUpdatedState(selection)
    val currentOnOpen by rememberUpdatedState(onOpen)
    val currentOnColumns by rememberUpdatedState(onColumnsChange)
    val density = LocalDensity.current
    val edgePx = with(density) { 72.dp.toPx() }

    // 每行（LazyColumn item）的像素边界，用于快速滚动像素级定位：
    // 照片行是正方形（cellWidth + 2dp 底间距），月份头/日头是固定文字行高，头部记忆行固定 176dp。
    val rowInfos = remember(gridItems, headerCount, gridWidth, cols, density.density, density.fontScale) {
        val cellGapPx = with(density) { (4 + 2 * (cols - 1)).dp.toPx() }
        val cellWidthPx = (gridWidth - cellGapPx) / cols
        val assetRowPx = cellWidthPx + with(density) { 2.dp.toPx() }
        val monthPx = with(density) { (22 + 4).dp.toPx() } + with(density) { 24.sp.toPx() }
        val dayPx = with(density) { (8 + 6).dp.toPx() } + with(density) { 20.sp.toPx() }
        buildList {
            var y = 0f
            if (headerCount > 0) {
                val h = with(density) { 176.dp.toPx() }
                add(GridRowInfo(0, y, h)); y += h
            }
            gridItems.forEachIndexed { i, g ->
                val h = when (g) {
                    is MonthHeader -> monthPx
                    is DayHeader -> dayPx
                    is AssetRow, is PlaceholderRow -> assetRowPx
                }
                add(GridRowInfo(headerCount + i, y, h))
                y += h
            }
        }
    }

    /** Which asset (global index) is under a point in the list. */
    fun hit(pos: Offset): Pair<Int, Asset>? {
        val info = state.layoutInfo
        val y = pos.y.toInt() + info.viewportStartOffset
        val item = info.visibleItemsInfo.firstOrNull { y >= it.offset && y < it.offset + it.size } ?: return null
        val row = (item.key as? String)?.let { currentByKey[it] } as? AssetRow ?: return null
        val col = (pos.x / (gridWidth.toFloat() / currentCols)).toInt().coerceIn(0, currentCols - 1)
        val a = row.assets.getOrNull(col) ?: return null
        return (row.start + col) to a
    }

    fun applyDrag(pos: Offset) {
        val anchor = dragAnchor ?: return
        val (idx, _) = hit(pos) ?: return
        val lo = minOf(anchor, idx)
        val hi = maxOf(anchor, idx)
        val sel = currentSelection
        val wanted = HashMap(dragBase)
        for (i in lo..hi) source.assetAt(i)?.let { wanted[it.id] = it }
        sel.items.keys.filterNot { it in wanted }.forEach { sel.items.remove(it) }
        wanted.forEach { (k, v) -> if (!sel.items.containsKey(k)) sel.items[k] = v }
    }

    // While dragging a selection near the top or bottom edge, keep scrolling.
    val scrollingAtEdge = autoScroll != 0f
    LaunchedEffect(scrollingAtEdge) {
        if (!scrollingAtEdge) return@LaunchedEffect
        while (isActive && autoScroll != 0f) {
            state.scrollBy(autoScroll)
            dragPos?.let { applyDrag(it) }
            delay(16)
        }
    }

    val touchSlop = LocalViewConfiguration.current.touchSlop
    val longPressMs = LocalViewConfiguration.current.longPressTimeoutMillis

    val content: @Composable () -> Unit = {
        when (val s = source.state) {
            is SourceState.Loading -> if (source.buckets.isEmpty()) LoadingView() else Unit
            is SourceState.Failed -> if (source.buckets.isEmpty()) ErrorView(s.message) { source.refresh() } else Unit
            else -> Unit
        }
        val showList = source.buckets.isNotEmpty() || (source.state is SourceState.Ready)
        if (showList) {
            Box(Modifier.fillMaxSize()) {
                LazyColumn(
                    state = state,
                    contentPadding = PaddingValues(top = topPadding, bottom = bottom),
                    modifier = Modifier
                        .fillMaxSize()
                        .onSizeChanged { gridWidth = it.width.coerceAtLeast(1) }
                        // Pinch: two fingers change the column count (consumed before the list can scroll).
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                var zoom = 1f
                                do {
                                    val ev = awaitPointerEvent(PointerEventPass.Initial)
                                    if (ev.changes.count { it.pressed } >= 2) {
                                        zoom *= ev.calculateZoom()
                                        if (zoom > 1.3f) {
                                            currentOnColumns(currentCols - 1)
                                            zoom = 1f
                                        } else if (zoom < 0.77f) {
                                            currentOnColumns(currentCols + 1)
                                            zoom = 1f
                                        }
                                        ev.changes.forEach { it.consume() }
                                    }
                                } while (ev.changes.any { it.pressed })
                            }
                        }
                        // Tap to open (or toggle while selecting); long-press and drag to select a run.
                        .pointerInput(selectable) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                var cancelled = false
                                var tapped = false
                                val result = withTimeoutOrNull(longPressMs) {
                                    while (true) {
                                        val ev = awaitPointerEvent()
                                        val ch = ev.changes.firstOrNull { it.id == down.id }
                                        if (ch == null || ev.changes.size > 1) {
                                            cancelled = true
                                            break
                                        }
                                        if (ch.changedToUp()) {
                                            tapped = !ch.isConsumed
                                            break
                                        }
                                        if (ch.isConsumed || (ch.position - down.position).getDistance() > touchSlop) {
                                            cancelled = true
                                            break
                                        }
                                    }
                                }
                                if (cancelled) return@awaitEachGesture
                                if (result != null || tapped) {
                                    if (!tapped) return@awaitEachGesture
                                    val (idx, a) = hit(down.position) ?: return@awaitEachGesture
                                    if (currentSelection.active) currentSelection.toggle(a) else currentOnOpen(idx, a)
                                    return@awaitEachGesture
                                }
                                // Long press.
                                if (!selectable) return@awaitEachGesture
                                val (idx, a) = hit(down.position) ?: return@awaitEachGesture
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                currentSelection.set(a, true)
                                dragBase = currentSelection.items.toMap()
                                dragAnchor = idx
                                dragPos = down.position
                                try {
                                    while (true) {
                                        val ev = awaitPointerEvent(PointerEventPass.Initial)
                                        val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                                        if (!ch.pressed) break
                                        ch.consume()
                                        dragPos = ch.position
                                        applyDrag(ch.position)
                                        val h = size.height
                                        autoScroll = when {
                                            ch.position.y < edgePx -> -((edgePx - ch.position.y) / edgePx * 30f)
                                            ch.position.y > h - edgePx -> ((ch.position.y - (h - edgePx)) / edgePx * 30f)
                                            else -> 0f
                                        }
                                    }
                                } finally {
                                    autoScroll = 0f
                                    dragAnchor = null
                                    dragPos = null
                                }
                            }
                        },
                ) {
                    if (header != null) header()
                    items(gridItems, key = { it.key }, contentType = { it.javaClass }) { item ->
                        when (item) {
                            is MonthHeader -> MonthHeaderRow(item.label)
                            is DayHeader -> DayHeaderRow(item, selection)
                            is AssetRow -> AssetRowView(item, cols, selection, indicator)
                            is PlaceholderRow -> PlaceholderRowView(item.cells, cols)
                        }
                    }
                    if (source is PagedSource && source.loadingMore) {
                        item(key = "more") { Box(Modifier.fillMaxWidth().height(64.dp)) }
                    }
                }
                if (source.state is SourceState.Ready && source.total == 0) {
                    Box(Modifier.fillMaxSize().padding(top = topPadding)) { empty() }
                }
                GridFastScroller(
                    state = state,
                    dateSections = dateSections,
                    rowInfos = rowInfos,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }

    // 只在用户下拉触发的刷新期间显示指示器；后台静默刷新（本地同步等）不占用下拉手势。
    var pulled by remember { mutableStateOf(false) }
    LaunchedEffect(source.refreshing) {
        if (!source.refreshing) pulled = false
    }
    val refreshState = rememberPullToRefreshState()
    val refreshing = pulled && source.refreshing
    Box(
        modifier
            .fillMaxSize()
            .pullToRefresh(
                state = refreshState,
                isRefreshing = refreshing,
                onRefresh = {
                    System.out.println("PTRPULL fired")
                    pulled = true
                    source.pullRefresh()
                },
            ),
    ) {
        content()
        // M3 Expressive 下拉指示器：胶囊形，随下拉进度弹性缩放进入
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .offset(y = topPadding)
                .graphicsLayer {
                    val f = if (refreshing) 1f
                    else LinearOutSlowInEasing.transform(refreshState.distanceFraction).coerceIn(0f, 1f)
                    scaleX = f
                    scaleY = f
                },
        ) {
            PullToRefreshDefaults.LoadingIndicator(
                state = refreshState,
                isRefreshing = refreshing,
            )
        }
    }
}

@Composable
private fun MonthHeaderRow(label: String) {
    Text(
        label,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.fillMaxWidth().padding(start = Gutter, end = Gutter, top = 22.dp, bottom = 4.dp),
    )
}

@Composable
private fun DayHeaderRow(item: DayHeader, selection: Selection) {
    val allSelected = item.assets.all { it.id in selection }
    Row(
        Modifier.fillMaxWidth().padding(start = Gutter, end = 8.dp, top = 8.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            dayLabel(item.date).uppercase(),
            style = CtrlType.Label,
            color = CtrlColors.Muted,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (selection.active) {
            // Select or clear the whole day.
            Box(
                Modifier.size(32.dp).clip(CircleShape).clickable {
                    item.assets.forEach { selection.set(it, !allSelected) }
                },
                contentAlignment = Alignment.Center,
            ) { SelectMark(allSelected) }
        }
    }
}

@Composable
fun SelectMark(selected: Boolean) {
    if (selected) {
        Box(Modifier.size(24.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Check, stringResource(R.string.selected), Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onPrimary)
        }
    } else {
        Box(
            Modifier.size(24.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.25f)).border(2.dp, Color.White, CircleShape),
        )
    }
}


@Composable
private fun AssetRowView(row: AssetRow, cols: Int, selection: Selection, indicator: Boolean) {
    Row(Modifier.fillMaxWidth().padding(start = 2.dp, end = 2.dp, bottom = 2.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        for (i in 0 until cols) {
            val a = row.assets.getOrNull(i)
            Box(Modifier.weight(1f).aspectRatio(1f)) {
                if (a != null) AssetCell(a, a.id in selection, selection.active, cols, indicator)
            }
        }
    }
}

@Composable
private fun PlaceholderRowView(cells: Int, cols: Int) {
    Row(Modifier.fillMaxWidth().padding(start = 2.dp, end = 2.dp, bottom = 2.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        for (i in 0 until cols) {
            Box(
                Modifier.weight(1f).aspectRatio(1f)
                    .then(if (i < cells) Modifier.clip(CtrlShapes.Tile).background(CtrlColors.Surface) else Modifier),
            )
        }
    }
}

private const val SHARED_DISABLED = true  // 共享元素 morph 接管进出动画（对齐 ReFra）

/** 缩略图在窗口中的位置（assetId -> Rect），供打开 viewer 的缩放动画使用。 */
val LocalThumbBounds = compositionLocalOf<MutableMap<String, Rect>?> { null }

/** 当前打开（正飞行）的照片 id：网格里对应缩略图据此隐藏，避免与查看页飞入图重叠。 */
val LocalViewerAssetId = compositionLocalOf<MutableState<String?>> { error("LocalViewerAssetId not provided") }

@Composable
private fun AssetCell(a: Asset, selected: Boolean, selecting: Boolean, cols: Int, indicator: Boolean) {
    val thumbBounds = LocalThumbBounds.current
    val viewerAssetId = LocalViewerAssetId.current
    val scale by animateFloatAsState(if (selected) 0.92f else 1f, label = "sel-scale")
    // 选中时照片变圆形（带过渡动画）
    val corner by animateDpAsState(if (selected) 500.dp else 0.dp, tween(durationMillis = 220), label = "sel-corner")
    // 打开照片的放大动画：网格缩略图与查看器共享边界
    val animatedScope = LocalAnimatedScope.current
    val sharedScope = LocalSharedTransitionScope.current
    val sharedModifier =
        if (animatedScope != null && sharedScope != null && !selecting && !SHARED_DISABLED) {
            with(sharedScope) {
                Modifier.sharedElement(
                    rememberSharedContentState(key = "asset:${a.id}"),
                    animatedVisibilityScope = animatedScope,
                )
            }
        } else Modifier
    // 选中变圆形后，圆与方格之间的相切处用更深一档的动态色填充（不是浅色 Surface）
    val cellBg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.surfaceContainerHighest else MaterialTheme.colorScheme.surfaceContainerLow,
        label = "sel-cell-bg",
    )
    Box(Modifier.fillMaxSize().background(cellBg).onGloballyPositioned { thumbBounds?.set(a.id, it.boundsInWindow()) }) {
        AssetThumb(
            a,
            Modifier
                .fillMaxSize()
                .scale(scale)
                .clip(RoundedCornerShape(corner))
                .then(if (selected) Modifier.background(Color.White.copy(alpha = 0.32f)) else Modifier)
                .then(sharedModifier)
                .graphicsLayer { alpha = if (viewerAssetId.value == a.id) 0f else 1f },
            size = if (cols <= 2) "preview" else "thumbnail",
        )
        if (selecting) {
            Box(Modifier.align(Alignment.TopStart).padding(6.dp)) { SelectMark(selected) }
        }
        if (!selecting && (a.isVideo || a.stackCount > 1 || (a.livePhotoVideoId != null && cols <= 4))) {
            Row(Modifier.align(Alignment.TopEnd).padding(5.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                if (a.isVideo) {
                    Badge(a.durationMs?.let { formatClock(it) } ?: "", icon = Icons.Filled.PlayArrow)
                } else if (a.livePhotoVideoId != null && cols <= 4) {
                    Icon(Icons.Outlined.MotionPhotosOn, stringResource(R.string.live_photo), Modifier.size(16.dp), tint = Color.White)
                }
                if (a.stackCount > 1 && cols <= 5) {
                    Badge(a.stackCount.toString(), icon = Icons.Outlined.Collections)
                }
            }
        }
        if (!selecting && a.isFavorite && cols <= 5) {
            Icon(Icons.Filled.Favorite, stringResource(R.string.favourite), Modifier.align(Alignment.BottomStart).padding(5.dp).size(16.dp), tint = Color.White)
        }
        // 右下角备份状态（照原版 Immich）：已备份且本地有 = 打勾云朵；已备份但本地没有 = 无勾云朵；未备份 = 不显示
        if (!selecting && cols <= 5 && a.isRemote) {
            Icon(
                if (a.onDevice) Icons.Filled.CloudDone else Icons.Outlined.Cloud,
                if (a.onDevice) stringResource(R.string.backed_up_from_this_phone) else stringResource(R.string.backed_up_indicator),
                Modifier.align(Alignment.BottomEnd).padding(5.dp).size(16.dp),
                tint = Color.White,
            )
        }
    }
}




/** 一个月份分组在照片网格中的位置，用于快速滚动定位。 */
private data class DateSection(
    val year: Int,
    val month: Int,
    val itemIndex: Int,
    val label: String,
)

/** 照片网格顶部当前所属的时间分组 + 聚合地点，供顶部时间地点胶囊显示。 */
data class GridSection(
    val year: Int,
    val month: Int,
    /** 日分组时的具体日期；null 表示按月分组。 */
    val date: java.time.LocalDate?,
    /** 该分组内照片的聚合地点（去重，最多 3 个）。 */
    val cities: List<String>,
    /** 该分组所在的 bucket 序号，用于选中整个分组（含未加载照片）。 */
    val bucketIndex: Int,
)

/** 一行（LazyColumn item）在内容里的像素边界，用于把「item 序号」换算成「滚动像素」。 */
private data class GridRowInfo(
    val firstItemIndex: Int,
    val startPx: Float,
    val heightPx: Float,
)

/**
 * Google Photos 风格快速滚动轨道：右侧年份刻度 + 可拖动手柄 + 日期气泡。
 * 叠加在照片网格上方，不占用布局、不拦截网格触摸（仅手柄可拖）。
 */
@Composable
private fun GridFastScroller(
    state: LazyListState,
    dateSections: List<DateSection>,
    rowInfos: List<GridRowInfo>,
    modifier: Modifier = Modifier,
) {
    if (dateSections.size < 2) return
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    var lastHapticSection by remember { mutableStateOf<DateSection?>(null) }

    val isScrolling by state.interactionSource.collectIsDraggedAsState()
    var isDraggingHandle by remember { mutableStateOf(false) }

    var showHandle by remember { mutableStateOf(false) }
    LaunchedEffect(isScrolling, isDraggingHandle) {
        if (isScrolling || isDraggingHandle) showHandle = true
        else {
            delay(1500)
            showHandle = false
        }
    }

    // 固定轨道：独立于顶栏，只用 WindowInsets（状态栏下方 8dp 到底部导航上方 8dp）
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val clearance = LocalBottomClearance.current
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomInset = if (clearance > 0.dp) clearance else navBarBottom

    val thumbSize = 48.dp
    val thumbSizePx = with(density) { thumbSize.toPx() }
    var boxHeightPx by remember { mutableFloatStateOf(0f) }

    val trackTopPx = with(density) { (statusBarTop + 100.dp).toPx() }
    val trackBottomPx = boxHeightPx - with(density) { (bottomInset + 8.dp).toPx() }
    val travelRangePx = (trackBottomPx - trackTopPx - thumbSizePx).coerceAtLeast(1f)

    // 每行像素前缀和：prefix[i] = 前 i 行累计高度，把「item 序号」换算成「滚动像素」。
    val prefixHeights = remember(rowInfos) {
        val arr = FloatArray(rowInfos.size + 1)
        rowInfos.forEachIndexed { i, r -> arr[i + 1] = arr[i] + r.heightPx }
        arr
    }
    val contentHeightPx = prefixHeights.lastOrNull() ?: 0f

    // 最大可滚动像素：内容总高 - 视口高（顶栏 topPadding 不参与，轨道固定在全屏）。
    val maxScrollPx = (contentHeightPx - boxHeightPx).coerceAtLeast(1f)

    // 滚动进度：按像素算（不再按 item 序号均摊，行高不一致时也不漂移）。
    val firstIndex = state.firstVisibleItemIndex
    val firstOffset = state.firstVisibleItemScrollOffset
    val currentPx = if (firstIndex in 0 until prefixHeights.size) prefixHeights[firstIndex] + firstOffset else 0f
    val scrollFraction = (currentPx / maxScrollPx).coerceIn(0f, 1f)

    // 年份刻度：每年第一个分组（位置按实际 item 分布，不平均）
    val yearMarkers = remember(dateSections) { dateSections.distinctBy { it.year } }

    // 当前定位的年月
    val currentSection = dateSections.lastOrNull { it.itemIndex <= firstIndex } ?: dateSections.firstOrNull()

    // 合并滚动请求：CONFLATED channel 只保留最新目标，单一消费者执行 item 序号定位。
    // scrollToItem(idx) 即时吸附，同时取消在途 fling 惯性（不再 scrollBy(1_000_000f)）。
    val scrollRequests = remember { Channel<Int>(Channel.CONFLATED) }
    LaunchedEffect(rowInfos) {
        var lastTarget = -1
        for (target in scrollRequests) {
            if (target != lastTarget) {
                lastTarget = target
                val count = state.layoutInfo.totalItemsCount
                if (count > 0) {
                    state.scrollToItem(target.coerceIn(0, count - 1))
                }
            }
        }
    }

    // 拖动期间手柄由手指直接控制，停止后切回列表实际位置
    var dragging by remember { mutableStateOf(false) }
    var dragPx by remember { mutableFloatStateOf(0f) }
    // 手柄拖动累积位移（照搬 Lavender）：拖动时累加手指增量，不再用绝对位置映射
    var totalDrag by remember { mutableFloatStateOf(0f) }
    val thumbTopPx = if (dragging) dragPx else trackTopPx + scrollFraction * travelRangePx
    // rememberUpdatedState：pointerInput 里读到的是最新值，避免闭包捕获陈旧的手柄位置
    val currentThumbTopPx by rememberUpdatedState(thumbTopPx)

    // 深色胶囊（深浅主题都清晰）
    val capsuleBg = Color(0xCC000000)
    val capsuleFg = Color.White

    AnimatedVisibility(
        visible = showHandle,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier,
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .onGloballyPositioned { boxHeightPx = it.size.height.toFloat() },
        ) {
            // 年份胶囊：屏幕水平居中，覆盖在照片网格上方，对应年份第一张照片的网格行顶部
            if (isDraggingHandle) {
                val capsuleHeightPx = with(density) { 32.dp.toPx() }
                val minGapPx = with(density) { 8.dp.toPx() }
                // 年份胶囊按「该年第一行像素位置 / 最大滚动像素」映射，不再按 item 序号均摊
                val markers = yearMarkers
                    .map { m ->
                        val startPx = if (m.itemIndex in prefixHeights.indices) prefixHeights[m.itemIndex] else contentHeightPx
                        m to trackTopPx + (startPx / maxScrollPx) * travelRangePx
                    }
                    .sortedBy { it.second }
                var lastBottom = Float.NEGATIVE_INFINITY
                markers.forEach { (m, y) ->
                    if (y >= lastBottom + minGapPx) {
                        lastBottom = y + capsuleHeightPx
                        Box(
                            Modifier
                                .align(Alignment.TopCenter)
                                .offset { IntOffset(0, y.roundToInt()) },
                        ) {
                            Box(
                                Modifier
                                    .height(32.dp)
                                    .widthIn(min = 80.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(capsuleBg),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("${m.year}", fontSize = 14.sp, color = capsuleFg, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // 拖动手柄：贴屏幕右侧（0dp），48dp，圆角 24dp，上下箭头 16dp
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset { IntOffset(0, thumbTopPx.roundToInt()) }
                    .size(thumbSize)
                    .shadow(4.dp, RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragStart = { _ ->
                                isDraggingHandle = true
                                dragging = true
                                // 从当前手柄位置开始累加（照搬 Lavender 的 totalDrag 增量机制）
                                totalDrag = currentThumbTopPx - trackTopPx
                                // 停住 fling 惯性：把当前 item 序号交给单一消费者
                                val idx = state.firstVisibleItemIndex
                                if (idx >= 0) {
                                    scrollRequests.trySend(idx)
                                }
                            },
                            onVerticalDrag = { _, dragAmount ->
                                // 增量累加（照搬 Lavender）：totalDrag += dragAmount，不再用绝对位置映射
                                totalDrag = (totalDrag + dragAmount).coerceIn(0f, travelRangePx)
                                dragPx = trackTopPx + totalDrag
                                val progress = totalDrag / travelRangePx
                                val count = state.layoutInfo.totalItemsCount
                                if (count > 0) {
                                    val target = (progress * (count - 1)).roundToInt()
                                    val newSection = dateSections.lastOrNull { it.itemIndex <= target }
                                    if (newSection != null && newSection != lastHapticSection) {
                                        lastHapticSection = newSection
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    // 提交最新目标，CONFLATED 自动丢弃旧请求
                                    scrollRequests.trySend(target)
                                }
                            },
                            onDragEnd = {
                                isDraggingHandle = false
                                dragging = false
                            },
                            onDragCancel = {
                                isDraggingHandle = false
                                dragging = false
                            },
                        )
                    },
            ) {
                Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.KeyboardArrowUp, stringResource(R.string.scrollbar_handle), Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurface)
                    Icon(Icons.Filled.KeyboardArrowDown, stringResource(R.string.scrollbar_handle), Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurface)
                }
            }

            // 日期胶囊：手柄左侧 8dp，36dp 高，18dp 圆角，垂直居中，拖动时显示
            val dateCapsuleHeight = 36.dp
            val dateCapsuleHeightPx = with(density) { dateCapsuleHeight.toPx() }
            val dateCapsuleTopPx = (thumbTopPx + (thumbSizePx - dateCapsuleHeightPx) / 2f)
                .coerceIn(trackTopPx, (trackBottomPx - dateCapsuleHeightPx).coerceAtLeast(trackTopPx))
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .offset {
                        IntOffset(
                            x = (-(thumbSize + 8.dp)).roundToPx(),
                            y = dateCapsuleTopPx.roundToInt(),
                        )
                    },
            ) {
                AnimatedVisibility(
                    visible = isDraggingHandle,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    Box(
                        Modifier
                            .height(dateCapsuleHeight)
                            .wrapContentWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(capsuleBg)
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            currentSection?.let { "${it.year}年${it.month}月" } ?: "",
                            fontSize = 14.sp, color = capsuleFg, maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

