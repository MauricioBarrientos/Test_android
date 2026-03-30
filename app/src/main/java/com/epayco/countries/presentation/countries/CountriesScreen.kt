package com.epayco.countries.presentation.countries

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.epayco.countries.domain.model.Country
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState

private enum class CountriesTab { ALL, FAVORITES }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CountriesScreen(
    viewModel: CountriesViewModel,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onCountryClick: (Country) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val countries by viewModel.countriesWithFavoriteState.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()

    var query by rememberSaveable { mutableStateOf("") }
    var selectedTab by rememberSaveable { mutableStateOf(CountriesTab.ALL) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState) {
        val state = uiState
        if (state is CountriesUiState.Error) {
            val result = snackbarHostState.showSnackbar(
                message = state.message,
                actionLabel = "Reintentar"
            )
            if (result.name == "ActionPerformed") viewModel.reloadCurrent()
        }
    }

    val isRefreshing = uiState is CountriesUiState.Loading

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "CountriesApp") },
                actions = {
                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Cambiar tema"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == CountriesTab.ALL,
                    onClick = { selectedTab = CountriesTab.ALL },
                    icon = { Icon(imageVector = Icons.AutoMirrored.Filled.List, contentDescription = "Todos") },
                    label = { Text("Todos") }
                )
                NavigationBarItem(
                    selected = selectedTab == CountriesTab.FAVORITES,
                    onClick = { selectedTab = CountriesTab.FAVORITES },
                    icon = { Icon(imageVector = Icons.Default.Star, contentDescription = "Favoritos") },
                    label = { Text("Favoritos") }
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = if (selectedTab == CountriesTab.ALL) "Explorar paises" else "Tus favoritos",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(top = 8.dp)
            )

            Text(
                text = if (selectedTab == CountriesTab.ALL) {
                    "Busca por nombre y guarda tus paises preferidos"
                } else {
                    "Acceso rapido a los paises que marcaste"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
            )

            OutlinedTextField(
                value = query,
                onValueChange = {
                    query = it
                    viewModel.onSearchQueryChanged(it)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                label = { Text("Buscar pais") },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotBlank()) {
                        TextButton(onClick = {
                            query = ""
                            viewModel.onSearchQueryChanged("")
                        }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Limpiar")
                        }
                    }
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )

            AssistChip(
                onClick = { },
                enabled = false,
                label = {
                    val count = if (selectedTab == CountriesTab.ALL) countries.size else favorites.size
                    Text(text = "$count resultados")
                },
                modifier = Modifier.padding(top = 10.dp)
            )

            when {
                uiState is CountriesUiState.Loading && countries.isEmpty() && selectedTab == CountriesTab.ALL -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                selectedTab == CountriesTab.FAVORITES -> {
                    CountriesList(
                        countries = favorites,
                        onCountryClick = onCountryClick,
                        onToggleFavorite = viewModel::toggleFavorite,
                        isRefreshing = false,
                        onRefresh = {},
                        emptyText = "Aun no tienes paises favoritos"
                    )
                }
                else -> {
                    CountriesList(
                        countries = countries,
                        onCountryClick = onCountryClick,
                        onToggleFavorite = viewModel::toggleFavorite,
                        isRefreshing = isRefreshing,
                        onRefresh = viewModel::reloadCurrent,
                        emptyText = "No encontramos paises con esa busqueda"
                    )
                }
            }
        }
    }
}

@Composable
private fun CountriesList(
    countries: List<Country>,
    onCountryClick: (Country) -> Unit,
    onToggleFavorite: (Country) -> Unit,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    emptyText: String = "Sin resultados"
) {
    SwipeRefresh(
        state = rememberSwipeRefreshState(isRefreshing = isRefreshing),
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        if (countries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emptyText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 12.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(countries, key = { it.cca2 }) { country ->
                    CountryItem(country = country, onClick = onCountryClick, onToggleFavorite = onToggleFavorite)
                }
            }
        }
    }
}
