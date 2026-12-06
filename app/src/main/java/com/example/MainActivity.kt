package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.UiState
import com.example.data.repository.AcademyRepository
import com.example.ui.components.CampusLogoMark
import com.example.ui.screens.AboutContactScreen
import com.example.ui.screens.AdminRouteScreen
import com.example.ui.screens.CoursesScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.CampusITTheme
import com.example.ui.viewmodel.PublicViewModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

const val ROUTE_HOME = "home"
const val ROUTE_COURSES = "courses"
const val ROUTE_GALLERY = "gallery"
const val ROUTE_ABOUT_CONTACT = "about_contact"
const val ROUTE_ADMIN = "admin"

private data class NavDestinationItem(
    val route: String,
    val labelResId: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val appDestinations = listOf(
    NavDestinationItem(ROUTE_HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home),
    NavDestinationItem(ROUTE_COURSES, R.string.nav_courses, Icons.Rounded.School, Icons.Outlined.School),
    NavDestinationItem(ROUTE_GALLERY, R.string.nav_gallery, Icons.Rounded.PhotoLibrary, Icons.Outlined.PhotoLibrary),
    NavDestinationItem(ROUTE_ABOUT_CONTACT, R.string.nav_about, Icons.Rounded.Info, Icons.Outlined.Info),
    NavDestinationItem(ROUTE_ADMIN, R.string.nav_admin, Icons.Rounded.AdminPanelSettings, Icons.Outlined.AdminPanelSettings)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CampusITTheme {
                CampusAcademyApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusAcademyApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_HOME

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val publicViewModel: PublicViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                PublicViewModel(AcademyRepository(db))
            }
        }
    )

    val siteSettings by publicViewModel.siteSettings.collectAsStateWithLifecycle()
    val coursesState by publicViewModel.coursesState.collectAsStateWithLifecycle()
    val galleryState by publicViewModel.galleryState.collectAsStateWithLifecycle()
    val advantages by publicViewModel.advantagesState.collectAsStateWithLifecycle()
    val preselectedCourse by publicViewModel.selectedCourseForRegistration.collectAsStateWithLifecycle()
    val contactSubmitState by publicViewModel.contactSubmitState.collectAsStateWithLifecycle()

    val navigateTo: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = { CampusLogoMark() },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        appDestinations.forEach { item ->
                            val selected = currentRoute == item.route
                            val label = stringResource(id = item.labelResId)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.secondary,
                                    selectedTextColor = MaterialTheme.colorScheme.secondary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag("nav_tab_${item.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        appDestinations.forEach { item ->
                            val selected = currentRoute == item.route
                            val label = stringResource(id = item.labelResId)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.secondary,
                                    selectedTextColor = MaterialTheme.colorScheme.secondary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag("nav_rail_${item.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_HOME,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(ROUTE_HOME) {
                            HomeScreen(
                                settings = siteSettings,
                                coursesState = coursesState,
                                advantages = advantages,
                                onNavigateCourses = { navigateTo(ROUTE_COURSES) },
                                onNavigateGallery = { navigateTo(ROUTE_GALLERY) },
                                onNavigateContact = { navigateTo(ROUTE_ABOUT_CONTACT) },
                                onCourseClick = { course ->
                                    publicViewModel.selectCourseForRegistration(course.title)
                                    navigateTo(ROUTE_COURSES)
                                }
                            )
                        }
                        composable(ROUTE_COURSES) {
                            CoursesScreen(
                                coursesState = coursesState,
                                onRegisterCourse = { course ->
                                    publicViewModel.selectCourseForRegistration(course.title)
                                    navigateTo(ROUTE_ABOUT_CONTACT)
                                }
                            )
                        }
                        composable(ROUTE_GALLERY) {
                            GalleryScreen(
                                galleryState = galleryState,
                                onOpenAdmin = { navigateTo(ROUTE_ADMIN) }
                            )
                        }
                        composable(ROUTE_ABOUT_CONTACT) {
                            val coursesList = (coursesState as? UiState.Success)?.data.orEmpty()
                            AboutContactScreen(
                                settings = siteSettings,
                                courses = coursesList,
                                advantages = advantages,
                                preselectedCourse = preselectedCourse,
                                contactSubmitState = contactSubmitState,
                                onSubmitContact = { name, phone, course, msg ->
                                    publicViewModel.submitContactForm(name, phone, course, msg)
                                },
                                onResetSubmitState = { publicViewModel.resetContactSubmitState() },
                                onNavigateHome = { navigateTo(ROUTE_HOME) },
                                onNavigateCourses = { navigateTo(ROUTE_COURSES) },
                                onNavigateGallery = { navigateTo(ROUTE_GALLERY) }
                            )
                        }
                        composable(ROUTE_ADMIN) {
                            AdminRouteScreen(
                                onShowSnackbar = { msg ->
                                    scope.launch {
                                        snackbarHostState.showSnackbar(msg)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
