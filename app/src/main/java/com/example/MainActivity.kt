package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.AcademicViewModel
import com.example.ui.analytics.AnalyticsScreen
import com.example.ui.components.QuickStyleSwitcherSheetContent
import com.example.ui.dashboard.DashboardScreen
import com.example.ui.metrics.MetricsScreen
import com.example.ui.search.SearchScreen
import com.example.ui.settings.SettingsScreen
import com.example.ui.subjects.SubjectDetailScreen
import com.example.ui.subjects.SubjectsScreen
import com.example.ui.tests.TestsScreen
import com.example.ui.theme.AcademicGraphTheme
import com.example.ui.theme.AppUiStyle
import com.example.ui.theme.LocalStyleSpec

sealed class Screen(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    data object Dashboard : Screen("dashboard", "Home", Icons.Filled.Dashboard, Icons.Outlined.Dashboard)
    data object Subjects : Screen("subjects", "Subjects", Icons.Filled.Book, Icons.Outlined.Book)
    data object Tests : Screen("tests", "Tests", Icons.Filled.Quiz, Icons.Outlined.Quiz)
    data object Metrics : Screen("metrics", "Metrics", Icons.Filled.Insights, Icons.Outlined.Insights)
    data object Analytics : Screen("analytics", "Analytics", Icons.Filled.Analytics, Icons.Outlined.Analytics)
    data object Settings : Screen("settings", "Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
    data object Search : Screen("search", "Search", Icons.Filled.Search, Icons.Outlined.Search)
}

class MainActivity : ComponentActivity() {
    private val viewModel: AcademicViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeConfig by viewModel.themeConfig.collectAsState()
            AcademicGraphTheme(themeConfig = themeConfig) {
                AcademicGraphApp(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcademicGraphApp(viewModel: AcademicViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val themeConfig by viewModel.themeConfig.collectAsState()
    val spec = LocalStyleSpec.current

    var showQuickStyleSheet by remember { mutableStateOf(false) }

    val bottomNavItems = listOf(
        Screen.Dashboard,
        Screen.Subjects,
        Screen.Tests,
        Screen.Metrics,
        Screen.Analytics
    )

    val isSubjectDetail = currentRoute?.startsWith("subject_detail") == true
    val isSecondaryUtility = currentRoute == Screen.Settings.route || currentRoute == Screen.Search.route
    val showAppChrome = !isSubjectDetail

    val dividerColor = if (spec.highContrastBorders) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    val bgPrimary = MaterialTheme.colorScheme.primary
    val bgSecondary = MaterialTheme.colorScheme.secondary
    val baseBg = MaterialTheme.colorScheme.background

    Box(modifier = Modifier.fillMaxSize()) {
        // Subtle ambient tonal light wash behind translucent glass cards in Liquid Material 3 mode
        if (spec.useLiquidGlass) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(color = baseBg)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            bgPrimary.copy(alpha = if (spec.isDark) 0.22f else 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.14f, size.height * 0.12f),
                        radius = size.maxDimension * 0.55f
                    ),
                    center = Offset(size.width * 0.14f, size.height * 0.12f),
                    radius = size.maxDimension * 0.55f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            bgSecondary.copy(alpha = if (spec.isDark) 0.18f else 0.12f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.88f, size.height * 0.58f),
                        radius = size.maxDimension * 0.50f
                    ),
                    center = Offset(size.width * 0.88f, size.height * 0.58f),
                    radius = size.maxDimension * 0.50f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            bgPrimary.copy(alpha = if (spec.isDark) 0.14f else 0.10f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.25f, size.height * 0.92f),
                        radius = size.maxDimension * 0.42f
                    ),
                    center = Offset(size.width * 0.25f, size.height * 0.92f),
                    radius = size.maxDimension * 0.42f
                )
            }
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = if (spec.useLiquidGlass) Color.Transparent else MaterialTheme.colorScheme.background,
            topBar = {
                if (showAppChrome) {
                    Column {
                        TopAppBar(
                            title = {
                                val rawTitle = when (currentRoute) {
                                    Screen.Dashboard.route -> "AcademicGraph"
                                    Screen.Subjects.route -> "Subjects"
                                    Screen.Tests.route -> "Tests & Exams"
                                    Screen.Metrics.route -> "Custom Metrics"
                                    Screen.Analytics.route -> "Analytics"
                                    Screen.Settings.route -> "Settings & Style"
                                    Screen.Search.route -> "Search"
                                    else -> "AcademicGraph"
                                }
                                val formattedTitle = if (spec.uppercaseHeaders) rawTitle.uppercase() else rawTitle
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = formattedTitle,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            },
                            navigationIcon = {
                                if (isSecondaryUtility) {
                                    IconButton(onClick = { navController.popBackStack() }) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Back",
                                            tint = MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                }
                            },
                            actions = {
                                if (!isSecondaryUtility) {
                                    IconButton(
                                        onClick = { showQuickStyleSheet = true },
                                        modifier = Modifier.testTag("top_style_button")
                                    ) {
                                        Icon(
                                            Icons.Outlined.GridView,
                                            contentDescription = "Switch Interface Style",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                if (currentRoute != Screen.Search.route) {
                                    IconButton(
                                        onClick = { navController.navigate(Screen.Search.route) },
                                        modifier = Modifier.testTag("top_search_button")
                                    ) {
                                        Icon(
                                            Icons.Outlined.Search,
                                            contentDescription = "Search",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (currentRoute != Screen.Settings.route) {
                                    IconButton(
                                        onClick = { navController.navigate(Screen.Settings.route) },
                                        modifier = Modifier.testTag("top_settings_button")
                                    ) {
                                        Icon(
                                            Icons.Outlined.Settings,
                                            contentDescription = "Settings",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = when (spec.style) {
                                    AppUiStyle.LIQUID_M3 -> MaterialTheme.colorScheme.surface.copy(alpha = spec.glassBottomAlpha)
                                    else -> MaterialTheme.colorScheme.background
                                },
                                scrolledContainerColor = when (spec.style) {
                                    AppUiStyle.LIQUID_M3 -> MaterialTheme.colorScheme.surface.copy(alpha = spec.glassTopAlpha)
                                    else -> MaterialTheme.colorScheme.surface
                                }
                            )
                        )
                        if (spec.topBarDividerThickness > 0.dp) {
                            HorizontalDivider(
                                thickness = spec.topBarDividerThickness,
                                color = dividerColor
                            )
                        } else if (spec.useLiquidGlass) {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = Color.White.copy(alpha = spec.glassSpecularAlpha * 0.45f)
                            )
                        }
                    }
                }
            },
            bottomBar = {
                if (showAppChrome && !isSecondaryUtility) {
                    val navContent: @Composable () -> Unit = {
                        NavigationBar(
                            modifier = Modifier.testTag("main_navigation_bar"),
                            containerColor = when (spec.style) {
                                AppUiStyle.NEUMORPHISM -> MaterialTheme.colorScheme.background
                                AppUiStyle.LIQUID_M3 -> Color.Transparent
                                else -> MaterialTheme.colorScheme.surface
                            },
                            tonalElevation = 0.dp
                        ) {
                            bottomNavItems.forEach { screen ->
                                val selected = currentRoute == screen.route
                                val navLabel = if (spec.uppercaseHeaders) screen.title.uppercase() else screen.title
                                NavigationBarItem(
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) screen.selectedIcon else screen.unselectedIcon,
                                            contentDescription = screen.title,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = navLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            maxLines = 1
                                        )
                                    },
                                    selected = selected,
                                    onClick = {
                                        if (currentRoute != screen.route) {
                                            navController.navigate(screen.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = if (spec.style == AppUiStyle.NEOBRUTALISM) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.primary
                                        },
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = when (spec.style) {
                                            AppUiStyle.NEOBRUTALISM -> MaterialTheme.colorScheme.primary
                                            AppUiStyle.LIQUID_M3 -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                                            else -> MaterialTheme.colorScheme.primaryContainer
                                        },
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_${screen.route}")
                                )
                            }
                        }
                    }

                    if (spec.useLiquidGlass) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = spec.glassTopAlpha),
                            border = BorderStroke(
                                1.dp,
                                Color.White.copy(alpha = spec.glassSpecularAlpha * 0.55f)
                            )
                        ) {
                            navContent()
                        }
                    } else {
                        Column {
                            if (spec.topBarDividerThickness > 0.dp) {
                                HorizontalDivider(
                                    thickness = spec.topBarDividerThickness,
                                    color = dividerColor
                                )
                            }
                            navContent()
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Dashboard.route,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                enterTransition = {
                    fadeIn(animationSpec = tween(180)) + slideInVertically(
                        animationSpec = tween(180),
                        initialOffsetY = { it / 40 }
                    )
                },
                exitTransition = {
                    fadeOut(animationSpec = tween(140))
                },
                popEnterTransition = {
                    fadeIn(animationSpec = tween(180))
                },
                popExitTransition = {
                    fadeOut(animationSpec = tween(140))
                }
            ) {
                composable(Screen.Dashboard.route) {
                    DashboardScreen(
                        viewModel = viewModel,
                        onNavigateToSubject = { subId ->
                            navController.navigate("subject_detail/$subId")
                        },
                        onNavigateToTests = {
                            navController.navigate(Screen.Tests.route)
                        },
                        onNavigateToMetrics = {
                            navController.navigate(Screen.Metrics.route)
                        }
                    )
                }

                composable(Screen.Subjects.route) {
                    SubjectsScreen(
                        viewModel = viewModel,
                        onNavigateToSubjectDetail = { subId ->
                            navController.navigate("subject_detail/$subId")
                        }
                    )
                }

                composable(
                    route = "subject_detail/{subjectId}",
                    arguments = listOf(navArgument("subjectId") { type = NavType.LongType })
                ) { backStackEntry ->
                    val subjectId = backStackEntry.arguments?.getLong("subjectId") ?: 0L
                    SubjectDetailScreen(
                        subjectId = subjectId,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.Tests.route) {
                    TestsScreen(viewModel = viewModel)
                }

                composable(Screen.Metrics.route) {
                    MetricsScreen(viewModel = viewModel)
                }

                composable(Screen.Analytics.route) {
                    AnalyticsScreen(viewModel = viewModel)
                }

                composable(Screen.Settings.route) {
                    SettingsScreen(viewModel = viewModel)
                }

                composable(Screen.Search.route) {
                    SearchScreen(
                        viewModel = viewModel,
                        onNavigateToSubject = { subId ->
                            navController.navigate("subject_detail/$subId")
                        }
                    )
                }
            }
        }
    }

    if (showQuickStyleSheet) {
        ModalBottomSheet(
            onDismissRequest = { showQuickStyleSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(
                topStart = spec.dialogCornerRadius,
                topEnd = spec.dialogCornerRadius
            )
        ) {
            QuickStyleSwitcherSheetContent(
                selectedStyle = themeConfig.uiStyle,
                onSelectStyle = { style -> viewModel.setUiStyle(style) },
                onOpenFullAppearance = {
                    navController.navigate(Screen.Settings.route)
                },
                onClose = { showQuickStyleSheet = false }
            )
        }
    }
}
