package com.slcatwujian.lztools

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.slcatwujian.lztools.ui.screens.FavoritesViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavGraphBuilder
import com.slcatwujian.lztools.navigation.Screen
import com.slcatwujian.lztools.ui.screens.FavoritesScreen
import com.slcatwujian.lztools.ui.screens.SettingsScreen
import com.slcatwujian.lztools.ui.screens.ToolsScreen
import com.slcatwujian.lztools.tools.imagecompress.ImageCompressScreen
import com.slcatwujian.lztools.tools.imageconvert.ImageConvertScreen
import com.slcatwujian.lztools.tools.colorconverter.ColorConverterScreen
import com.slcatwujian.lztools.tools.hashcalculator.HashCalculatorScreen
import com.slcatwujian.lztools.tools.ipquery.IpQueryScreen
import com.slcatwujian.lztools.tools.markdowneditor.MarkdownEditorScreen
import com.slcatwujian.lztools.tools.urlshortener.UrlShortenerScreen
import com.slcatwujian.lztools.tools.handheldbarrage.HandheldBarrageScreen
import com.slcatwujian.lztools.tools.handheldbarrage.HandheldBarrageDisplayScreen
import com.slcatwujian.lztools.tools.handheldbarrage.BarrageConfig
import com.slcatwujian.lztools.tools.handheldbarrage.BarrageConfigManager
import com.slcatwujian.lztools.tools.timestampconverter.TimestampConverterScreen
import com.slcatwujian.lztools.tools.videoaudioextractor.VideoAudioExtractorScreen
import com.slcatwujian.lztools.tools.passwordchecker.PasswordCheckerScreen
import com.slcatwujian.lztools.tools.passwordgenerator.PasswordGeneratorScreen
import com.slcatwujian.lztools.tools.qrcode.QRCodeScreen
import com.slcatwujian.lztools.tools.calculator.CalculatorScreen
import com.slcatwujian.lztools.ui.theme.LztoolsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LztoolsTheme {
                MainScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val screens = listOf(Screen.Tools, Screen.Favorites, Screen.Settings)
    
    val context = LocalContext.current
    val favoritesViewModel: FavoritesViewModel = viewModel(
        factory = FavoritesViewModel.Factory(context)
    )
    
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isFullscreenRoute = currentRoute == Screen.HandheldBarrageDisplay.route
    
    // 判断是否为工具页面（不显示底部导航栏）
    val isToolRoute = currentRoute != null && 
        currentRoute != Screen.Tools.route && 
        currentRoute != Screen.Favorites.route && 
        currentRoute != Screen.Settings.route && 
        currentRoute != Screen.HandheldBarrageDisplay.route
    
    if (isFullscreenRoute || isToolRoute) {
        // 全屏显示或工具页面，不显示底部导航栏
        NavHost(
            navController = navController,
            startDestination = Screen.Tools.route,
            modifier = Modifier.fillMaxSize(),
            enterTransition = { slideInHorizontally(animationSpec = tween(300)) { it } },
            exitTransition = { slideOutHorizontally(animationSpec = tween(300)) { -it } },
            popEnterTransition = { slideInHorizontally(animationSpec = tween(300)) { -it } },
            popExitTransition = { slideOutHorizontally(animationSpec = tween(300)) { it } }
        ) {
            MainNavigation(navController, favoritesViewModel)
            FullscreenNavigation(navController)
        }
    } else {
        // 正常显示，带底部导航栏
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                NavigationBar {
                    val currentDestination = navBackStackEntry?.destination
                    
                    screens.forEach { screen ->
                        screen.icon?.let { icon ->
                            NavigationBarItem(
                                icon = { Icon(icon, contentDescription = null) },
                                label = { Text(screen.title) },
                                selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                                onClick = {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Tools.route,
                modifier = Modifier.padding(innerPadding),
                enterTransition = { slideInHorizontally(animationSpec = tween(300)) { it } },
                exitTransition = { slideOutHorizontally(animationSpec = tween(300)) { -it } },
                popEnterTransition = { slideInHorizontally(animationSpec = tween(300)) { -it } },
                popExitTransition = { slideOutHorizontally(animationSpec = tween(300)) { it } }
            ) {
                MainNavigation(navController, favoritesViewModel)
                FullscreenNavigation(navController)
            }
        }
    }
}

fun NavGraphBuilder.MainNavigation(navController: NavController, favoritesViewModel: FavoritesViewModel) {
    composable(
        Screen.Tools.route
    ) {
        ToolsScreen(
            favoritesViewModel = favoritesViewModel,
            onToolClick = { toolId ->
                navController.navigate(toolId)
            }
        )
    }
    composable(
        Screen.Favorites.route
    ) {
        FavoritesScreen(
            favoritesViewModel = favoritesViewModel,
            onToolClick = { toolId ->
                navController.navigate(toolId)
            }
        )
    }
    composable(
        Screen.Settings.route
    ) {
        SettingsScreen()
    }
    composable(
        Screen.ImageCompress.route
    ) {
        ImageCompressScreen(
            onBackClick = { navController.popBackStack() }
        )
    }
    composable(
        Screen.ImageConvert.route
    ) {
        ImageConvertScreen(
            onBackClick = { navController.popBackStack() }
        )
    }
    composable(
        Screen.ColorConverter.route
    ) {
        ColorConverterScreen(
            onBackClick = { navController.popBackStack() }
        )
    }
    composable(
        Screen.HashCalculator.route
    ) {
        HashCalculatorScreen(
            onBackClick = { navController.popBackStack() }
        )
    }
    composable(
        Screen.IpQuery.route
    ) {
        IpQueryScreen(
            onBackClick = { navController.popBackStack() }
        )
    }
    composable(
        Screen.MarkdownEditor.route
    ) {
        MarkdownEditorScreen(
            onBackClick = { navController.popBackStack() }
        )
    }
    composable(
        Screen.UrlShortener.route
    ) {
        UrlShortenerScreen(
            onBackClick = { navController.popBackStack() }
        )
    }
    composable(
        Screen.HandheldBarrage.route
    ) {
        HandheldBarrageScreen(
            onBackClick = { navController.popBackStack() },
            onShowBarrage = { config ->
                BarrageConfigManager.setConfig(config)
                navController.navigate(Screen.HandheldBarrageDisplay.route)
            }
        )
    }
    composable(
        Screen.TimestampConverter.route
    ) {
        TimestampConverterScreen(
            onBackClick = { navController.popBackStack() }
        )
    }
    composable(
        Screen.VideoAudioExtractor.route
    ) {
        VideoAudioExtractorScreen(
            onBackClick = { navController.popBackStack() }
        )
    }
    composable(
        Screen.PasswordChecker.route
    ) {
        PasswordCheckerScreen(
            onBackClick = { navController.popBackStack() }
        )
    }
    composable(
        Screen.PasswordGenerator.route
    ) {
        PasswordGeneratorScreen(
            onBackClick = { navController.popBackStack() }
        )
    }
    composable(
        Screen.QRCode.route
    ) {
        QRCodeScreen(
            onBackClick = { navController.popBackStack() }
        )
    }
    composable(
        Screen.Calculator.route
    ) {
        CalculatorScreen(
            onBackClick = { navController.popBackStack() }
        )
    }
}

fun NavGraphBuilder.FullscreenNavigation(navController: NavController) {
    composable(
        Screen.HandheldBarrageDisplay.route
    ) {
        HandheldBarrageDisplayScreen(
            config = BarrageConfigManager.getCurrentConfig(),
            onExit = { navController.popBackStack() }
        )
    }
}