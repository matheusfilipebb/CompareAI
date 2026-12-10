package br.ufu.facom.compareai.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufu.facom.compareai.data.model.CategoryData
import br.ufu.facom.compareai.domain.engine.AhpResult
import br.ufu.facom.compareai.ui.theme.ConsistencyGreen
import br.ufu.facom.compareai.ui.theme.ConsistencyGreenContainer
import br.ufu.facom.compareai.ui.theme.InconsistencyRed
import br.ufu.facom.compareai.ui.theme.InconsistencyRedContainer

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AhpMatrixScreen(
    category: CategoryData,
    pairwiseMatrix: List<List<Double>>,
    ahpResult: AhpResult,
    onValueChange: (rowIndex: Int, colIndex: Int, value: Double) -> Unit,
    onResetMatrix: () -> Unit,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit
) {
    val criteria = category.criteria
    val n = criteria.size
    val scrollState = rememberScrollState()

    val saatyOptions = listOf(
        Pair("9", 9.0),
        Pair("7", 7.0),
        Pair("5", 5.0),
        Pair("3", 3.0),
        Pair("1", 1.0),
        Pair("1/3", 1.0 / 3.0),
        Pair("1/5", 1.0 / 5.0),
        Pair("1/7", 1.0 / 7.0),
        Pair("1/9", 1.0 / 9.0)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Ponderação AHP (Escala de Saaty)", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onResetMatrix) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Restaurar Padrão"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            Surface(
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Button(
                        onClick = onNextClick,
                        enabled = ahpResult.isConsistent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            disabledContainerColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        )
                    ) {
                        Text(
                            text = if (ahpResult.isConsistent) "Avançar para Validação e TOPSIS" else "Bloqueado: Matriz Inconsistente",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(scrollState)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            ConsistencyStatusCard(ahpResult = ahpResult)

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Vetor de Pesos dos Critérios (w_j)",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                criteria.forEachIndexed { index, criterion ->
                    val weightPercent = if (index < ahpResult.weights.size) ahpResult.weights[index] * 100.0 else 0.0
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${criterion.name}: ",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "%.1f%%".format(weightPercent),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Comparações Par a Par entre Critérios",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Selecione a importância relativa (1 = Igual, 3 = Moderada, 5 = Forte, 7 = Muito Forte, 9 = Extrema)",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
            )

            for (i in 0 until n) {
                for (j in (i + 1) until n) {
                    val criterionA = criteria[i]
                    val criterionB = criteria[j]
                    val currentValue = pairwiseMatrix[i][j]

                    PairwiseComparisonCard(
                        criterionA = criterionA.name,
                        criterionB = criterionB.name,
                        currentValue = currentValue,
                        options = saatyOptions,
                        onSelectOption = { valNum ->
                            onValueChange(i, j, valNum)
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onResetMatrix,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Restaurar Matriz Inicial Padrão")
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ConsistencyStatusCard(ahpResult: AhpResult) {
    val crPercent = ahpResult.consistencyRatio
    val isOk = ahpResult.isConsistent

    val bgColor = if (isOk) ConsistencyGreenContainer else InconsistencyRedContainer
    val borderColor = if (isOk) ConsistencyGreen else InconsistencyRed
    val textColor = if (isOk) ConsistencyGreen else InconsistencyRed
    val icon = if (isOk) Icons.Default.CheckCircle else Icons.Default.Warning

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, borderColor, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.height(32.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = if (isOk) "Razão de Consistência Válida (OK)" else "Atenção: Matriz Inconsistente!",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "RC = %.4f %s 0.10".format(crPercent, if (isOk) "<=" else ">"),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textColor
                )

                Text(
                    text = "λmáx = %.4f  |  IC = %.4f".format(ahpResult.maxEigenvalue, ahpResult.consistencyIndex),
                    fontSize = 13.sp,
                    color = textColor
                )

                Text(
                    text = if (isOk)
                        "Os julgamentos da matriz são coerentes. Você pode avançar para o ranking."
                    else
                        "A inconsistência lógica excede 10%. Ajuste as comparações pareadas para prosseguir.",
                    fontSize = 12.sp,
                    color = textColor.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PairwiseComparisonCard(
    criterionA: String,
    criterionB: String,
    currentValue: Double,
    options: List<Pair<String, Double>>,
    onSelectOption: (Double) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = criterionA,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "vs",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Text(
                    text = criterionB,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

            Text(
                text = "Escolha o peso na Escala de Saaty:",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.outline
            )

            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                options.forEach { (label, valNum) ->
                    val isSelected = Math.abs(currentValue - valNum) < 0.001

                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectOption(valNum) },
                        label = {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
        }
    }
}
