package br.ufu.facom.compareai.presentation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.ufu.facom.compareai.data.model.CategoryData
import br.ufu.facom.compareai.data.model.Product
import br.ufu.facom.compareai.data.repository.DecisionRepository
import br.ufu.facom.compareai.domain.engine.AhpEngine
import br.ufu.facom.compareai.domain.engine.TopsisEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import br.ufu.facom.compareai.data.source.CategorySourceFactory
import br.ufu.facom.compareai.domain.engine.DecisionValidation

class DecisionViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DecisionRepository(CategorySourceFactory.create(application))
    private var loadJob: Job? = null
    private var lastEvaluation: DecisionUiState.CategorySelected? = null
    private val _catalogSource = MutableStateFlow("")
    val catalogSource: StateFlow<String> = _catalogSource.asStateFlow()

    private val _categories = MutableStateFlow<List<CategoryData>>(emptyList())
    val categories: StateFlow<List<CategoryData>> = _categories.asStateFlow()

    private val _uiState = MutableStateFlow<DecisionUiState>(DecisionUiState.Idle)
    val uiState: StateFlow<DecisionUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
    }

    fun loadCategories() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = DecisionUiState.Loading
            try {
                val catalog = repository.getCategories()
                _categories.value = catalog.categories
                _catalogSource.value = catalog.source
                _uiState.value = DecisionUiState.Idle
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _categories.value = emptyList()
                _catalogSource.value = ""
                _uiState.value = DecisionUiState.Error(e.localizedMessage ?: "Falha ao carregar catálogo.")
            }
        }
    }

    fun selectCategory(categoryId: String) {
        val category = _categories.value.find { it.id == categoryId } ?: return
        lastEvaluation = null
        val currentMatrix = category.pairwiseMatrix.map { it.toList() }
        val ahpResult = AhpEngine.calculateWeightsAndConsistency(currentMatrix)

        _uiState.value = DecisionUiState.CategorySelected(
            category = category,
            selectedProducts = category.products,
            pairwiseMatrix = currentMatrix,
            ahpResult = ahpResult
        )
    }

    fun updatePairwiseValue(rowIndex: Int, colIndex: Int, value: Double) {
        val currentState = _uiState.value as? DecisionUiState.CategorySelected ?: return
        val matrix = currentState.pairwiseMatrix.map { it.toMutableList() }.toMutableList()

        if (rowIndex != colIndex && value.isFinite() && value > 0.0 && rowIndex in matrix.indices && colIndex in matrix[rowIndex].indices) {
            matrix[rowIndex][colIndex] = value
            if (value != 0.0 && rowIndex != colIndex) {
                matrix[colIndex][rowIndex] = 1.0 / value
            }
        }

        val ahpResult = AhpEngine.calculateWeightsAndConsistency(matrix)

        _uiState.value = currentState.copy(
            pairwiseMatrix = matrix,
            ahpResult = ahpResult
        )
    }

    fun updateProductValue(productId: String, criterionId: String, newValue: Double) {
        val currentState = _uiState.value as? DecisionUiState.CategorySelected ?: return
        if (!DecisionValidation.validValue(newValue)) return
        val updatedProducts = currentState.selectedProducts.map { p ->
            if (p.id == productId) {
                val newValues = p.values.toMutableMap()
                newValues[criterionId] = newValue
                p.copy(values = newValues)
            } else {
                p
            }
        }

        _uiState.value = currentState.copy(selectedProducts = updatedProducts)
    }

    fun addProduct(newProduct: Product) {
        val currentState = _uiState.value as? DecisionUiState.CategorySelected ?: return
        val updatedProducts = currentState.selectedProducts + newProduct
        _uiState.value = currentState.copy(selectedProducts = updatedProducts)
    }

    fun removeProduct(productId: String) {
        val currentState = _uiState.value as? DecisionUiState.CategorySelected ?: return
        val updatedProducts = currentState.selectedProducts.filter { it.id != productId }
        _uiState.value = currentState.copy(selectedProducts = updatedProducts)
    }

    fun processTopsis(): Boolean {
        val currentState = _uiState.value as? DecisionUiState.CategorySelected ?: return false
        val ahpResult = currentState.ahpResult

        if (!ahpResult.isConsistent || !DecisionValidation.validProducts(currentState.selectedProducts, currentState.category.criteria)) {
            return false
        }

        val topsisDetails = TopsisEngine.calculateRanking(
            products = currentState.selectedProducts,
            criteria = currentState.category.criteria,
            weights = ahpResult.weights
        )

        lastEvaluation = currentState
        _uiState.value = DecisionUiState.Success(
            category = currentState.category,
            ahpResult = ahpResult,
            rankingResults = topsisDetails.results,
            normalizedWeightedMatrix = topsisDetails.normalizedWeightedMatrix,
            matrixProducts = currentState.selectedProducts,
            idealPositive = topsisDetails.idealPositive,
            idealNegative = topsisDetails.idealNegative
        )

        return true
    }

    fun returnToEvaluation() {
        lastEvaluation?.let { _uiState.value = it }
    }

    fun resetToCategorySelection() {
        lastEvaluation = null
        _uiState.value = DecisionUiState.Idle
    }

    fun resetMatrixToDefault() {
        val currentState = _uiState.value as? DecisionUiState.CategorySelected ?: return
        val originalCategory = repository.getCategoryById(currentState.category.id) ?: return
        val defaultMatrix = originalCategory.pairwiseMatrix.map { it.toList() }
        val ahpResult = AhpEngine.calculateWeightsAndConsistency(defaultMatrix)

        _uiState.value = currentState.copy(
            pairwiseMatrix = defaultMatrix,
            ahpResult = ahpResult
        )
    }
}
