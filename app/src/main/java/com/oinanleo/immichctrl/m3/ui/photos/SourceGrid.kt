package com.oinanleo.immichctrl.m3.ui.photos

import androidx.compose.runtime.CompositionLocalProvider
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.oinanleo.immichctrl.m3.container
import com.oinanleo.immichctrl.m3.data.api.Asset
import com.oinanleo.immichctrl.m3.data.api.TimelineQuery
import com.oinanleo.immichctrl.m3.data.settings.GroupBy
import com.oinanleo.immichctrl.m3.data.timeline.AssetSource
import com.oinanleo.immichctrl.m3.data.timeline.ListSource
import com.oinanleo.immichctrl.m3.data.timeline.PagedSource
import com.oinanleo.immichctrl.m3.data.timeline.Sources
import com.oinanleo.immichctrl.m3.data.timeline.TimelineSource
import com.oinanleo.immichctrl.m3.ui.components.LoaderStore
import com.oinanleo.immichctrl.m3.ui.components.MessageView
import com.oinanleo.immichctrl.m3.ui.nav.LocalHideTabs
import com.oinanleo.immichctrl.m3.ui.nav.LocalNavigator
import com.oinanleo.immichctrl.m3.ui.nav.LocalViewerController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.res.stringResource
import com.oinanleo.immichctrl.m3.R

/** Keeps a source alive for the screen's back stack entry and makes it reachable by key (for the viewer). */
@Composable
fun <S : AssetSource> rememberSource(key: String, create: (CoroutineScope) -> S): S {
    val store: LoaderStore = viewModel()
    @Suppress("UNCHECKED_CAST")
    return remember(key) {
        val s = store.map.getOrPut("S:$key") { create(store.viewModelScope) } as S
        Sources.register(s)
        s
    }
}

@Composable
fun rememberTimeline(key: String, query: TimelineQuery, withLocal: Boolean = false): TimelineSource {
    val c = LocalContext.current.container
    return rememberSource(key) { scope ->
        TimelineSource(key, c.api, query, scope, local = if (withLocal) suspend { c.local.snapshot() } else null, sync = c.sync)
    }
}

@Composable
fun rememberList(key: String, fetch: suspend () -> List<Asset>): ListSource =
    rememberSource(key) { scope -> ListSource(key, scope, fetch) }

@Composable
fun rememberPaged(key: String, fetch: suspend (Int) -> Pair<List<Asset>, Boolean>): PagedSource =
    rememberSource(key) { scope -> PagedSource(key, scope, fetch) }

/**
 * A source's grid with everything around it: selecting (and the bar that comes with it), the back
 * button clearing a selection, pinch-to-zoom remembered in settings, and opening the viewer.
 */
@Composable
fun SourceGrid(
    source: AssetSource,
    context: SelectionContext,
    modifier: Modifier = Modifier,
    topBar: (@Composable () -> Unit)? = null,
    topPadding: Dp = 0.dp,
    scrollerTopInset: Dp = 0.dp,
    albumId: String? = null,
    canEditAlbum: Boolean = false,
    selectable: Boolean = true,
    groupBy: GroupBy? = null,
    state: LazyListState = rememberLazyListState(),
    empty: @Composable () -> Unit = { MessageView(Icons.Outlined.PhotoLibrary, stringResource(R.string.nothing_here_yet)) },
    header: (LazyListScope.() -> Unit)? = null,
    onSectionChange: ((GridSection?) -> Unit)? = null,
    /** 外部传入的选择集，用于时间胶囊批量选中；null 时内部自建。 */
    selection: Selection? = null,
    /** 覆盖默认的打开 viewer 行为（网格页面内覆盖层）；null 时走 nav.viewer。 */
    openViewer: ((String, Int, String) -> Unit)? = null,
) {
    val c = LocalContext.current.container
    val viewerController = LocalViewerController.current
    val hideTabs = LocalHideTabs.current
    val settings by c.settings.settings.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val sel = selection ?: remember { Selection() }

    BackHandler(enabled = sel.active) { sel.clear() }
    DisposableEffect(sel.active) {
        hideTabs.value = sel.active
        onDispose { hideTabs.value = false }
    }

    Box(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            if (sel.active) {
                // 多选时顶部换成 Google Photos 式胶囊（× + 数量），隐藏原顶栏
                Box(
                    Modifier.fillMaxWidth().statusBarsPadding().padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    SelectionTopBar(sel)
                }
            } else {
                topBar?.invoke()
            }
            AssetGrid(
                source = source,
                selection = sel,
                columns = settings.columns,
                onColumnsChange = { n -> scope.launch { c.settings.update { it.copy(columns = n) } } },
                onOpen = if (openViewer != null) { i, a ->
                        openViewer.invoke(source.key, i, a.id)
                    }
                    else { i, a ->
                        android.util.Log.w("ViewerOpen", "path=openViewer src=${source.key} id=${a.id}")
                        viewerController.open(source.key, i, a.id)
                    },
                groupBy = groupBy ?: settings.groupBy,
                state = state,
                topPadding = topPadding,
                scrollerTopInset = scrollerTopInset,
                // Read-only mode: look, don't touch.
                selectable = selectable && !settings.readOnly,
                indicator = settings.storageIndicator,
                empty = empty,
                header = header,
                onSectionChange = onSectionChange,
            )
        }
        if (sel.active) {
            SelectionBar(
                sel,
                context,
                Modifier.align(Alignment.BottomCenter),
                albumId = albumId,
                canEditAlbum = canEditAlbum,
            )
        }
    }
}
