package com.nozcodex.growgreen.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nozcodex.growgreen.data.AppDatabase
import com.nozcodex.growgreen.ui.screens.*
import com.nozcodex.growgreen.ui.viewmodels.*

@Composable
fun GrowGreenNavGraph(
    navController: NavHostController,
    onNeuroToggle: (Boolean) -> Unit,
    neurofriendlyMode: Boolean,
    database: AppDatabase
) {
    val viewModelFactory = ViewModelFactory(database)

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(onTimeout = {
                navController.navigate(Screen.Onboarding.route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onFinished = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                },
                neurofriendlyMode = neurofriendlyMode,
                onNeuroToggle = onNeuroToggle
            )
        }
        composable(Screen.Dashboard.route) {
            val plantViewModel: PlantViewModel = viewModel(factory = viewModelFactory)
            val envViewModel: EnvironmentViewModel = viewModel(factory = viewModelFactory)
            val logViewModel: LogViewModel = viewModel(factory = viewModelFactory)
            
            DashboardScreen(
                plantViewModel = plantViewModel,
                envViewModel = envViewModel,
                logViewModel = logViewModel,
                neurofriendlyMode = neurofriendlyMode,
                onNeuroToggle = onNeuroToggle,
                onNavigateToCalculators = { navController.navigate(Screen.Calculators.route) },
                onNavigateToIotHub = { navController.navigate(Screen.IotHub.route) },
                onNavigateToPlant = { id -> navController.navigate(Screen.PlantDetail.createRoute(id)) },
                onNavigateToEnvironments = { navController.navigate(Screen.Environments.route) },
                onNavigateToSeedBank = { navController.navigate(Screen.SeedBank.route) },
                onNavigateToInventory = { navController.navigate(Screen.Inventory.route) },
                onNavigateToDossier = { navController.navigate(Screen.Dossier.route) },
                onNavigateToLegalHub = { navController.navigate(Screen.LegalHub.route) },
                onNavigateToVault = { navController.navigate(Screen.Vault.route) },
                onNavigateToSetupSimulator = { navController.navigate(Screen.SetupSimulator.route) }
            )
        }
        composable(Screen.SetupSimulator.route) { SetupSimulatorScreen(onBack = { navController.popBackStack() }) }
        composable(Screen.LegalHub.route) { LegalHubScreen(onBack = { navController.popBackStack() }) }
        composable(
            route = Screen.Vault.route,
            arguments = listOf(navArgument("picking") { type = NavType.BoolType; defaultValue = false })
        ) { backStackEntry ->
            val picking = backStackEntry.arguments?.getBoolean("picking") ?: false
            VaultScreen(
                onBack = { navController.popBackStack() },
                onImageSelected = if (picking) { file ->
                    navController.previousBackStackEntry?.savedStateHandle?.set("selected_image_path", file.absolutePath)
                    navController.popBackStack()
                } else null
            )
        }
        composable(Screen.Environments.route) {
            val envViewModel: EnvironmentViewModel = viewModel(factory = viewModelFactory)
            EnvironmentsScreen(viewModel = envViewModel, onNavigateBack = { navController.popBackStack() })
        }
        composable(Screen.SeedBank.route) {
            val seedViewModel: SeedViewModel = viewModel(factory = viewModelFactory)
            SeedBankScreen(viewModel = seedViewModel, onNavigateBack = { navController.popBackStack() })
        }
        composable(Screen.Inventory.route) {
            val inventoryViewModel: InventoryViewModel = viewModel(factory = viewModelFactory)
            InventoryScreen(viewModel = inventoryViewModel, onNavigateBack = { navController.popBackStack() })
        }
        composable(Screen.Calculators.route) { CalculatorsScreen(onBack = { navController.popBackStack() }) }
        composable(Screen.Scanner.route) { ScannerScreen(onClose = { navController.popBackStack() }) }
        composable(Screen.IotHub.route) {
            val envViewModel: EnvironmentViewModel = viewModel(factory = viewModelFactory)
            IotHubScreen(onBack = { navController.popBackStack() }, envViewModel = envViewModel)
        }
        composable(Screen.Dossier.route) {
            val logViewModel: LogViewModel = viewModel(factory = viewModelFactory)
            val plantViewModel: PlantViewModel = viewModel(factory = viewModelFactory)
            DossierScreen(logViewModel = logViewModel, plantViewModel = plantViewModel, onBack = { navController.popBackStack() })
        }
        composable(
            route = Screen.PlantDetail.route,
            arguments = listOf(navArgument("plantId") { type = NavType.LongType })
        ) { backStackEntry ->
            val plantId = backStackEntry.arguments?.getLong("plantId") ?: 0L
            val plantViewModel: PlantViewModel = viewModel(factory = viewModelFactory)
            val logViewModel: LogViewModel = viewModel(factory = viewModelFactory)
            PlantDetailScreen(
                plantId = plantId,
                plantViewModel = plantViewModel,
                logViewModel = logViewModel,
                navController = navController,
                onBack = { navController.popBackStack() },
                onNavigateToScanner = { navController.navigate(Screen.Scanner.route) },
                onNavigateToDossier = { navController.navigate(Screen.Dossier.route) },
                onNavigateToVault = { picking -> navController.navigate(Screen.Vault.createRoute(picking)) },
                neurofriendlyMode = neurofriendlyMode
            )
        }
    }
}
