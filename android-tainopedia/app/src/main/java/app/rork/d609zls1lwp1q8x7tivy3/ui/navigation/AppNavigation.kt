package app.rork.d609zls1lwp1q8x7tivy3.ui.navigation

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CardMembership
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import app.rork.d609zls1lwp1q8x7tivy3.R
import app.rork.d609zls1lwp1q8x7tivy3.data.Catalog
import app.rork.d609zls1lwp1q8x7tivy3.ui.AppUi
import app.rork.d609zls1lwp1q8x7tivy3.ui.AppViewModel
import app.rork.d609zls1lwp1q8x7tivy3.ui.CommunityViewModel
import app.rork.d609zls1lwp1q8x7tivy3.ui.ContentState
import app.rork.d609zls1lwp1q8x7tivy3.ui.LocalApp
import app.rork.d609zls1lwp1q8x7tivy3.ui.components.EmptyState
import app.rork.d609zls1lwp1q8x7tivy3.ui.components.TainopediaHeader
import app.rork.d609zls1lwp1q8x7tivy3.ui.screens.*
import app.rork.d609zls1lwp1q8x7tivy3.ui.theme.Brand
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

private enum class Tab(val route: String, val label: Int, val icon: ImageVector, val selectedIcon: ImageVector) {
    HOME("home", R.string.tab_home, Icons.Outlined.Home, Icons.Filled.Home),
    DIRECTORY("directory", R.string.tab_directory, Icons.Outlined.Group, Icons.Filled.Group),
    EVENTS("events", R.string.tab_events, Icons.Outlined.CalendarMonth, Icons.Filled.CalendarMonth),
    LEARN("learn", R.string.tab_learn, Icons.AutoMirrored.Outlined.MenuBook, Icons.AutoMirrored.Filled.MenuBook),
    SAVED("saved", R.string.tab_saved, Icons.Outlined.BookmarkBorder, Icons.Filled.Bookmark),
}

private val menu: List<Triple<String, Int, ImageVector>> = listOf(
    Triple("account", R.string.my_account, Icons.Outlined.AccountCircle),
    Triple("communities", R.string.my_communities, Icons.Outlined.Groups),
    Triple("dashboard", R.string.community_dashboard, Icons.Outlined.Dashboard),
    Triple("memberships", R.string.memberships, Icons.Outlined.CardMembership),
    Triple("messages", R.string.messages, Icons.Outlined.ChatBubbleOutline),
    Triple("notifications", R.string.notifications, Icons.Outlined.Notifications),
    Triple("advertise", R.string.advertise, Icons.Outlined.Campaign),
    Triple("directions", R.string.directions, Icons.Outlined.Directions),
    Triple("healthcare", R.string.topic_healthcare, Icons.Outlined.MedicalServices),
    Triple("submit", R.string.submit_listing, Icons.Outlined.AddCircleOutline),
    Triple("language", R.string.language_settings, Icons.Outlined.Language),
    Triple("help", R.string.help, Icons.AutoMirrored.Outlined.HelpOutline),
    Triple("about", R.string.about, Icons.Outlined.Info),
    Triple("privacy", R.string.privacy, Icons.Outlined.Shield),
)

@Composable
fun AppNavigation(viewModel: AppViewModel = koinViewModel()) {
    val state by viewModel.contentState.collectAsStateWithLifecycle()
    when (val current = state) {
        ContentState.Loading -> BeforeContent { CircularProgressIndicator(color = Brand.Forest) }
        ContentState.Failed -> BeforeContent {
            EmptyState(stringResource(R.string.load_failed), stringResource(R.string.load_failed_body), action = stringResource(R.string.try_again), onAction = viewModel::load)
        }
        is ContentState.Ready -> AppShell(current.catalog, viewModel)
    }
}

@Composable
private fun BeforeContent(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize().background(Brand.Ivory)) {
        TainopediaHeader(onSearch = null, onMenu = null)
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { content() }
    }
}

@Composable
private fun AppShell(catalog: Catalog, viewModel: AppViewModel) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    val saved by viewModel.saved.collectAsStateWithLifecycle()
    var tabName by rememberSaveable { mutableStateOf(Tab.HOME.name) }
    val tab = Tab.valueOf(tabName)
    val route = entry?.destination?.route
    LaunchedEffect(route) { Tab.entries.firstOrNull { it.route == route }?.let { tabName = it.name } }

    fun message(text: String) { scope.launch { snackbar.currentSnackbarData?.dismiss(); snackbar.showSnackbar(text) } }

    fun openTab(target: Tab) {
        if (target == tab && route != target.route) {
            nav.popBackStack(target.route, inclusive = false)
        } else if (target != tab) {
            tabName = target.name
            nav.navigate(target.route) {
                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    val linkError = stringResource(R.string.link_error)
    val app = AppUi(
        catalog = catalog, saved = saved, adTurn = viewModel.adTurn,
        go = { target -> Tab.entries.firstOrNull { it.route == target }?.let(::openTab) ?: nav.navigate(target) { launchSingleTop = true } },
        back = { nav.popBackStack() },
        toggleSaved = viewModel::toggleSaved,
        message = ::message,
        openLink = { url -> try { context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri())) } catch (e: ActivityNotFoundException) { message(linkError) } },
    )

    CompositionLocalProvider(LocalApp provides app, LocalLayoutDirection provides LayoutDirection.Rtl) {
        // The menu button sits on the right, so the drawer opens from that side.
        ModalNavigationDrawer(
            drawerState = drawer,
            gesturesEnabled = drawer.isOpen,
            scrimColor = Brand.ForestDeep.copy(alpha = .45f),
            drawerContent = {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    MenuSheet { id -> scope.launch { drawer.close() }; app.go("menu/$id") }
                }
            },
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Scaffold(
                    containerColor = Brand.Ivory,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    topBar = { TainopediaHeader(onSearch = { app.go("search") }, onMenu = { scope.launch { drawer.open() } }) },
                    bottomBar = { BottomBar(tab, ::openTab) },
                    snackbarHost = { SnackbarHost(snackbar) },
                ) { padding ->
                    Box(Modifier.padding(padding).consumeWindowInsets(padding).imePadding()) { Destinations(nav) }
                }
                BackHandler(enabled = drawer.isOpen) { scope.launch { drawer.close() } }
            }
        }
    }
}

@Composable
private fun BottomBar(selected: Tab, onSelect: (Tab) -> Unit) {
    Column(Modifier.fillMaxWidth().background(Brand.Paper)) {
        HorizontalDivider(color = Brand.Hairline)
        Row(
            Modifier.align(Alignment.CenterHorizontally).widthIn(max = 600.dp).fillMaxWidth().navigationBarsPadding().padding(horizontal = 6.dp, vertical = 6.dp).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Tab.entries.forEach { tab ->
                val on = tab == selected
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(28.dp)).background(if (on) Brand.Leaf else Color.Transparent)
                        .selectable(selected = on, role = Role.Tab) { onSelect(tab) }.heightIn(min = 60.dp).padding(vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(if (on) tab.selectedIcon else tab.icon, null, Modifier.size(27.dp), tint = Brand.ForestDeep)
                    Text(stringResource(tab.label), style = MaterialTheme.typography.labelSmall, color = Brand.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun MenuSheet(onOpen: (String) -> Unit) {
    ModalDrawerSheet(Modifier.widthIn(max = 330.dp), drawerShape = RoundedCornerShape(topStart = 26.dp, bottomStart = 26.dp), drawerContainerColor = Brand.Ivory) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 16.dp)) {
            Text(stringResource(R.string.menu), Modifier.padding(12.dp).semantics { heading() }, style = MaterialTheme.typography.headlineMedium, color = Brand.ForestDeep)
            menu.forEachIndexed { index, (id, label, icon) ->
                if (index == 6 || index == 10) HorizontalDivider(Modifier.padding(vertical = 8.dp, horizontal = 12.dp), color = Brand.Hairline)
                NavigationDrawerItem(
                    label = { Text(stringResource(label), style = MaterialTheme.typography.titleSmall) }, icon = { Icon(icon, null) }, selected = false, onClick = { onOpen(id) },
                    colors = NavigationDrawerItemDefaults.colors(unselectedIconColor = Brand.Forest, unselectedTextColor = Brand.Ink),
                )
            }
        }
    }
}

@Composable
private fun Destinations(nav: androidx.navigation.NavHostController) {
    val communities: CommunityViewModel = koinViewModel()
    NavHost(nav, startDestination = "home", modifier = Modifier.fillMaxSize(), enterTransition = { fadeIn(tween(220)) }, exitTransition = { fadeOut(tween(160)) }) {
        composable("home") { HomeScreen() }
        composable("directory") { DirectoryScreen(group = null) }
        composable("browse/{group}") { DirectoryScreen(group = it.arguments?.getString("group")) }
        composable("events") { EventsScreen() }
        composable("learn") { LearnScreen(showBack = false) }
        composable("learn-hub") { LearnScreen(showBack = true) }
        composable("saved") { SavedScreen() }
        composable("search") { SearchScreen() }
        composable("categories") { CategoriesScreen() }
        composable("listing/{id}") { ListingScreen(it.arguments?.getString("id").orEmpty()) }
        composable("event/{id}") { EventScreen(it.arguments?.getString("id").orEmpty()) }
        composable("resource/{id}") { ResourceScreen(it.arguments?.getString("id").orEmpty()) }
        composable("section/{id}") { SectionScreen(it.arguments?.getString("id").orEmpty()) }
        composable("books") { BooksScreen() }
        composable("language") { LanguageScreen() }
        composable("word/{id}") { WordScreen(it.arguments?.getString("id").orEmpty()) }
        composable("highered") { HigherEducationScreen() }
        composable("institution/{id}") { InstitutionScreen(it.arguments?.getString("id").orEmpty()) }
        composable("calculator?category={category}") { CalculatorScreen(it.arguments?.getString("category")) }
        composable("dashboard/{community}/{section}") { DashboardSectionScreen(it.arguments?.getString("community").orEmpty(), it.arguments?.getString("section").orEmpty(), communities) }
        composable("feedback/{kind}/{subject}") { FeedbackScreen(it.arguments?.getString("kind").orEmpty(), it.arguments?.getString("subject").orEmpty()) }
        composable("directions?address={address}&name={name}&point={point}") {
            DirectionsScreen(it.arguments?.getString("address").orEmpty(), it.arguments?.getString("name").orEmpty(), parsePoint(it.arguments?.getString("point")))
        }
        composable("healthcare") { HealthcareScreen() }
        composable("health/{id}") { HealthProviderScreen(it.arguments?.getString("id").orEmpty()) }
        composable("menu/{id}") {
            val id = it.arguments?.getString("id").orEmpty()
            if (id == "healthcare") HealthcareScreen() else MenuScreen(id)
        }
    }
}
