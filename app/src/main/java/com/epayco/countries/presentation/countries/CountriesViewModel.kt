package com.epayco.countries.presentation.countries

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.epayco.countries.domain.model.Country
import com.epayco.countries.domain.repository.CountryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CountriesViewModel @Inject constructor(
    private val repository: CountryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<CountriesUiState>(CountriesUiState.Loading)
    val uiState: StateFlow<CountriesUiState> = _uiState.asStateFlow()

    val favoriteIds: StateFlow<Set<String>> = repository.getFavoriteIds().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptySet()
    )

    val favorites: StateFlow<List<Country>> = repository.getAllFavorites().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val countriesWithFavoriteState: StateFlow<List<Country>> = combine(
        uiState,
        favoriteIds
    ) { state, favoritesSet ->
        when (state) {
            is CountriesUiState.Success -> state.countries.map { country ->
                country.copy(isFavorite = favoritesSet.contains(country.cca2))
            }
            else -> emptyList()
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val _detailUiState = MutableStateFlow<DetailUiState>(DetailUiState.Idle)
    val detailUiState: StateFlow<DetailUiState> = _detailUiState.asStateFlow()

    private var searchJob: Job? = null
    private var currentQuery = ""

    init {
        loadAllCountries()
    }

    fun onSearchQueryChanged(query: String) {
        currentQuery = query.trim()
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            when {
                currentQuery.isBlank() -> loadAllCountries()
                currentQuery.length >= 2 -> searchCountries(currentQuery)
            }
        }
    }

    fun loadAllCountries() {
        viewModelScope.launch {
            _uiState.value = CountriesUiState.Loading
            repository.getAllCountries()
                .onSuccess { countries -> _uiState.value = CountriesUiState.Success(countries) }
                .onFailure { throwable ->
                    _uiState.value = CountriesUiState.Error(
                        throwable.message ?: "No se pudieron cargar los paises"
                    )
                }
        }
    }

    private fun searchCountries(name: String) {
        viewModelScope.launch {
            _uiState.value = CountriesUiState.Loading
            repository.searchCountries(name)
                .onSuccess { countries -> _uiState.value = CountriesUiState.Success(countries) }
                .onFailure { throwable ->
                    _uiState.value = CountriesUiState.Error(
                        throwable.message ?: "No se pudo realizar la busqueda"
                    )
                }
        }
    }

    fun reloadCurrent() {
        if (currentQuery.length >= 2) searchCountries(currentQuery) else loadAllCountries()
    }

    fun loadCountryDetail(cca2: String) {
        viewModelScope.launch {
            _detailUiState.value = DetailUiState.Loading
            repository.getCountryByCca2(cca2)
                .onSuccess { country ->
                    val isFavorite = favoriteIds.value.contains(country.cca2)
                    _detailUiState.value = DetailUiState.Success(country.copy(isFavorite = isFavorite))
                }
                .onFailure { throwable ->
                    _detailUiState.value = DetailUiState.Error(
                        throwable.message ?: "No se pudo cargar el detalle"
                    )
                }
        }
    }

    fun toggleFavorite(country: Country) {
        viewModelScope.launch {
            repository.toggleFavorite(country)
            val detail = _detailUiState.value
            if (detail is DetailUiState.Success && detail.country.cca2 == country.cca2) {
                val nowFavorite = repository.isFavorite(country.cca2)
                _detailUiState.value = detail.copy(country = detail.country.copy(isFavorite = nowFavorite))
            }
        }
    }
}
