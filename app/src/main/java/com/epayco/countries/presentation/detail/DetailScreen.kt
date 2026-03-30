package com.epayco.countries.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.epayco.countries.R
import com.epayco.countries.presentation.countries.CountriesViewModel
import com.epayco.countries.presentation.countries.DetailUiState
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    cca2: String,
    viewModel: CountriesViewModel,
    onBack: () -> Unit
) {
    val detailState by viewModel.detailUiState.collectAsStateWithLifecycle()

    LaunchedEffect(cca2) {
        viewModel.loadCountryDetail(cca2)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Detalle") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        floatingActionButton = {
            val state = detailState
            if (state is DetailUiState.Success) {
                FloatingActionButton(onClick = { viewModel.toggleFavorite(state.country) }) {
                    Icon(
                        painter = painterResource(
                            id = if (state.country.isFavorite) R.drawable.ic_star_filled else R.drawable.ic_star_outline
                        ),
                        contentDescription = "Favorito"
                    )
                }
            }
        }
    ) { paddingValues ->
        when (val state = detailState) {
            DetailUiState.Idle,
            DetailUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is DetailUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                        OutlinedButton(
                            onClick = { viewModel.loadCountryDetail(cca2) },
                            modifier = Modifier.padding(top = 12.dp)
                        ) {
                            Text(text = "Reintentar")
                        }
                    }
                }
            }

            is DetailUiState.Success -> {
                val country = state.country
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                ) {
                    AsyncImage(
                        model = country.flagPng,
                        contentDescription = country.commonName,
                        placeholder = painterResource(id = R.drawable.ic_flag_placeholder),
                        error = painterResource(id = R.drawable.ic_flag_placeholder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentScale = ContentScale.Crop
                    )

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = country.commonName,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = country.cca2,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        InfoRow(label = "Nombre oficial", value = country.officialName)
                        InfoRow(label = "Capital", value = country.capital.ifBlank { "Sin capital" })
                        InfoRow(label = "Region", value = country.region)
                        InfoRow(label = "Subregion", value = country.subregion)
                        InfoRow(
                            label = "Poblacion",
                            value = NumberFormat.getNumberInstance(Locale.getDefault()).format(country.population)
                        )
                        InfoRow(label = "Idiomas", value = country.languages.ifBlank { "No disponible" })
                        InfoRow(label = "Monedas", value = country.currencies.ifBlank { "No disponible" })
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}
