package com.epayco.countries.data.repository

import com.epayco.countries.data.local.CountryDao
import com.epayco.countries.data.mapper.toDomain
import com.epayco.countries.data.mapper.toFavoriteEntity
import com.epayco.countries.data.remote.RestCountriesApi
import com.epayco.countries.domain.model.Country
import com.epayco.countries.domain.repository.CountryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import javax.inject.Inject

class CountryRepositoryImpl @Inject constructor(
    private val api: RestCountriesApi,
    private val dao: CountryDao
) : CountryRepository {

    override suspend fun getAllCountries(): Result<List<Country>> = runCatching {
        val response = api.getAllCountries()
        if (!response.isSuccessful) throw HttpException(response)
        response.body().orEmpty().map { it.toDomain() }.sortedBy { it.commonName }
    }

    override suspend fun searchCountries(name: String): Result<List<Country>> = runCatching {
        val response = api.searchCountries(name = name)
        when {
            response.code() == 404 -> emptyList()
            !response.isSuccessful -> throw HttpException(response)
            else -> response.body().orEmpty().map { it.toDomain() }.sortedBy { it.commonName }
        }
    }

    override suspend fun getCountryByCca2(cca2: String): Result<Country> = runCatching {
        val response = api.getCountryByCode(code = cca2)
        if (!response.isSuccessful) throw HttpException(response)
        response.body()?.toDomain() ?: throw IllegalStateException("Pais no encontrado")
    }

    override fun getFavoriteIds(): Flow<Set<String>> = dao.getFavoriteIds().map { it.toSet() }

    override fun getAllFavorites(): Flow<List<Country>> = dao.getAllFavorites().map { list ->
        list.map { it.toDomain() }
    }

    override suspend fun toggleFavorite(country: Country): Result<Boolean> = runCatching {
        val favorite = dao.isFavorite(country.cca2)
        if (favorite) {
            dao.deleteFavorite(country.cca2)
            false
        } else {
            dao.insertFavorite(country.toFavoriteEntity())
            true
        }
    }

    override suspend fun isFavorite(cca2: String): Boolean = dao.isFavorite(cca2)
}
