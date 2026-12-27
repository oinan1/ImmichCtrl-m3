package com.oinanleo.immichctrl.m3.ui.nav
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.only
import com.oinanleo.immichctrl.m3.ui.components.glass

import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.PhotoAlbum
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.ModalWideNavigationRail
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.material3.WideNavigationRailState
import androidx.compose.material3.WideNavigationRailValue
import androidx.compose.material3.rememberWideNavigationRailState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.automirrored.outlined.MenuOpen
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.coroutines.flow.first
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.oinanleo.immichctrl.m3.container
import com.oinanleo.immichctrl.m3.ui.auth.SignInScreen
import com.oinanleo.immichctrl.m3.ui.backup.BackupScreen
import com.oinanleo.immichctrl.m3.ui.components.LoadingView
import com.oinanleo.immichctrl.m3.ui.components.LocalBottomClearance
import com.oinanleo.immichctrl.m3.ui.components.LocalOpenRail
import com.oinanleo.immichctrl.m3.ui.components.LocalWideRail
import com.oinanleo.immichctrl.m3.ui.components.LocalIsTopLevel
import com.oinanleo.immichctrl.m3.ui.components.CtrlSquareButton
import com.oinanleo.immichctrl.m3.ui.library.AlbumScreen
import com.oinanleo.immichctrl.m3.ui.library.AlbumsScreen
import com.oinanleo.immichctrl.m3.ui.library.CollectionScreen
import com.oinanleo.immichctrl.m3.ui.library.FoldersScreen
import com.oinanleo.immichctrl.m3.ui.library.LibraryScreen
import com.oinanleo.immichctrl.m3.ui.library.LockedScreen
import com.oinanleo.immichctrl.m3.ui.library.MapScreen
import com.oinanleo.immichctrl.m3.ui.library.PartnerScreen
import com.oinanleo.immichctrl.m3.ui.library.PartnersScreen
import com.oinanleo.immichctrl.m3.ui.library.PeopleScreen
import com.oinanleo.immichctrl.m3.ui.library.PersonScreen
import com.oinanleo.immichctrl.m3.ui.library.PickAssetsScreen
import com.oinanleo.immichctrl.m3.ui.library.PlaceScreen
import com.oinanleo.immichctrl.m3.ui.library.PlacesScreen
import com.oinanleo.immichctrl.m3.ui.library.SharedLinksScreen
import com.oinanleo.immichctrl.m3.ui.library.TagScreen
import com.oinanleo.immichctrl.m3.ui.library.TagsScreen
import com.oinanleo.immichctrl.m3.ui.photos.PhotosScreen
import com.oinanleo.immichctrl.m3.ui.library.DuplicatesScreen
import com.oinanleo.immichctrl.m3.ui.library.OfflineAlbumScreen
import com.oinanleo.immichctrl.m3.ui.local.FreeUpSpaceScreen
import com.oinanleo.immichctrl.m3.ui.local.LocalAlbumScreen
import com.oinanleo.immichctrl.m3.ui.local.LocalAlbumsScreen
import com.oinanleo.immichctrl.m3.ui.settings.NetworkingScreen
import com.oinanleo.immichctrl.m3.ui.viewer.EditorScreen
import com.oinanleo.immichctrl.m3.ui.viewer.ExternalViewScreen
import com.oinanleo.immichctrl.m3.ui.viewer.MemoryScreen
import com.oinanleo.immichctrl.m3.ui.viewer.SlideshowScreen
import com.oinanleo.immichctrl.m3.ui.components.findActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import com.oinanleo.immichctrl.m3.ui.components.PillButton
import com.oinanleo.immichctrl.m3.ui.search.SearchScreen
import com.oinanleo.immichctrl.m3.ui.settings.AccountsScreen
import com.oinanleo.immichctrl.m3.ui.settings.AdminScreen
import com.oinanleo.immichctrl.m3.ui.settings.SettingsScreen
import com.oinanleo.immichctrl.m3.ui.settings.YouScreen
import com.oinanleo.immichctrl.m3.ui.viewer.ViewerScreen
import com.oinanleo.immichctrl.m3.ui.viewer.ViewerOverlay
import com.oinanleo.immichctrl.m3.ui.viewer.LocalViewerOverlay
import com.oinanleo.immichctrl.m3.ui.viewer.rememberViewerOverlayState
import com.oinanleo.immichctrl.m3.ui.photos.LocalThumbBounds
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.geometry.Rect
import androidx.activity.compose.BackHandler
import androidx.compose.ui.res.stringResource
import com.oinanleo.immichctrl.m3.Strings
import androidx.work.WorkInfo
import com.oinanleo.immichctrl.m3.R

@Composable
fun AppRoot() {
    val c = LocalContext.current.container
    val ready by c.sessions.ready.collectAsStateWithLifecycle()
    val active by c.sessions.active.collectAsStateWithLifecycle()
    // Keeps each account's screens (back stack, scroll positions) while the app is locked.
    val screens = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
    Surface(Modifier.fillMaxSize(), color = androidx.compose.material3.MaterialTheme.colorScheme.background, contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground) {
        val settings by c.settings.settings.collectAsStateWithLifecycle()
        val locked by c.appLock.locked.collectAsStateWithLifecycle()
        val lockOn = settings.appLock || c.vault.enabled
        // Updated from the old app lock (the phone's screen lock): no PIN chosen yet.
        val legacy = settings.appLock && !c.vault.enabled
        val showLock = ready && lockOn && locked
        val request = c.appLock.request
        when {
            !ready -> LoadingView()
            // The lock comes before everything else: with the login sealed there may be no session yet.
            showLock -> Unit
            legacy -> Unit
            active == null && settings.phoneOnly -> PhoneScaffold()
            active == null -> SignInScreen(onDone = {}, onCancel = null)
            // While locked the app's screens aren't composed at all, not just covered: dialogs, menus and
            // sheets are windows of their own that would stay above (and usable over) the lock screen, and
            // covered screens would keep playing video and stay readable by accessibility services.
            // Their state is saved and comes back on unlock.
            else -> key(active!!.account.key) {
                screens.SaveableStateProvider(active!!.account.key) { MainScaffold() }
            }
        }
        when {
            showLock && legacy -> com.oinanleo.immichctrl.m3.ui.lock.LegacyLockScreen()
            showLock -> com.oinanleo.immichctrl.m3.ui.lock.PinLockScreen()
            ready && legacy -> com.oinanleo.immichctrl.m3.ui.lock.MandatoryPinScreen()
            ready && request != null -> com.oinanleo.immichctrl.m3.ui.lock.PinRequestScreen(request)
        }

        // Photos another app shared to ImmichCtrl are only uploaded once the user says so.
        val pending by c.pendingUploads.collectAsStateWithLifecycle()
        val context = LocalContext.current
        val uploads = pending
        if (ready && !showLock && !legacy && !uploads.isNullOrEmpty()) {
            val acc = active?.account
            if (acc == null) {
                LaunchedEffect(uploads) {
                    c.pendingUploads.value = null
                    android.widget.Toast.makeText(context, Strings.str(R.string.sign_in_to_an_immich_server_first), android.widget.Toast.LENGTH_LONG).show()
                }
            } else {
                com.oinanleo.immichctrl.m3.ui.components.ConfirmDialog(
                    stringResource(R.string.upload_to_immich),
                    stringResource(R.string.shared_from_another_app_will_be, com.oinanleo.immichctrl.m3.ui.components.countLabel(uploads.size, R.plurals.count_items), acc.name.ifBlank { acc.email }, acc.serverName),
                    stringResource(R.string.upload),
                    destructive = false,
                    // Another app asked for this upload: nothing may be drawn over the dialog to trick the tap.
                    guarded = true,
                    onDismiss = { c.pendingUploads.value = null },
                ) {
                    c.pendingUploads.value = null
                    (context.findActivity() as? com.oinanleo.immichctrl.m3.MainActivity)?.uploadShared(uploads)
                }
            }
        }
    }
}

/** Screens read-only mode never shows: they change the account, its settings or what's on the server. */
private fun androidx.navigation.NavDestination.blockedInReadOnly(): Boolean =
    hasRoute(YouRoute::class) || hasRoute(SettingsRoute::class) || hasRoute(AccountsRoute::class) ||
        hasRoute(AddAccountRoute::class) || hasRoute(AdminRoute::class) || hasRoute(BackupRoute::class) ||
        hasRoute(NetworkingRoute::class) || hasRoute(LockedRoute::class) ||
        hasRoute(SharedLinksRoute::class) || hasRoute(FreeUpSpaceRoute::class) || hasRoute(PickAssetsRoute::class) ||
        hasRoute(EditorRoute::class) || hasRoute(DuplicatesRoute::class) || hasRoute(TrimRoute::class) ||
        hasRoute(SessionsRoute::class) || hasRoute(ApiKeysRoute::class) || hasRoute(NotificationsRoute::class)

/** 页面进入动画的作用域：给照片网格/查看器做共享元素（打开照片放大动画）。 */
val LocalAnimatedScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

/** SharedTransitionLayout 的共享作用域：sharedElement / rememberSharedContentState 是它的成员，必须在这个接收者里调用。 */
val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }

/** 侧边栏抽屉的「资料库」入口（图标 + 路由）。 */
private data class LibraryDest(val route: Any, val label: String, val icon: ImageVector, val conditional: Boolean = false)

private fun libraryDestinations(): List<LibraryDest> = listOf(
    LibraryDest(CollectionRoute("favorites"), Strings.str(R.string.favourites), Icons.Outlined.FavoriteBorder),
    LibraryDest(PeopleRoute, Strings.str(R.string.people), Icons.Outlined.People),
    LibraryDest(PlacesRoute, Strings.str(R.string.places), Icons.Outlined.Place),
    LibraryDest(MapRoute, Strings.str(R.string.map), Icons.Outlined.Map),
    LibraryDest(CollectionRoute("videos"), Strings.str(R.string.videos), Icons.Outlined.VideoLibrary),
    LibraryDest(CollectionRoute("recent"), Strings.str(R.string.recently_added), Icons.Outlined.NewReleases),
    LibraryDest(CollectionRoute("archive"), Strings.str(R.string.archive), Icons.Outlined.Archive),
    LibraryDest(LockedRoute, Strings.str(R.string.locked_folder), Icons.Outlined.Lock),
    LibraryDest(SharedLinksRoute, Strings.str(R.string.shared_links), Icons.Outlined.Link),
    LibraryDest(PartnersRoute, Strings.str(R.string.partners), Icons.Outlined.Group),
    LibraryDest(TagsRoute, Strings.str(R.string.tags), Icons.Outlined.Sell),
    LibraryDest(FoldersRoute(), Strings.str(R.string.folders), Icons.Outlined.Folder),
    LibraryDest(LocalAlbumsRoute, Strings.str(R.string.on_this_device), Icons.Outlined.PhoneAndroid),
    LibraryDest(CollectionRoute("trash"), Strings.str(R.string.trash), Icons.Outlined.Delete, conditional = true),
    LibraryDest(DuplicatesRoute, Strings.str(R.string.duplicates), Icons.Outlined.ContentCopy),
)

/** 滑轨中的顶级目的地：这些页面共用汉堡切换（不显示返回键），其余为二级详情页（显示返回键）。 */
private fun isTopLevelDestination(dest: androidx.navigation.NavDestination?): Boolean {
    if (dest == null) return false
    val primary = listOf(
        BackupRoute, PhotosRoute, SearchRoute, AlbumsRoute(false), SettingsRoute, YouRoute,
    )
    if (primary.any { r -> dest.hierarchy.any { it.hasRoute(r::class) } }) return true
    return libraryDestinations().any { lib -> dest.hierarchy.any { it.hasRoute(lib.route::class) } }
}

private data class TopDest(val route: Any, val item: TabItem)

// Built when asked for, so the tab names follow the phone's language.
private val topDestinations: List<TopDest> get() = listOf(
    TopDest(PhotosRoute, TabItem(Strings.str(R.string.photos), Icons.Outlined.Photo, Icons.Outlined.Photo)),
    TopDest(SearchRoute, TabItem(Strings.str(R.string.search), Icons.Outlined.Search, Icons.Outlined.Search)),
    TopDest(AlbumsRoute(false), TabItem(Strings.str(R.string.albums), Icons.Outlined.PhotoAlbum, Icons.Outlined.PhotoAlbum)),
    TopDest(LibraryRoute, TabItem(Strings.str(R.string.library), Icons.Outlined.PhotoLibrary, Icons.Outlined.PhotoLibrary)),
)

/** 轨道导航项（模态/常驻共用）：上半区主导航（照片/搜索/相册/设置/账号）+「资料库」分组。 */
@Composable
private fun RailItems(
    entry: androidx.navigation.NavBackStackEntry?,
    railExpanded: Boolean,
    showLibrary: Boolean = true,
    onSelect: (Any) -> Unit,
) {
    val c = LocalContext.current.container
    val features by c.features.collectAsStateWithLifecycle()
    val settings by c.settings.settings.collectAsStateWithLifecycle()
    val work by c.backup.work.collectAsStateWithLifecycle(emptyList())
    val backingUp = work.any { it.state == WorkInfo.State.RUNNING }
    val dest = entry?.destination
    fun isCurrent(route: Any): Boolean {
        val d = dest ?: return false
        return if (route is CollectionRoute) {
            d.hasRoute(CollectionRoute::class) && entry.toRoute<CollectionRoute>().kind == route.kind
        } else {
            d.hierarchy.any { it.hasRoute(route::class) }
        }
    }
    Column(Modifier.fillMaxHeight().verticalScroll(rememberScrollState())) {
        // 云同步入口：放在汉堡下方、「照片」之前，保留原同步状态与点击交互。
        WideNavigationRailItem(
            railExpanded = railExpanded,
            selected = isCurrent(BackupRoute),
            onClick = { onSelect(BackupRoute) },
            icon = {
                Icon(
                    when {
                        backingUp -> Icons.Outlined.CloudUpload
                        settings.backupEnabled -> Icons.Outlined.CloudDone
                        else -> Icons.Outlined.CloudOff
                    },
                    null,
                )
            },
            label = {
                Text(
                    when {
                        backingUp -> Strings.str(R.string.backing_up)
                        settings.backupEnabled -> Strings.str(R.string.backup_is_on)
                        else -> Strings.str(R.string.backup_is_off)
                    }
                )
            },
        )
        topDestinations.take(3).forEach { top ->
            WideNavigationRailItem(
                railExpanded = railExpanded,
                selected = isCurrent(top.route),
                onClick = { onSelect(top.route) },
                icon = { Icon(top.item.icon, contentDescription = top.item.label) },
                label = { Text(top.item.label) },
            )
        }
        WideNavigationRailItem(
            railExpanded = railExpanded,
            selected = isCurrent(SettingsRoute),
            onClick = { onSelect(SettingsRoute) },
            icon = { Icon(Icons.Outlined.Settings, null) },
            label = { Text(Strings.str(R.string.settings)) },
        )
        WideNavigationRailItem(
            railExpanded = railExpanded,
            selected = isCurrent(YouRoute),
            onClick = { onSelect(YouRoute) },
            icon = { Icon(Icons.Outlined.AccountCircle, null) },
            label = { Text(Strings.str(R.string.you)) },
        )
        if (showLibrary) {
            if (railExpanded) {
                Text(
                    Strings.str(R.string.library),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 4.dp),
                )
            }
            libraryDestinations().forEach { lib ->
                if (lib.conditional && !features.trash) return@forEach
                WideNavigationRailItem(
                    railExpanded = railExpanded,
                    selected = isCurrent(lib.route),
                    onClick = { onSelect(lib.route) },
                    icon = { Icon(lib.icon, null) },
                    label = { Text(lib.label) },
                )
            }
        }
    }
}

/** 手机：模态导航（Dismissible Modal Wide Navigation Rail），从左滑入覆盖 + 遮罩。 */
@Composable
private fun ModalRail(
    state: WideNavigationRailState,
    entry: androidx.navigation.NavBackStackEntry?,
    onNavigate: (Any) -> Unit,
) {
    val scope = rememberCoroutineScope()
    ModalWideNavigationRail(
        state = state,
        hideOnCollapse = true,
    ) {
        RailItems(entry, railExpanded = true) { route ->
            onNavigate(route)
            scope.launch { state.collapse() }
        }
    }
}

/** 平板：常驻可折叠宽导航轨道（WideNavigationRail，WikiReader 式），默认展开，收起为窄栏仅图标+核心操作。 */
@Composable
private fun PermanentRailLayout(
    entry: androidx.navigation.NavBackStackEntry?,
    onNavigate: (Any) -> Unit,
    appNav: @Composable () -> Unit,
) {
    val railState = rememberWideNavigationRailState(initialValue = WideNavigationRailValue.Expanded)
    val scope = rememberCoroutineScope()
    val expanded = railState.targetValue == WideNavigationRailValue.Expanded
    Row(Modifier.fillMaxSize()) {
        WideNavigationRail(
            state = railState,
            modifier = Modifier.fillMaxHeight(),
            header = {
                CtrlSquareButton(
                    if (expanded) Icons.AutoMirrored.Outlined.MenuOpen else Icons.Outlined.Menu,
                    stringResource(R.string.menu),
                    onClick = { scope.launch { if (expanded) railState.collapse() else railState.expand() } },
                    modifier = Modifier.padding(start = 24.dp, top = 4.dp),
                )
            },
        ) {
            // 收起时仅保留核心操作（云同步/照片/搜索/相册/设置/账号），隐藏「资料库」分组。
            RailItems(entry, railExpanded = expanded, onSelect = onNavigate, showLibrary = expanded)
        }
        CompositionLocalProvider(LocalWideRail provides true) {
            Box(Modifier.weight(1f).fillMaxHeight()) { appNav() }
        }
    }
}

@Composable
private fun MainScaffold() {
    val navController = rememberNavController()
    val navigator = remember(navController) { Navigator(navController) }
    val backStack by navController.currentBackStackEntryAsState()
    val dest = backStack?.destination
    val c = LocalContext.current.container
    val settings by c.settings.settings.collectAsStateWithLifecycle()
    val readOnly = settings.readOnly
    val sideNav = settings.sideNav && !readOnly
    val mainTabs = if (sideNav) topDestinations.take(3) else topDestinations
    val selectedIndex = mainTabs.indexOfFirst { top -> dest?.hierarchy?.any { it.hasRoute(top.route::class) } == true }
    val inViewer = dest?.hasRoute(ViewerRoute::class) == true
    // Full-screen photos and videos keep a black status bar: no tinted strip over the picture.
    val fullScreenMedia = inViewer || dest?.let { d -> d.hasRoute(ExternalViewRoute::class) || d.hasRoute(TrimRoute::class) || d.hasRoute(MemoryRoute::class) || d.hasRoute(SlideshowRoute::class) } == true
    val hideTabs = remember { mutableStateOf(false) }

    // Android 13's notification permission: asked once, by itself, when the main screens show and something
    // that notifies is on (automatic backup, or server alerts for admins, which are on from the start), or
    // the first time an upload or offline album starts. After that only Backup and Settings ask.
    val notify = com.oinanleo.immichctrl.m3.ui.components.rememberNotifyPermission()
    val notifyWanted by com.oinanleo.immichctrl.m3.data.NotifyPermission.wanted.collectAsStateWithLifecycle()
    LaunchedEffect(notifyWanted) {
        val st = c.settings.current()
        val admin = c.sessions.active.value?.account?.isAdmin == true
        if (notifyWanted > 0 || st.backupEnabled || (admin && st.adminAlerts)) notify.askOnce()
    }

    // Notifications and other apps ask for something to be opened.
    val openRequest by c.openRequests.collectAsStateWithLifecycle()
    LaunchedEffect(openRequest) {
        val req = openRequest ?: return@LaunchedEffect
        c.openRequests.value = null
        when {
            req.startsWith("memory:") -> navigator.navigate(MemoryRoute(req.removePrefix("memory:")))
            req.startsWith("asset:") -> req.removePrefix("asset:").let { id -> navigator.navigate(ViewerRoute("open:$id", 0, id)) }
            req == "admin" -> if (c.sessions.active.value?.account?.isAdmin == true && !readOnly) navigator.navigate(AdminRoute)
            req == "backup" -> if (!readOnly) navigator.navigate(BackupRoute)
        }
    }
    val external by c.externalUris.collectAsStateWithLifecycle()
    LaunchedEffect(external) {
        if (!external.isNullOrEmpty() && dest?.hasRoute(ExternalViewRoute::class) != true) navigator.navigate(ExternalViewRoute)
    }
    // Read-only mode keeps to the Photos tab: the other tabs, the You page (now opened from the
    // profile picture rather than a tab) and everything that changes the account or settings are left.
    val offLimits = selectedIndex > 0 || dest?.blockedInReadOnly() == true
    LaunchedEffect(readOnly, offLimits) { if (readOnly && offLimits) navController.navigate(PhotosRoute) { popUpTo(0) } }


    fun selectTab(i: Int) {
        navController.navigate(mainTabs[i].route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    // 轨道导航项 = 顶级目的地（平级，无默认主页）：切换即清空返回栈再进入，一级页面间不累积历史记录，
    // 因此在任意一级页面执行系统返回都是「栈底返回」→ 原生 finish 回桌面；saveState/restoreState 保留各页面状态。
    fun selectRail(route: Any) {
        navController.navigate(route) {
            popUpTo(0) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    // 全局 viewer 覆盖层：所有页面（照片/搜索/相册/资料库等）打开照片都走同一个覆盖层动画。
    val viewerState = rememberViewerOverlayState()
    val thumbBounds = remember { mutableStateMapOf<String, Rect>() }

    // 非照片的一级页面按系统返回键回到照片（而不是退出应用）。
    val isPhotos = dest?.hierarchy?.any { it.hasRoute(PhotosRoute::class) } == true
    BackHandler(enabled = isTopLevelDestination(dest) && !isPhotos && !viewerState.open) {
        navController.navigate(PhotosRoute) {
            popUpTo(0) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    CompositionLocalProvider(
        LocalNavigator provides navigator,
        LocalHideTabs provides hideTabs,
        LocalIsTopLevel provides isTopLevelDestination(dest),
        LocalViewerOverlay provides viewerState,
        LocalThumbBounds provides thumbBounds,
    ) {
        BoxWithConstraints(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).windowInsetsPadding(sideInsets())) {
            // NavHost 只在一个组合位置：平板侧栏布局与手机布局切换时用 movableContentOf 移动它，
            // 而不是销毁重建——否则宽屏下打开/关闭照片的转场动画会丢失。
            val railState = rememberWideNavigationRailState()
            val railScope = rememberCoroutineScope()
            val openRail: () -> Unit = { railScope.launch { railState.expand() } }
            val appNav = remember(navController) { movableContentOf { AppNavHost(navController) } }
            val body: @Composable () -> Unit = {
            if (maxWidth >= 600.dp && !readOnly) {
                // Tablets and unfolded foldables: a side rail. The viewer opens in the pane on the
                // right instead of taking over the whole screen (Google Photos-style), so the layout
                // never switches and opening/closing a photo stays smooth.
                Row(Modifier.fillMaxSize()) {
                    // 只在顶级 tab 页显示滑轨；打开图片/设置等页面时隐藏（内容区自动变宽，布局不切换）
                    if (selectedIndex >= 0) {
                        NavigationRail(
                            containerColor = androidx.compose.ui.graphics.Color.Transparent,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxHeight().statusBarsPadding(),
                        ) {
                            Spacer(Modifier.weight(1f))
                            mainTabs.forEachIndexed { i, top ->
                                val selected = i == selectedIndex
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { selectTab(i) },
                                    icon = { Icon(if (selected) top.item.selectedIcon else top.item.icon, contentDescription = top.item.label, modifier = Modifier.size(22.dp)) },
                                    label = { Text(top.item.label) },
                                    colors = androidx.compose.material3.NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                        selectedTextColor = com.oinanleo.immichctrl.m3.ui.theme.CtrlColors.Text,
                                        indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                                        unselectedIconColor = com.oinanleo.immichctrl.m3.ui.theme.CtrlColors.Muted,
                                        unselectedTextColor = com.oinanleo.immichctrl.m3.ui.theme.CtrlColors.Muted,
                                    ),
                                )
                            }
                            Spacer(Modifier.weight(1f))
                        }
                    }
                    Box(Modifier.weight(1f).fillMaxHeight()) { appNav() }
                }
            } else {
                PhoneLayout(
                    navController = navController,
                    showTabs = selectedIndex >= 0 && !hideTabs.value && !readOnly,
                    selectedIndex = selectedIndex,
                    onSelect = ::selectTab,
                    tabs = mainTabs,
                    host = { appNav() },
                )
            }
            }
            if (sideNav) {
                if (maxWidth >= 840.dp) {
                    // 平板（Expanded 窗口）：常驻可完全隐藏的宽导航轨道，默认展开，收起后内容占满全宽。
                    PermanentRailLayout(backStack, ::selectRail, appNav)
                } else {
                    // 手机/窄窗口：模态导航，从左滑入覆盖 + 遮罩。
                    CompositionLocalProvider(LocalOpenRail provides openRail) {
                        Box(Modifier.fillMaxSize()) {
                            Box(Modifier.fillMaxSize()) { appNav() }
                            ModalRail(railState, backStack, ::selectRail)
                        }
                    }
                }
            } else {
                body()
            }
            ViewerOverlay(viewerState)
        }
    }
}

/**
 * Phones: content runs edge to edge and scrolls under a floating glass island.
 * The island shows on the main tabs; pushed screens get the full height.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PhoneLayout(
    navController: NavHostController,
    showTabs: Boolean,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    tabs: List<TopDest> = topDestinations,
    host: @Composable (NavHostController) -> Unit = { AppNavHost(it) },
) {
    val density = LocalDensity.current
    var overlayHeight by remember { mutableStateOf(0.dp) }

    CompositionLocalProvider(
        LocalBottomClearance provides if (selectedIndex >= 0) overlayHeight else 0.dp,
    ) {
        Box(Modifier.fillMaxSize()) {
            host(navController)
            AnimatedVisibility(
                visible = showTabs,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .onSizeChanged { if (it.height > 0) overlayHeight = with(density) { it.height.toDp() } },
            ) {
                com.oinanleo.immichctrl.m3.ui.components.CtrlBottomBar(
                    items = tabs.map { it.item },
                    selectedIndex = selectedIndex,
                    onSelect = onSelect,
                )
            }
        }
    }
}

private val phoneDestinations: List<TopDest> get() = listOf(
    TopDest(PhonePhotosRoute, TabItem(Strings.str(R.string.photos), Icons.Outlined.Photo, Icons.Outlined.Photo)),
    TopDest(PhoneAlbumsRoute, TabItem(Strings.str(R.string.albums), Icons.Outlined.PhotoLibrary, Icons.Outlined.PhotoLibrary)),
)

/**
 * "Use without a server": the phone's own photos and videos, with no Immich account. Signing in to a server from
 * here switches to the full app (AppRoot shows it as soon as there is an account).
 */
@Composable
private fun PhoneScaffold() {
    val c = LocalContext.current.container
    val navController = rememberNavController()
    val navigator = remember(navController) { Navigator(navController) }
    val backStack by navController.currentBackStackEntryAsState()
    val dest = backStack?.destination
    val selectedIndex = phoneDestinations.indexOfFirst { top -> dest?.hierarchy?.any { it.hasRoute(top.route::class) } == true }
    val hideTabs = remember { mutableStateOf(false) }

    // Photos and videos other apps open in ImmichCtrl.
    val external by c.externalUris.collectAsStateWithLifecycle()
    LaunchedEffect(external) {
        if (!external.isNullOrEmpty() && dest?.hasRoute(ExternalViewRoute::class) != true) {
            navController.currentBackStackEntryFlow.first()
            navigator.navigate(ExternalViewRoute)
        }
    }
    // Server-only requests (memories, server photos, admin, backup) have nothing to open here.
    val openRequest by c.openRequests.collectAsStateWithLifecycle()
    LaunchedEffect(openRequest) { if (openRequest != null) c.openRequests.value = null }

    fun selectTab(i: Int) {
        navController.navigate(phoneDestinations[i].route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    CompositionLocalProvider(LocalNavigator provides navigator, LocalHideTabs provides hideTabs) {
        Box(Modifier.fillMaxSize()) {
            PhoneLayout(
                navController = navController,
                showTabs = selectedIndex >= 0 && !hideTabs.value,
                selectedIndex = selectedIndex,
                onSelect = ::selectTab,
                tabs = phoneDestinations,
                host = { PhoneNavHost(it) },
            )
        }
    }
}

@Composable
private fun PhoneNavHost(navController: NavHostController) {
    NavHost(
        navController,
        startDestination = PhonePhotosRoute,
        modifier = Modifier,
        // 预测返回：跟随系统手势，前景页缩小 + 右移 + 圆角，下层页静止提前露出
        popEnterTransition = { EnterTransition.None },
        popExitTransition = {
            scaleOut(animationSpec = tween(450), targetScale = 0.9f) +
                slideOutHorizontally(animationSpec = tween(450)) { it }
        },
    ) {
        composable<PhonePhotosRoute> { Page { com.oinanleo.immichctrl.m3.ui.local.PhonePhotosScreen() } }
        composable<PhoneAlbumsRoute> { Page { com.oinanleo.immichctrl.m3.ui.local.PhoneAlbumsScreen() } }
        composable<LocalAlbumRoute> {
            val r = it.toRoute<LocalAlbumRoute>()
            Page { LocalAlbumScreen(r.bucketId, r.name) }
        }
        composable<ViewerRoute>(
            // 打开照片：从 0.82 缩放进来，带一点紧身的弹簧回弹；关闭：缩回 0.9 淡出
            enterTransition = {
                scaleIn(
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                    initialScale = 0.82f,
                ) + fadeIn(tween(180))
            },
            exitTransition = { fadeOut(tween(180)) },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = {
                scaleOut(
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                    targetScale = 0.9f,
                ) + fadeOut(tween(180))
            },
        ) {
            val r = it.toRoute<ViewerRoute>()
            android.util.Log.w("ViewerOpen", "OLD-ViewerRoute-opened src=${r.source} id=${r.assetId}")
            val scope = this
            CompositionLocalProvider(LocalAnimatedScope provides scope) {
                Page { Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black)) { ViewerScreen(r.source, r.index, r.assetId) } }
            }
        }
        composable<ExternalViewRoute> { DarkScreen { ExternalViewScreen() } }
        composable<TrimRoute> {
            val r = it.toRoute<TrimRoute>()
            DarkScreen { com.oinanleo.immichctrl.m3.ui.viewer.TrimScreen(r.assetId, r.localUri, r.name, r.takenMs) }
        }
        composable<SettingsRoute> { Page { SettingsScreen() } }
        composable<AddAccountRoute> {
            SignInScreen(onDone = {}, onCancel = { if (navController.previousBackStackEntry != null) navController.popBackStack() })
        }
    }
}

/** 页面实体背景：转场动画时背景跟着页面走，不会出现内容浮空。浅色用原窗口浅灰，与白色网格拉开层次。
 *  预测返回由 Navigation Compose 的 popExitTransition 处理（系统手势跟手、可取消），
 *  这里只负责给前景页加圆角裁剪，复刻系统设置应用「缩小 + 右移 + 圆角」的效果。 */
@Composable
private fun Page(content: @Composable () -> Unit) {
    val dark = com.oinanleo.immichctrl.m3.ui.theme.LocalDark.current
    val bg = if (dark) MaterialTheme.colorScheme.background else androidx.compose.ui.graphics.Color(0xFFF3F4F7)
    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer {
                clip = true
                shape = RoundedCornerShape(28.dp)
            }
            .background(bg),
    ) {
        content()
    }
}

@Composable
private fun AppNavHost(navController: NavHostController) {
    SharedTransitionLayout {
        val sharedScope = this
        LaunchedEffect(sharedScope) {
            snapshotFlow { sharedScope.isTransitionActive }.collect { active ->
                if (active) Log.d("PTR", "shared transition active")
            }
        }
        CompositionLocalProvider(LocalSharedTransitionScope provides sharedScope) {
        NavHost(
        navController,
        startDestination = PhotosRoute,
        modifier = Modifier,
        // 预测返回：跟随系统手势，前景页缩小 + 右移 + 圆角，下层页静止提前露出
        popEnterTransition = { EnterTransition.None },
        popExitTransition = {
            scaleOut(animationSpec = tween(450), targetScale = 0.9f) +
                slideOutHorizontally(animationSpec = tween(450)) { it }
        },
    ) {
        composable<PhotosRoute>(
        enterTransition = { fadeIn(tween(150)) },
        exitTransition = { fadeOut(tween(150)) },
) {
        val scope = this
        CompositionLocalProvider(LocalAnimatedScope provides scope) { Page { PhotosScreen() } }
    }
        composable<SearchRoute>(
        enterTransition = { fadeIn(tween(150)) },
        exitTransition = { fadeOut(tween(150)) },
) { Page { SearchScreen() } }
        composable<LibraryRoute>(
        enterTransition = { fadeIn(tween(150)) },
        exitTransition = { fadeOut(tween(150)) },
) { Page { LibraryScreen() } }
        composable<YouRoute>(
        enterTransition = { fadeIn(tween(150)) },
        exitTransition = { fadeOut(tween(150)) },
) { Page { YouScreen() } }

        composable<ViewerRoute>(
            // 打开照片：从 0.82 缩放进来，带一点紧身的弹簧回弹；关闭：缩回 0.9 淡出
            enterTransition = {
                scaleIn(
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                    initialScale = 0.82f,
                ) + fadeIn(tween(180))
            },
            exitTransition = { fadeOut(tween(180)) },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = {
                scaleOut(
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                    targetScale = 0.9f,
                ) + fadeOut(tween(180))
            },
        ) {
            val r = it.toRoute<ViewerRoute>()
            android.util.Log.w("ViewerOpen", "OLD-ViewerRoute-opened src=${r.source} id=${r.assetId}")
            val scope = this
            CompositionLocalProvider(LocalAnimatedScope provides scope) {
                Page { Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black)) { ViewerScreen(r.source, r.index, r.assetId) } }
            }
        }
        composable<AlbumsRoute>(
        enterTransition = { fadeIn(tween(150)) },
        exitTransition = { fadeOut(tween(150)) },
) { Page { AlbumsScreen(it.toRoute<AlbumsRoute>().shared) } }
        composable<AlbumRoute> { Page { AlbumScreen(it.toRoute<AlbumRoute>().id) } }
        composable<PickAssetsRoute> { Page { PickAssetsScreen(it.toRoute<PickAssetsRoute>().albumId) } }
        composable<PeopleRoute> { Page { PeopleScreen() } }
        composable<PersonRoute> { Page { PersonScreen(it.toRoute<PersonRoute>().id) } }
        composable<PlacesRoute> { Page { PlacesScreen() } }
        composable<MapRoute> { Page { MapScreen() } }
        composable<PlaceRoute> { Page { PlaceScreen(it.toRoute<PlaceRoute>().city) } }
        composable<CollectionRoute> { Page { CollectionScreen(it.toRoute<CollectionRoute>().kind) } }
        composable<LockedRoute> { Page { LockedScreen() } }
        composable<SharedLinksRoute> { Page { SharedLinksScreen() } }
        composable<PartnersRoute> { Page { PartnersScreen() } }
        composable<PartnerRoute> {
            val r = it.toRoute<PartnerRoute>()
            Page { PartnerScreen(r.userId, r.name) }
        }
        composable<TagsRoute> { Page { TagsScreen() } }
        composable<TagRoute> {
            val r = it.toRoute<TagRoute>()
            Page { TagScreen(r.id, r.name) }
        }
        composable<FoldersRoute> { Page { FoldersScreen(it.toRoute<FoldersRoute>().path) } }
        composable<MemoryRoute> { DarkScreen { MemoryScreen(it.toRoute<MemoryRoute>().id) } }
        composable<BackupRoute> { Page { BackupScreen() } }
        composable<SettingsRoute> { Page { SettingsScreen() } }
        composable<AccountsRoute> { Page { AccountsScreen() } }
        composable<AdminRoute> { Page { AdminScreen() } }
        composable<LocalAlbumsRoute> { Page { LocalAlbumsScreen() } }
        composable<LocalAlbumRoute> {
            val r = it.toRoute<LocalAlbumRoute>()
            Page { LocalAlbumScreen(r.bucketId, r.name) }
        }
        composable<FreeUpSpaceRoute> { Page { FreeUpSpaceScreen() } }
        composable<ExternalViewRoute> { DarkScreen { ExternalViewScreen() } }
        composable<EditorRoute> { DarkScreen { EditorScreen(it.toRoute<EditorRoute>().assetId) } }
        composable<TrimRoute> {
            val r = it.toRoute<TrimRoute>()
            DarkScreen { com.oinanleo.immichctrl.m3.ui.viewer.TrimScreen(r.assetId, r.localUri, r.name, r.takenMs) }
        }
        composable<SlideshowRoute> {
            val r = it.toRoute<SlideshowRoute>()
            DarkScreen { SlideshowScreen(r.source, r.index) }
        }
        composable<DuplicatesRoute> { Page { DuplicatesScreen() } }
        composable<OfflineAlbumRoute> { Page { OfflineAlbumScreen(it.toRoute<OfflineAlbumRoute>().albumId) } }
        composable<NetworkingRoute> { Page { NetworkingScreen() } }
        composable<SessionsRoute> { Page { com.oinanleo.immichctrl.m3.ui.settings.SessionsScreen() } }
        composable<ApiKeysRoute> { Page { com.oinanleo.immichctrl.m3.ui.settings.ApiKeysScreen() } }
        composable<NotificationsRoute> { Page { com.oinanleo.immichctrl.m3.ui.settings.NotificationsScreen() } }
        composable<AddAccountRoute> {
            SignInScreen(onDone = { navController.popBackStack(PhotosRoute, false) }, onCancel = { if (navController.previousBackStackEntry != null) navController.popBackStack() })
        }
    }
    }
}
}

/**
 * The photo viewer, slideshows, memories and the editor stay dark in light mode too (photos first): the dark
 * Signal palette, with light status and navigation bar icons while they're open.
 */
@Composable
private fun DarkScreen(content: @Composable () -> Unit) {
    val view = androidx.compose.ui.platform.LocalView.current
    val systemDark = androidx.compose.foundation.isSystemInDarkTheme()
    val c = LocalContext.current.container
    val settings by c.settings.settings.collectAsStateWithLifecycle()
    androidx.compose.runtime.DisposableEffect(view, systemDark) {
        val window = (view.context.findActivity())?.window
        val ctl = window?.let { androidx.core.view.WindowCompat.getInsetsController(it, view) }
        ctl?.isAppearanceLightStatusBars = false
        ctl?.isAppearanceLightNavigationBars = false
        onDispose {
            ctl?.isAppearanceLightStatusBars = !systemDark
            ctl?.isAppearanceLightNavigationBars = !systemDark
        }
    }
    com.oinanleo.immichctrl.m3.ui.theme.CtrlDarkTheme(settings.dynamicColor) {
        Box(Modifier.fillMaxSize()) { content() }
    }
}

/**
 * Sideways, the navigation buttons and the camera cutout sit at the left or right edge: the screens keep clear of
 * them (the background still runs edge to edge).
 */
@Composable
private fun sideInsets(): androidx.compose.foundation.layout.WindowInsets =
    androidx.compose.foundation.layout.WindowInsets.navigationBars.union(androidx.compose.foundation.layout.WindowInsets.displayCutout)
        .only(androidx.compose.foundation.layout.WindowInsetsSides.Horizontal)
