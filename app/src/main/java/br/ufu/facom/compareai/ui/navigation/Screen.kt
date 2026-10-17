package br.ufu.facom.compareai.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Categories : Screen("categories")
    object Products : Screen("products")
    object ProductDetail : Screen("product_detail/{productId}") {
        fun createRoute(productId: String) = "product_detail/$productId"
    }
    object AhpMatrix : Screen("ahp_matrix")
    object ProductValuesInput : Screen("product_values_input")
    object Summary : Screen("summary")
    object Results : Screen("results")
}
