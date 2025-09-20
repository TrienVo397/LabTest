package rmit.ad.labtest.presentation.navigation

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object Entry : Screen("entry")
    object History : Screen("history")
    
    // Entry screen with optional metric ID for editing
    object EditEntry : Screen("entry/{metricId}") {
        fun createRoute(metricId: Long): String = "entry/$metricId"
    }
}

// Navigation arguments
object NavArgs {
    const val METRIC_ID = "metricId"
}