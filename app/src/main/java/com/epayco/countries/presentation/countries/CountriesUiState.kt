package com.epayco.countries.presentation.countries

import com.epayco.countries.domain.model.Country

sealed interface CountriesUiState {
    data object Loading : CountriesUiState
    data class Success(val countries: List<Country>) : CountriesUiState
    data class Error(val message: String) : CountriesUiState
}

sealed interface DetailUiState {
    data object Idle : DetailUiState
    data object Loading : DetailUiState
    data class Success(val country: Country) : DetailUiState
    data class Error(val message: String) : DetailUiState
}
