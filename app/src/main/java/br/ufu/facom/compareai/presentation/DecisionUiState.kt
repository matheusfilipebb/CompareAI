package br.ufu.facom.compareai.presentation

import br.ufu.facom.compareai.data.model.CategoryData
import br.ufu.facom.compareai.data.model.DecisionResult
import br.ufu.facom.compareai.data.model.Product
import br.ufu.facom.compareai.domain.engine.AhpResult

sealed interface DecisionUiState {
    object Idle : DecisionUiState
    object Loading : DecisionUiState

    data class CategorySelected(
        val category: CategoryData,
        val selectedProducts: List<Product>,
        val pairwiseMatrix: List<List<Double>>,
        val ahpResult: AhpResult
    ) : DecisionUiState

    data class Success(
        val category: CategoryData,
        val ahpResult: AhpResult,
        val rankingResults: List<DecisionResult>,
        val normalizedWeightedMatrix: List<List<Double>>,
        val matrixProducts: List<Product>,
        val idealPositive: List<Double>,
        val idealNegative: List<Double>
    ) : DecisionUiState

    data class Error(val message: String) : DecisionUiState
}
