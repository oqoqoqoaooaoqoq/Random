package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.OmniTvViewModel
import com.example.ui.screens.ChannelsScreen
import com.example.ui.screens.PortalScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.OmniTvTheme
import kotlinx.coroutines.launch

const val ROUTE_PORTAL = "portal"
const val ROUTE_CHANNELS = "channels"
const val ROUTE_STUDIO = "studio"

private data class OmniTvNavDestination(
    val route: String,
    @StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val omniTvDestinations = listOf(
    OmniTvNavDestination(
        route = ROUTE_PORTAL,
        labelRes = R.string.nav_portal,
        selectedIcon = Icons.Filled.Language,
        unselectedIcon = Icons.Outlined.Language,
        testTag = "nav_portal",
    ),
    OmniTvNavDestination(
        route = ROUTE_CHANNELS,
        labelRes = R.string.nav_channels,
        selectedIcon = Icons.Filled.LiveTv,
        unselectedIcon = Icons.Outlined.LiveTv,
        testTag = "nav_channels",
    ),
    OmniTvNavDestination(
        route = ROUTE_STUDIO,
        labelRes = R.string.nav_studio,
        selectedIcon = Icons.Filled.Tune,
        unselectedIcon = Icons.Outlined.Tune,
        testTag = "nav_studio",
    ),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: OmniTvViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            OmniTvTheme(themeMode = uiState.themeMode) {
                OmniTvApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun OmniTvApp(viewModel: OmniTvViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_PORTAL
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val navigateToRoute: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val showMessage: (String) -> Unit = { message ->
        scope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavigationRail && !(currentRoute == ROUTE_PORTAL && uiState.portal.immersiveMode)) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        omniTvDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToRoute(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        header = {
                            Spacer(modifier = Modifier.height(8.dp))
                            Image(
                                painter = painterResource(id = R.drawable.ic_omnitv_foreground_1796462393992),
                                contentDescription = stringResource(R.string.app_name),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant,
                                        shape = RoundedCornerShape(12.dp),
                                    ),
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        },
                    ) {
                        omniTvDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                alwaysShowLabel = true,
                                onClick = { navigateToRoute(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_PORTAL,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        composable(ROUTE_PORTAL) {
                            PortalScreen(
                                uiState = uiState,
                                onPageStarted = viewModel::onWebPageStarted,
                                onProgressChanged = viewModel::onWebProgressChanged,
                                onTitleReceived = viewModel::onWebTitleReceived,
                                onPageFinished = viewModel::onWebPageFinished,
                                onError = viewModel::onWebError,
                                onLoadUrl = viewModel::loadPortalUrl,
                                onRetry = viewModel::retryPortal,
                                onToggleDesktop = viewModel::setDesktopMode,
                                onToggleImmersive = viewModel::toggleImmersivePortal,
                                onBookmarkPage = viewModel::bookmarkCurrentPage,
                                onSwitchToChannels = { navigateToRoute(ROUTE_CHANNELS) },
                                onShowMessage = showMessage,
                            )
                        }

                        composable(ROUTE_CHANNELS) {
                            ChannelsScreen(
                                uiState = uiState,
                                onSelectStream = viewModel::selectStream,
                                onAddCustomStream = viewModel::addCustomStream,
                                onPickLocalVideo = viewModel::playLocalVideo,
                                onRemoveCustomStream = viewModel::removeCustomStream,
                                onPlayerError = viewModel::setPlayerError,
                            )
                        }

                        composable(ROUTE_STUDIO) {
                            StudioScreen(
                                uiState = uiState,
                                onOpenBookmark = { url ->
                                    viewModel.loadPortalUrl(url)
                                    navigateToRoute(ROUTE_PORTAL)
                                },
                                onAddBookmark = viewModel::addBookmark,
                                onRemoveBookmark = viewModel::removeBookmark,
                                onSetHomeUrl = viewModel::setHomePortalUrl,
                                onToggleDesktopMode = viewModel::setDesktopMode,
                                onToggleCompactChrome = viewModel::setCompactChrome,
                                onSelectThemeMode = viewModel::setThemeMode,
                                onClearCache = viewModel::clearWebData,
                                onShowMessage = showMessage,
                            )
                        }
                    }
                }
            }
        }
    }
}
