package com.motokm.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.motokm.app.ui.MotoKmViewModel
import com.motokm.app.ui.navigation.NavRoutes
import com.motokm.app.ui.screens.HomeScreen
import com.motokm.app.ui.screens.SettingsScreen
import com.motokm.app.ui.screens.VehiclesScreen
import com.motokm.app.ui.theme.MotoKmTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MotoKmViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val permissionRefreshTick = mutableIntStateOf(0)
        val notificationPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission(),
        ) {
            permissionRefreshTick.intValue++
        }

        fun requestNotificationPermission() {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                permissionRefreshTick.intValue++
            }
        }

        setContent {
            val permissionTick = permissionRefreshTick.intValue
            MotoKmTheme {
                MotoKmApp(
                    viewModel = viewModel,
                    permissionRefreshTick = permissionTick,
                    onRequestNotificationPermission = ::requestNotificationPermission,
                )
            }
        }
    }
}

private data class BottomTab(
    val route: String,
    val label: String,
    val icon: @Composable () -> Unit,
)

@Composable
private fun MotoKmApp(
    viewModel: MotoKmViewModel,
    permissionRefreshTick: Int,
    onRequestNotificationPermission: () -> Unit,
) {
    // 读取 permissionRefreshTick 以便权限变更后重组设置页
    val notificationsEnabled = remember(permissionRefreshTick) {
        viewModel.canPostNotifications()
    }
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val ocrResult by viewModel.ocrResult.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()

    val tabs = listOf(
        BottomTab(NavRoutes.Home, "首页") { Icon(Icons.Default.Home, contentDescription = null) },
        BottomTab(NavRoutes.Vehicles, "车辆") { Icon(Icons.AutoMirrored.Filled.DirectionsBike, contentDescription = null) },
        BottomTab("settings", "设置") { Icon(Icons.Default.Settings, contentDescription = null) },
    )

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            launchSingleTop = true
            popUpTo(NavRoutes.Home) {
                inclusive = false
            }
        }
    }

    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: NavRoutes.Home

    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it.text)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                tonalElevation = 6.dp,
            ) {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = {
                            navigateToTab(tab.route)
                        },
                        icon = tab.icon,
                        label = { Text(tab.label) },
                    )
                }
            }
        },
        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = NavRoutes.Home,
            modifier = Modifier.padding(padding),
        ) {
            composable(NavRoutes.Home) {
                HomeScreen(
                    uiState = uiState,
                    onMarkFullCharge = viewModel::markFullCharge,
                    onSetTotalMileage = viewModel::setTotalMileage,
                    onUpdateSettings = viewModel::updateSettings,
                    onSelectVehicle = viewModel::selectVehicle,
                    onRecognizeMileageFromImage = viewModel::recognizeMileageFromImage,
                    ocrMileageKm = ocrResult?.mileageKm,
                    onClearOcrResult = viewModel::clearOcrResult,
                    onGoVehicles = {
                        navigateToTab(NavRoutes.Vehicles)
                    },
                )
            }
            composable(NavRoutes.Vehicles) {
                VehiclesScreen(
                    vehicles = uiState.vehicles,
                    selectedId = uiState.selected?.id,
                    onSelect = viewModel::selectVehicle,
                    onAdd = viewModel::addVehicle,
                    onAddedNavigateHome = {
                        navigateToTab(NavRoutes.Home)
                    },
                    onUpdate = viewModel::updateVehicle,
                    onDelete = viewModel::deleteVehicle,
                )
            }
            composable("settings") {
                SettingsScreen(
                    notificationsEnabled = notificationsEnabled,
                    onRequestNotificationPermission = onRequestNotificationPermission,
                    onResetData = viewModel::resetAllData,
                )
            }
        }
    }
}
