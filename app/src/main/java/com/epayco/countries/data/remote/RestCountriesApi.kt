package com.epayco.countries.data.remote

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RestCountriesApi {
    @GET("v3.1/all")
    suspend fun getAllCountries(
        @Query("fields") fields: String = COUNTRY_FIELDS
    ): Response<List<CountryDto>>

    @GET("v3.1/name/{name}")
    suspend fun searchCountries(
        @Path("name") name: String,
        @Query("fullText") fullText: Boolean = false,
        @Query("fields") fields: String = COUNTRY_FIELDS
    ): Response<List<CountryDto>>

    @GET("v3.1/alpha/{code}")
    suspend fun getCountryByCode(
        @Path("code") code: String,
        @Query("fields") fields: String = COUNTRY_FIELDS
    ): Response<CountryDto>

    companion object {
        const val COUNTRY_FIELDS = "name,flags,cca2,capital,population,region,subregion,languages,currencies"
    }
}
