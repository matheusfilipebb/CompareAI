package br.ufu.facom.compareai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.ui.unit.dp
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.ufu.facom.compareai.presentation.DecisionUiState
import br.ufu.facom.compareai.presentation.DecisionViewModel
import br.ufu.facom.compareai.ui.navigation.Screen
import br.ufu.facom.compareai.ui.screens.AhpMatrixScreen
import br.ufu.facom.compareai.ui.screens.CategoriesScreen
import br.ufu.facom.compareai.ui.screens.ProductDetailScreen
import br.ufu.facom.compareai.ui.screens.ProductValuesInputScreen
import br.ufu.facom.compareai.ui.screens.ProductsScreen
import br.ufu.facom.compareai.ui.screens.ResultsScreen
import br.ufu.facom.compareai.ui.screens.SplashScreen
import br.ufu.facom.compareai.ui.screens.SummaryScreen
import br.ufu.facom.compareai.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                CompareAiApp()
            }
        }
    }
}

@Composable
fun CompareAiApp(
    viewModel: DecisionViewModel = viewModel()
) {
    val navController = rememberNavController()
    val categories by viewModel.categories.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val catalogSource by viewModel.catalogSource.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateNext = {
                    navController.navigate(Screen.Categories.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Categories.route) {
            when (val state = uiState) {
                is DecisionUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                is DecisionUiState.Error -> Column(
                    Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Não foi possível carregar o catálogo.")
                    Text(state.message)
                    Button(onClick = viewModel::loadCategories) { Text("Tentar novamente") }
                }
                else -> CategoriesScreen(
                    categories = categories,
                    catalogSource = catalogSource,
                    onRefresh = viewModel::loadCategories,
                    onSelectCategory = { categoryId ->
                        viewModel.selectCategory(categoryId)
                        navController.navigate(Screen.Products.route)
                    }
                )
            }
        }

        composable(Screen.Products.route) {
            when (val state = uiState) {
                is DecisionUiState.CategorySelected -> {
                    ProductsScreen(
                        category = state.category,
                        products = state.selectedProducts,
                        onBackClick = { navController.popBackStack() },
                        onProductClick = { productId ->
                            navController.navigate(Screen.ProductDetail.createRoute(productId))
                        },
                        onStartAhpClick = {
                            navController.navigate(Screen.AhpMatrix.route)
                        }
                    )
                }
                is DecisionUiState.Success -> {
                    ProductsScreen(
                        category = state.category,
                        products = state.rankingResults.map { it.product },
                        onBackClick = { navController.popBackStack() },
                        onProductClick = { productId ->
                            navController.navigate(Screen.ProductDetail.createRoute(productId))
                        },
                        onStartAhpClick = {
                            navController.navigate(Screen.AhpMatrix.route)
                        }
                    )
                }
                else -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
        }

        composable(
            route = Screen.ProductDetail.route,
            arguments = listOf(navArgument("productId") { type = NavType.StringType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId")
            val currentCategory = when (val state = uiState) {
                is DecisionUiState.CategorySelected -> state.category
                is DecisionUiState.Success -> state.category
                else -> null
            }

            val productsList = when (val state = uiState) {
                is DecisionUiState.CategorySelected -> state.selectedProducts
                is DecisionUiState.Success -> state.rankingResults.map { it.product }
                else -> emptyList()
            }

            val product = productsList.find { it.id == productId }

            if (currentCategory != null && product != null) {
                ProductDetailScreen(
                    category = currentCategory,
                    product = product,
                    onBackClick = { navController.popBackStack() }
                )
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Produto não encontrado")
                }
            }
        }

        composable(Screen.AhpMatrix.route) {
            when (val state = uiState) {
                is DecisionUiState.CategorySelected -> {
                    AhpMatrixScreen(
                        category = state.category,
                        pairwiseMatrix = state.pairwiseMatrix,
                        ahpResult = state.ahpResult,
                        onValueChange = { row, col, value ->
                            viewModel.updatePairwiseValue(row, col, value)
                        },
                        onResetMatrix = {
                            viewModel.resetMatrixToDefault()
                        },
                        onBackClick = { navController.popBackStack() },
                        onNextClick = {
                            navController.navigate(Screen.ProductValuesInput.route)
                        }
                    )
                }
                else -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
        }

        composable(Screen.ProductValuesInput.route) {
            when (val state = uiState) {
                is DecisionUiState.CategorySelected -> {
                    ProductValuesInputScreen(
                        category = state.category,
                        products = state.selectedProducts,
                        onUpdateProductValue = { prodId, critId, newVal ->
                            viewModel.updateProductValue(prodId, critId, newVal)
                        },
                        onBackClick = { navController.popBackStack() },
                        onNextClick = {
                            navController.navigate(Screen.Summary.route)
                        }
                    )
                }
                else -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
        }

        composable(Screen.Summary.route) {
            when (val state = uiState) {
                is DecisionUiState.CategorySelected -> {
                    SummaryScreen(
                        category = state.category,
                        products = state.selectedProducts,
                        ahpResult = state.ahpResult,
                        onBackClick = { navController.popBackStack() },
                        onProcessTopsisClick = {
                            val success = viewModel.processTopsis()
                            if (success) {
                                navController.navigate(Screen.Results.route)
                            }
                        }
                    )
                }
                else -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
        }

        composable(Screen.Results.route) {
            val returnToSummary = { viewModel.returnToEvaluation(); navController.popBackStack(); Unit }
            BackHandler(onBack = returnToSummary)
            when (val state = uiState) {
                is DecisionUiState.Success -> {
                    ResultsScreen(
                        category = state.category,
                        rankingResults = state.rankingResults,
                        idealPositive = state.idealPositive,
                        idealNegative = state.idealNegative,
                        normalizedWeightedMatrix = state.normalizedWeightedMatrix,
                        matrixProducts = state.matrixProducts,
                        onBackClick = returnToSummary,
                        onHomeClick = {
                            viewModel.resetToCategorySelection()
                            navController.navigate(Screen.Categories.route) {
                                popUpTo(Screen.Categories.route) { inclusive = true }
                            }
                        }
                    )
                }
                else -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }
}
