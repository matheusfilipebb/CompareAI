package br.ufu.facom.compareai.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import br.ufu.facom.compareai.domain.engine.DecisionValidation
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufu.facom.compareai.data.model.CategoryData
import br.ufu.facom.compareai.data.model.Product

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductValuesInputScreen(
    category: CategoryData,
    products: List<Product>,
    onUpdateProductValue: (productId: String, criterionId: String, newValue: Double) -> Unit,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit
) {
    val scrollState = rememberScrollState()
    val drafts = remember(category.id, products.map { it.id }) {
        mutableStateMapOf<Pair<String, String>, String>().apply {
            products.forEach { product -> category.criteria.forEach { criterion ->
                put(product.id to criterion.id, product.values[criterion.id]?.toString().orEmpty())
            } }
        }
    }
    val valid = products.size >= 2 && products.all { product -> category.criteria.all { criterion ->
        DecisionValidation.validValue(drafts[product.id to criterion.id]?.replace(',', '.')?.toDoubleOrNull())
    } }


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Matriz de Dados dos Produtos", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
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
                        enabled = valid,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Avançar para Resumo & Processamento",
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

            Text(
                text = "Valores de Atributo por Produto",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Você pode revisar ou ajustar os valores brutos das alternativas para cada critério antes da execução do algoritmo TOPSIS",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
            )

            products.forEach { product ->
                ProductMatrixCard(
                    category = category,
                    product = product,
                    drafts = drafts,
                    onDraftChange = { critId, text ->
                        drafts[product.id to critId] = text
                        val parsed = text.replace(',', '.').toDoubleOrNull()
                        if (parsed != null && DecisionValidation.validValue(parsed)) {
                            onUpdateProductValue(product.id, critId, parsed)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ProductMatrixCard(
    category: CategoryData,
    product: Product,
    drafts: Map<Pair<String, String>, String>,
    onDraftChange: (criterionId: String, text: String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = product.name,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            if (!product.model.isNullOrEmpty()) {
                Text(
                    text = "${product.manufacturer ?: ""} • ${product.model}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

            category.criteria.forEach { criterion ->
                val textValue = drafts[product.id to criterion.id].orEmpty()
                val invalid = !DecisionValidation.validValue(textValue.replace(',', '.').toDoubleOrNull())

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1.2f)) {
                        Text(
                            text = criterion.name,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Unidade: ${criterion.unit}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }

                    OutlinedTextField(
                        value = textValue,
                        onValueChange = { onDraftChange(criterion.id, it) },
                        isError = invalid,
                        supportingText = { if (invalid) Text("Valor inválido") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.width(130.dp)
                    )
                }
            }
        }
    }
}
