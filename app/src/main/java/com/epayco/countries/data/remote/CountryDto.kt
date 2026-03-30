package com.epayco.countries.data.remote

data class CountryDto(
    val name: NameDto?,
    val flags: FlagsDto?,
    val cca2: String?,
    val capital: List<String>?,
    val population: Long?,
    val region: String?,
    val subregion: String?,
    val languages: Map<String, String>?,
    val currencies: Map<String, CurrencyDto>?
)

data class NameDto(
    val common: String?,
    val official: String?
)

data class FlagsDto(
    val png: String?,
    val svg: String?
)

data class CurrencyDto(
    val name: String?,
    val symbol: String?
)
