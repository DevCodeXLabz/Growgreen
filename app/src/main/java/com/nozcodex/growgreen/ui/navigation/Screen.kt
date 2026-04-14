package com.nozcodex.growgreen.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Dashboard : Screen("dashboard")
    object Diary : Screen("diary")
    object Calculators : Screen("calculators")
    object Scanner : Screen("scanner")
    object IotHub : Screen("iot_hub")
    object Dossier : Screen("dossier")
    object Environments : Screen("environments")
    object SeedBank : Screen("seed_bank")
    object Inventory : Screen("inventory")
    object LegalHub : Screen("legal_hub")
    object Vault : Screen("vault?picking={picking}") {
        fun createRoute(picking: Boolean = false) = "vault?picking=$picking"
    }
    object SetupSimulator : Screen("setup_simulator")
    object PlantDetail : Screen("plant_detail/{plantId}") {
        fun createRoute(plantId: Long) = "plant_detail/$plantId"
    }
}
