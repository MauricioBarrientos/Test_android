package com.epayco.countries.domain.repository

import com.epayco.countries.domain.model.Country
import kotlinx.coroutines.flow.Flow

interface CountryRepository {
    suspend fun getAllCountries(): Result<List<Country>>
    suspend fun searchCountries(name: String): Result<List<Country>>
    suspend fun getCountryByCca2(cca2: String): Result<Country>
    fun getFavoriteIds(): Flow<Set<String>>
    fun getAllFavorites(): Flow<List<Country>>
    suspend fun toggleFavorite(country: Country): Result<Boolean>
    suspend fun isFavorite(cca2: String): Boolean
}
