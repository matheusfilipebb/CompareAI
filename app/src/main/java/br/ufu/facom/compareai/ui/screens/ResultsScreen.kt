package br.ufu.facom.compareai.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufu.facom.compareai.data.model.CategoryData
import br.ufu.facom.compareai.data.model.DecisionResult
import br.ufu.facom.compareai.ui.theme.GoldWinnerBorder
import br.ufu.facom.compareai.ui.theme.GoldWinnerContainer
import br.ufu.facom.compareai.ui.theme.GoldWinnerOnContainer
import br.ufu.facom.compareai.ui.theme.GoldWinnerPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(
    category: CategoryData,
    rankingResults: List<DecisionResult>,
    idealPositive: List<Double>,
    idealNegative: List<Double>,
    normalizedWeightedMatrix: List<List<Double>>,
    matrixProducts: List<br.ufu.facom.compareai.data.model.Product>,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit
) {
    val scrollState = rememberScrollState()
    var showDetails by remember { mutableStateOf(false) }

    val winner = rankingResults.firstOrNull()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Ranking Final TOPSIS", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onHomeClick) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Início"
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
                        onClick = onHomeClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Home, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Nova Avaliação (Voltar ao Início)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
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

            Text(
                text = "Resultado para: ${category.name}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.outline
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (winner != null) {
                WinnerCard(winner = winner)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Classificação Completa das Alternativas",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            rankingResults.forEach { result ->
                RankingItemCard(result = result)
                Spacer(modifier = Modifier.height(10.dp))
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Gráfico Comparativo (CC_i)",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    rankingResults.forEach { res ->
                        val ccVal = res.closenessCoefficient
                        val isFirst = res.rankPosition == 1

                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "#${res.rankPosition} ${res.product.name}",
                                    fontSize = 13.sp,
                                    fontWeight = if (isFirst) FontWeight.Bold else FontWeight.SemiBold
                                )
                                Text(
                                    text = "CC_i = %.4f".format(ccVal),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isFirst) GoldWinnerPrimary else MaterialTheme.colorScheme.primary
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(12.dp)
                                    .background(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(6.dp)
                                    )
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(fraction = ccVal.coerceIn(0.0, 1.0).toFloat())
                                        .background(
                                            color = if (isFirst) GoldWinnerPrimary else MaterialTheme.colorScheme.primary,
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedButton(
                onClick = { showDetails = !showDetails },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = if (showDetails) "Ocultar Matrizes e Soluções Ideais" else "Ver Matrizes e Soluções Ideais (A+ e A-)",
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = if (showDetails) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null
                )
            }

            AnimatedVisibility(visible = showDetails) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Soluções Ideais no TOPSIS",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )

                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                            Text("Matriz normalizada ponderada", fontWeight = FontWeight.Bold)
                            normalizedWeightedMatrix.forEachIndexed { i, row ->
                                Text(matrixProducts.getOrNull(i)?.name ?: "Alternativa ${i + 1}", fontWeight = FontWeight.SemiBold)
                                Text(row.mapIndexed { j, value -> "${category.criteria[j].id}: %.4f".format(value) }.joinToString("  |  "), fontSize = 12.sp)
                                Spacer(Modifier.height(8.dp))
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                            category.criteria.forEachIndexed { j, criterion ->
                                val idealPos = if (j < idealPositive.size) idealPositive[j] else 0.0
                                val idealNeg = if (j < idealNegative.size) idealNegative[j] else 0.0

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = criterion.name,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "A+: %.4f".format(idealPos),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )
                                    Text(
                                        text = "A-: %.4f".format(idealNeg),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun WinnerCard(winner: DecisionResult) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, GoldWinnerBorder, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = GoldWinnerContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = GoldWinnerPrimary
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "PRODUTO VENCEDOR (#1)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = GoldWinnerPrimary,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = winner.product.name,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = GoldWinnerOnContainer
            )

            if (!winner.product.model.isNullOrEmpty()) {
                Text(
                    text = "${winner.product.manufacturer ?: ""} • ${winner.product.model}",
                    fontSize = 14.sp,
                    color = GoldWinnerOnContainer.copy(alpha = 0.8f)
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 14.dp),
                color = GoldWinnerBorder.copy(alpha = 0.5f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Coeficiente de Proximidade (CC_i)",
                        fontSize = 11.sp,
                        color = GoldWinnerOnContainer.copy(alpha = 0.8f)
                    )
                    Text(
                        text = "%.4f".format(winner.closenessCoefficient),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = GoldWinnerPrimary
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Distâncias Ideais",
                        fontSize = 11.sp,
                        color = GoldWinnerOnContainer.copy(alpha = 0.8f)
                    )
                    Text(
                        text = "d+ = %.4f | d- = %.4f".format(winner.distanceToIdeal, winner.distanceToAntiIdeal),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldWinnerOnContainer
                    )
                }
            }
        }
    }
}

@Composable
fun RankingItemCard(result: DecisionResult) {
    val isFirst = result.rankPosition == 1

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isFirst) GoldWinnerContainer else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isFirst) 3.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (isFirst) GoldWinnerPrimary else MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isFirst) {
                        Icon(
                            imageVector = Icons.Default.MilitaryTech,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Text(
                            text = "#${result.rankPosition}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = result.product.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isFirst) GoldWinnerOnContainer else MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "d+ = %.4f  |  d- = %.4f".format(result.distanceToIdeal, result.distanceToAntiIdeal),
                    fontSize = 12.sp,
                    color = if (isFirst) GoldWinnerOnContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.outline
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "CC_i",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.outline
                )
                Text(
                    text = "%.4f".format(result.closenessCoefficient),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isFirst) GoldWinnerPrimary else MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
