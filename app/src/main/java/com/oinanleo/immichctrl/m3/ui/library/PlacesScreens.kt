package com.oinanleo.immichctrl.m3.ui.library

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import kotlinx.coroutines.launch
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.oinanleo.immichctrl.m3.container
import com.oinanleo.immichctrl.m3.data.api.MapMarkerDto
import com.oinanleo.immichctrl.m3.data.api.asset
import com.oinanleo.immichctrl.m3.data.api.explore
import com.oinanleo.immichctrl.m3.data.api.mapMarkersBetween
import com.oinanleo.immichctrl.m3.data.api.metadataSearch
import com.oinanleo.immichctrl.m3.data.timeline.ListSource
import com.oinanleo.immichctrl.m3.data.timeline.Sources
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.IntOffset
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.PlayArrow
import com.oinanleo.immichctrl.m3.data.api.Asset
import com.oinanleo.immichctrl.m3.data.api.batchAssets
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt
import com.oinanleo.immichctrl.m3.ui.components.ConnectedButtonGroup
import com.oinanleo.immichctrl.m3.ui.components.AssetThumb
import com.oinanleo.immichctrl.m3.ui.components.ErrorView
import com.oinanleo.immichctrl.m3.ui.components.Load
import com.oinanleo.immichctrl.m3.ui.components.LoadingView
import com.oinanleo.immichctrl.m3.ui.components.MessageView
import com.oinanleo.immichctrl.m3.ui.components.ScreenTopBar
import com.oinanleo.immichctrl.m3.ui.components.countLabel
import com.oinanleo.immichctrl.m3.ui.components.rememberLoader
import com.oinanleo.immichctrl.m3.ui.components.runTask
import com.oinanleo.immichctrl.m3.ui.nav.LocalNavigator
import com.oinanleo.immichctrl.m3.ui.nav.LocalCellBounds
import com.oinanleo.immichctrl.m3.ui.nav.LocalViewerController
import com.oinanleo.immichctrl.m3.ui.nav.MapRoute
import com.oinanleo.immichctrl.m3.ui.viewer.rememberMapStyleUrl
import com.oinanleo.immichctrl.m3.ui.nav.PlaceRoute
import com.oinanleo.immichctrl.m3.ui.photos.Selection
import com.oinanleo.immichctrl.m3.ui.photos.SelectionBar
import com.oinanleo.immichctrl.m3.ui.photos.SelectionContext
import com.oinanleo.immichctrl.m3.ui.photos.SelectMark
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import com.oinanleo.immichctrl.m3.ui.photos.SourceGrid
import com.oinanleo.immichctrl.m3.ui.photos.rememberPaged
import com.oinanleo.immichctrl.m3.ui.theme.Gutter
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.HeatmapLayer
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point
import androidx.compose.ui.res.stringResource
import com.oinanleo.immichctrl.m3.Strings
import com.oinanleo.immichctrl.m3.R

/** Cities your photos were taken in, from Immich's explore data. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PlacesScreen() {
    val c = LocalContext.current.container
    val nav = LocalNavigator.current
    val places = rememberLoader("places") {
        c.api.explore().firstOrNull { it.fieldName.contains("city") }?.items.orEmpty().sortedBy { it.value.lowercase() }
    }
    Column(Modifier.fillMaxSize()) {
        ScreenTopBar(stringResource(R.string.places)) {
            IconButton(onClick = { nav.navigate(MapRoute) }) { Icon(Icons.Outlined.Map, stringResource(R.string.map)) }
        }
        val refreshState = rememberPullToRefreshState()
        PullToRefreshBox(
            isRefreshing = places.refreshing,
            onRefresh = { places.reload(silent = true) },
            state = refreshState,
            indicator = {
                PullToRefreshDefaults.LoadingIndicator(
                    state = refreshState,
                    isRefreshing = places.refreshing,
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            },
            threshold = 32.dp,
            modifier = Modifier.fillMaxSize(),
        ) {
        when (val s = places.state) {
            is Load.Loading -> LoadingView()
            is Load.Err -> ErrorView(s.message) { places.reload() }
            is Load.Ok -> if (s.value.isEmpty()) {
                MessageView(Icons.Outlined.Place, stringResource(R.string.no_places_yet), stringResource(R.string.places_appear_once_immich_has_read))
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(120.dp),
                    contentPadding = PaddingValues(start = Gutter, end = Gutter, bottom = 32.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.navigationBarsPadding(),
                ) {
                    items(s.value, key = { it.value }) { item ->
                        // 按住变圆形、松开恢复（与相册卡片同款手感）
                        val interaction = remember { MutableInteractionSource() }
                        val pressed by interaction.collectIsPressedAsState()
                        val corner by animateDpAsState(
                            targetValue = if (pressed) 500.dp else 12.dp,
                            animationSpec = tween(durationMillis = if (pressed) 220 else 320, easing = FastOutSlowInEasing),
                            label = "place card corner",
                        )
                        Box(
                            Modifier.fillMaxWidth().aspectRatio(1f)
                                .clip(RoundedCornerShape(corner))
                                .clickable(interactionSource = interaction, indication = null) { nav.navigate(PlaceRoute(item.value)) },
                        ) {
                            AssetThumb(item.data.id, item.data.thumbhash, Modifier.fillMaxSize())
                            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)))))
                            Text(
                                item.value,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
                            )
                        }
                    }
                }
            }
        }
        }    }
}

/** Photos taken in one city. */
@Composable
fun PlaceScreen(city: String) {
    val c = LocalContext.current.container
    val source = rememberPaged("place:$city") { page ->
        val res = c.api.metadataSearch(page, 200, mapOf("city" to city, "order" to "desc"))
        res.assets.items.map { it.toAsset() } to (res.assets.nextPage != null)
    }
    SourceGrid(source, SelectionContext.TIMELINE, topBar = { ScreenTopBar(city) })
}

/** 照片地图：全屏热力图 + 底部可拖拽面板（收起/半屏/全屏）+ 可视范围照片网格。 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MapScreen() {
    val context = LocalContext.current
    val c = context.container
    val nav = LocalNavigator.current
    val viewerController = LocalViewerController.current
    val settings by c.settings.settings.collectAsStateWithLifecycle()
    val styleUrl = rememberMapStyleUrl()
    val markers = rememberLoader("map") {
        c.api.mapMarkersBetween(settings.withPartners, null, null, null, false)
    }

    // 可视范围的照片（地图移动/缩放后实时更新，防抖在 MapLibreView 的 onCameraIdle 天然带一点节流）
    var visibleIds by remember { mutableStateOf<List<String>>(emptyList()) }
    var visibleAssets by remember { mutableStateOf<List<Asset>>(emptyList()) }
    var loadingVisible by remember { mutableStateOf(false) }
    var loadingMore by remember { mutableStateOf(false) }
    var loadedCount by remember { mutableIntStateOf(0) }
    var mapRef by remember { mutableStateOf<MapLibreMap?>(null) }
    var panel by remember { mutableStateOf(MapPanel.Collapsed) }
    val sel = remember { Selection() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(visibleIds) {
        if (visibleIds.isEmpty()) { visibleAssets = emptyList(); loadedCount = 0; return@LaunchedEffect }
        loadingVisible = true
        // 分页：先加载前 200 条，滚到底部时 loadMore 再加载下一批。
        val page = visibleIds.take(200)
        loadedCount = page.size
        try {
            visibleAssets = c.api.batchAssets(page).sortedByDescending { it.takenAtMs }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.w("PhotoMap", "[BATCH] 请求失败: " + e.message)
        } finally {
            loadingVisible = false
        }
    }

    fun loadMore() {
        if (loadingMore || loadingVisible || loadedCount >= visibleIds.size) return
        scope.launch {
            loadingMore = true
            val page = visibleIds.drop(loadedCount).take(200)
            loadedCount += page.size
            try {
                val more = c.api.batchAssets(page)
                visibleAssets = (visibleAssets + more).distinctBy { it.id }.sortedByDescending { it.takenAtMs }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.w("PhotoMap", "[BATCH] 加载更多失败: " + e.message)
            } finally {
                loadingMore = false
            }
        }
    }

    fun openAsset(asset: Asset) {
        val key = "map:${asset.id}"
        Sources.register(ListSource(key, c.appScope) { listOf(asset) })
        viewerController.open(key, 0, asset.id)
    }

    Box(Modifier.fillMaxSize()) {
        // 地图
        when {
            styleUrl == null -> MessageView(
                Icons.Outlined.Map,
                stringResource(R.string.maps_are_off),
                stringResource(R.string.turn_on_show_maps_in_settings_or_ask),
            )
            else -> when (val s = markers.state) {
                is Load.Loading -> LoadingView()
                is Load.Err -> ErrorView(s.message) { markers.reload() }
                is Load.Ok -> if (s.value.isEmpty()) {
                    MessageView(Icons.Outlined.Map, stringResource(R.string.nothing_on_the_map), stringResource(R.string.photos_show_up_here_once_they_have_a))
                } else {
                    MapLibreView(
                        s.value, styleUrl,
                        onVisible = { visibleIds = it },
                        onMapReady = { mapRef = it },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
        // 面板半屏/全屏时，露出的地图部分变暗
        if (panel != MapPanel.Collapsed) {
            Box(
                Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.3f))
            )
        }
        // 返回按钮（左上角）
        Box(Modifier.align(Alignment.TopStart).statusBarsPadding().padding(12.dp)) {
            FilledTonalIconButton(onClick = { nav.back() }, shape = CircleShape) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.back))
            }
        }
        // 定位按钮（右下角，浮在底部面板上方）
        Box(
            Modifier.align(Alignment.BottomEnd)
                .padding(end = 16.dp)
                .padding(bottom = 96.dp),
        ) {
            FilledTonalIconButton(onClick = { mapRef?.let { m -> locate(m, context) } }, shape = CircleShape) {
                Icon(Icons.Outlined.MyLocation, stringResource(R.string.my_location))
            }
        }
        // 底部面板
        MapBottomPanel(
            assets = visibleAssets,
            total = visibleIds.size,
            loading = loadingVisible,
            loadingMore = loadingMore,
            selection = sel,
            onLoadMore = ::loadMore,
            onOpen = ::openAsset,
            onPanelChange = { panel = it },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
        if (sel.active) {
            SelectionBar(sel, SelectionContext.TIMELINE, Modifier.align(Alignment.BottomCenter))
        }
    }
}

/** 用系统最后已知位置居中地图（无新权限，拿不到就忽略）。 */
private fun locate(map: MapLibreMap, context: android.content.Context) {
    runCatching {
        val lm = context.getSystemService(android.content.Context.LOCATION_SERVICE) as android.location.LocationManager
        val loc = lm.getLastKnownLocation(android.location.LocationManager.GPS_PROVIDER)
            ?: lm.getLastKnownLocation(android.location.LocationManager.NETWORK_PROVIDER) ?: return
        map.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(loc.latitude, loc.longitude), 14.0))
    }
}

@Composable
private fun MapLibreView(
    markers: List<MapMarkerDto>,
    styleUrl: String,
    onVisible: (List<String>) -> Unit = {},
    onMapReady: (MapLibreMap) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val visible by androidx.compose.runtime.rememberUpdatedState(onVisible)
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val mapView = remember {
        android.util.Log.d("PhotoMap", "[T] MapView create start thread=" + Thread.currentThread().name)
        com.oinanleo.immichctrl.m3.data.net.MapNet.init(context)
        val mv = MapView(context).apply { onCreate(null) }
        android.util.Log.d("PhotoMap", "[T] MapView create done")
        mv
    }
    var map by remember { mutableStateOf<MapLibreMap?>(null) }
    val disposed = remember { java.util.concurrent.atomic.AtomicBoolean(false) }

    DisposableEffect(lifecycle, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            disposed.set(true)
            lifecycle.removeObserver(observer)
            // 正常销毁走 observer 的 ON_DESTROY；只有 lifecycle 还没到 DESTROYED 就 onDispose 时，才手动清理一次。
            if (lifecycle.currentState != Lifecycle.State.DESTROYED) {
                android.util.Log.d("PhotoMap", "[T] MapView manual onPause/onStop/onDestroy")
                mapView.onPause()
                mapView.onStop()
                mapView.onDestroy()
            }
        }
    }

    LaunchedEffect(mapView, styleUrl, markers) {
        mapView.getMapAsync { m ->
            if (disposed.get()) return@getMapAsync
            android.util.Log.d("PhotoMap", "[T] getMapAsync callback")
            map = m
            onMapReady(m)
            m.uiSettings.isRotateGesturesEnabled = false
            m.setStyle(Style.Builder().fromUri(styleUrl)) { style ->
                if (disposed.get()) return@setStyle
                android.util.Log.d("PhotoMap", "[T] setStyle callback")
                style.removeLayer("heat")
                style.removeSource("photos")
                val source = GeoJsonSource("photos", FeatureCollection.fromFeatures(emptyList()))
                android.util.Log.d("PhotoMap", "[T] addSource")
                style.addSource(source)
                // 热力图：紫 → 蓝 → 绿 → 黄 → 红粉，密度越高越靠红。半径随缩放变化：
                // 缩小时半径大 → 合并成大块；放大时半径小 → 散开成小点。
                android.util.Log.d("PhotoMap", "[T] addLayer(heat)")
                style.addLayer(
                    HeatmapLayer("heat", "photos")
                        .withProperties(
                            PropertyFactory.heatmapColor(
                                Expression.interpolate(
                                    Expression.linear(),
                                    Expression.heatmapDensity(),
                                    Expression.stop(0f, "#00000000"),
                                    Expression.stop(0.25f, "#9C27B0"),
                                    Expression.stop(0.5f, "#2196F3"),
                                    Expression.stop(0.7f, "#4CAF50"),
                                    Expression.stop(0.88f, "#FFC107"),
                                    Expression.stop(1f, "#FF4081"),
                                ),
                            ),
                            PropertyFactory.heatmapRadius(
                                Expression.interpolate(
                                    Expression.exponential(1f),
                                    Expression.zoom(),
                                    Expression.stop(0f, 10f),
                                    Expression.stop(6f, 8f),
                                    Expression.stop(12f, 5f),
                                    Expression.stop(18f, 3f),
                                ),
                            ),
                            PropertyFactory.heatmapWeight(0.15f),
                            PropertyFactory.heatmapIntensity(
                                Expression.interpolate(
                                    Expression.exponential(1f),
                                    Expression.zoom(),
                                    Expression.stop(5f, 0.1f),
                                    Expression.stop(10f, 0.3f),
                                    Expression.stop(15f, 0.8f),
                                ),
                            ),
                            PropertyFactory.heatmapOpacity(0.9f),
                        ),
                )
                // 只渲染可视范围内的点，点太多时均匀抽稀，避免上万点热力图卡顿。
                android.util.Log.d("PhotoMap", "markers total=" + markers.size)
                fun updateVisible() {
                    if (disposed.get()) return
                    val bounds = m.projection.visibleRegion.latLngBounds
                    android.util.Log.d("PhotoMap", "[BOUNDS] SW=" + bounds.latitudeSouth + "," + bounds.longitudeWest + " NE=" + bounds.latitudeNorth + "," + bounds.longitudeEast)
                    val allVisible = markers.filter { bounds.contains(LatLng(it.lat, it.lon)) }
                    android.util.Log.d("PhotoMap", "[FILTER] filtered=" + allVisible.size)
                    // 热力图绘制用抽稀（点太多会卡）；但数量/网格必须用全部过滤点位，不能抽稀。
                    var sampled = allVisible
                    if (sampled.size > 1000) {
                        val step = sampled.size / 1000
                        sampled = sampled.filterIndexed { i, _ -> i % step == 0 }
                    }
                    android.util.Log.d("PhotoMap", "after sample(仅绘制)=" + sampled.size)
                    android.util.Log.d("PhotoMap", "[T] setGeoJson")
                    source.setGeoJson(
                        FeatureCollection.fromFeatures(
                            sampled.map { mk -> Feature.fromGeometry(Point.fromLngLat(mk.lon, mk.lat)) },
                        ),
                    )
                    visible(allVisible.map { it.id })
                    android.util.Log.d("PhotoMap", "onVisible ids=" + allVisible.size)
                }
                m.addOnCameraIdleListener { updateVisible() }
                android.util.Log.d("PhotoMap", "[T] moveCamera start")
                runCatching {
                    if (markers.size == 1) {
                        m.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(markers[0].lat, markers[0].lon), 12.0))
                    } else {
                        val bounds = LatLngBounds.Builder().apply { markers.forEach { include(LatLng(it.lat, it.lon)) } }.build()
                        m.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, 80))
                    }
                }
                updateVisible()
            }
        }
    }

    AndroidView(factory = { mapView }, modifier = modifier)
}


/** 底部面板三档：收起 / 半屏 / 全屏。 */
private enum class MapPanel { Collapsed, Half, Full }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MapBottomPanel(
    assets: List<Asset>,
    total: Int,
    loading: Boolean,
    loadingMore: Boolean,
    selection: Selection,
    onLoadMore: () -> Unit,
    onOpen: (Asset) -> Unit,
    onPanelChange: (MapPanel) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val config = LocalConfiguration.current
    val screenH = config.screenHeightDp.dp
    val screenHpx = with(density) { screenH.toPx() }
    val collapsedHpx = with(density) { 104.dp.toPx() }
    val fullOffset = screenHpx * 0.08f
    val halfOffset = screenHpx * 0.5f
    val collapsedOffset = screenHpx - collapsedHpx

    val state = remember { AnchoredDraggableState(MapPanel.Collapsed) }
    LaunchedEffect(fullOffset, halfOffset, collapsedOffset) {
        state.updateAnchors(
            DraggableAnchors {
                MapPanel.Full at fullOffset
                MapPanel.Half at halfOffset
                MapPanel.Collapsed at collapsedOffset
            },
        )
    }
    LaunchedEffect(state.currentValue) { onPanelChange(state.currentValue) }

    Column(
        modifier
            .fillMaxWidth()
            .height(screenH)
            .offset {
                val o = state.offset
                IntOffset(0, (if (o.isNaN()) collapsedOffset else o).roundToInt())
            }
            .anchoredDraggable(state, Orientation.Vertical)
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .navigationBarsPadding(),
    ) {
        // 拖动条
        Box(Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier.width(40.dp).height(4.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outlineVariant),
            )
        }
        // 头部：X 张照片 + 日期范围
        val count = total
        val range = if (assets.isNotEmpty()) {
            val oldest = assets.last().localDateTime.toLocalDate()
            val newest = assets.first().localDateTime.toLocalDate()
            if (oldest == newest) oldest.format(DateTimeFormatter.ofPattern("yyyy年M月"))
            else "${oldest.format(DateTimeFormatter.ofPattern("yyyy年M月"))} - ${newest.format(DateTimeFormatter.ofPattern("yyyy年M月"))}"
        } else ""
        Column(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
            Text(countLabel(count, R.plurals.count_photos), style = MaterialTheme.typography.titleLarge)
            if (range.isNotEmpty()) {
                Text(range, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        // 网格
        when {
            loading && assets.isEmpty() -> MapGridPlaceholder()
            assets.isEmpty() -> Column(
                Modifier.fillMaxSize().padding(top = 80.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(countLabel(0, R.plurals.count_photos), style = MaterialTheme.typography.titleLarge)
                Text(stringResource(R.string.photos_show_up_here_once_they_have_a), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
            }
            else -> MapPhotoGrid(assets, selection, loadingMore, onLoadMore, onOpen)
        }
    }
}

@Composable
private fun MapGridPlaceholder() {
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 8.dp, end = 8.dp, bottom = 32.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        items(24) {
            Box(
                Modifier.aspectRatio(1f).clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MapPhotoGrid(
    assets: List<Asset>,
    selection: Selection,
    loadingMore: Boolean,
    onLoadMore: () -> Unit,
    onOpen: (Asset) -> Unit,
) {
    val todayLabel = stringResource(R.string.today)
    val yesterdayLabel = stringResource(R.string.yesterday)
    val today = LocalDate.now()
    val cellBounds = LocalCellBounds.current
    val viewerController = LocalViewerController.current
    val gridState = rememberLazyGridState()
    val currentOnLoadMore by rememberUpdatedState(onLoadMore)
    val shouldLoadMore by remember {
        derivedStateOf {
            val info = gridState.layoutInfo
            val last = info.visibleItemsInfo.lastOrNull()
            last != null && info.totalItemsCount > 0 && last.index >= info.totalItemsCount - 4
        }
    }
    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) currentOnLoadMore()
    }
    val groups = remember(assets, todayLabel, yesterdayLabel) {
        assets.groupBy { a ->
            val d = a.localDateTime.toLocalDate()
            when (d) {
                today -> todayLabel
                today.minusDays(1) -> yesterdayLabel
                else -> d.format(DateTimeFormatter.ofPattern("yyyy年M月d日"))
            }
        }
    }
    Box(Modifier.fillMaxSize()) {
        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(4),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 8.dp, end = 8.dp, bottom = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
        groups.forEach { (label, list) ->
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    label,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                )
            }
            items(list, key = { it.id }) { a ->
                val selected = a.id in selection
                DisposableEffect(a.id) { onDispose { cellBounds.unregister(a.id) } }
                Box(
                    Modifier.aspectRatio(1f)
                        .clip(RoundedCornerShape(4.dp))
                        .onGloballyPositioned { cellBounds.register(a.id, it, "thumb-${a.id}") }
                        .combinedClickable(
                            onClick = { if (selection.active) selection.toggle(a) else onOpen(a) },
                            onLongClick = { selection.set(a, true) },
                        ),
                ) {
                    AssetThumb(
                        a,
                        Modifier.fillMaxSize()
                            .graphicsLayer { alpha = if (viewerController.current?.assetId == a.id) 0f else 1f },
                    )
                    if (a.isVideo) {
                        Icon(
                            Icons.Outlined.PlayArrow, null,
                            tint = androidx.compose.ui.graphics.Color.White,
                            modifier = Modifier.align(Alignment.Center).size(28.dp),
                        )
                        Text(
                            formatMapDuration(a.durationMs),
                            color = androidx.compose.ui.graphics.Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp)
                                .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.55f), CircleShape)
                                .padding(horizontal = 5.dp, vertical = 1.dp),
                        )
                    }
                    if (selection.active) {
                        Box(Modifier.align(Alignment.TopStart).padding(6.dp)) { SelectMark(selected) }
                    }
                }
            }
        }
            if (loadingMore) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Box(Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                        androidx.compose.material3.CircularProgressIndicator(Modifier.size(20.dp))
                    }
                }
            }
        }
        MapGridScroller(gridState, Modifier.align(Alignment.CenterEnd))
    }
}

@Composable
private fun MapGridScroller(state: LazyGridState, modifier: Modifier = Modifier) {
    val info = state.layoutInfo
    val total = info.totalItemsCount
    if (total <= 1) return
    val first = info.visibleItemsInfo.firstOrNull()?.index ?: 0
    val scope = rememberCoroutineScope()
    var trackH by remember { mutableIntStateOf(0) }
    Box(
        modifier
            .fillMaxHeight()
            .width(20.dp)
            .onSizeChanged { trackH = it.height }
            .pointerInput(total, trackH) {
                detectVerticalDragGestures { change, _ ->
                    change.consume()
                    if (trackH <= 0) return@detectVerticalDragGestures
                    val p = (change.position.y / trackH).coerceIn(0f, 1f)
                    val target = (p * total).toInt().coerceIn(0, total - 1)
                    scope.launch { state.scrollToItem(target) }
                }
            },
        contentAlignment = Alignment.CenterEnd,
    ) {
        Box(Modifier.width(3.dp).fillMaxHeight().clip(CircleShape).background(MaterialTheme.colorScheme.outlineVariant))
        val thumbH = 40.dp
        val density = LocalDensity.current
        val maxOff = (trackH - with(density) { thumbH.toPx() }).coerceAtLeast(0f)
        val progress = first.toFloat() / total
        Box(
            Modifier
                .width(10.dp)
                .height(thumbH)
                .offset(y = with(density) { (maxOff * progress).toDp() })
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
        )
    }
}

private fun formatMapDuration(ms: Long?): String {
    if (ms == null) return ""
    val s = ms / 1000
    return "%d:%02d".format(s / 60, s % 60)
}
