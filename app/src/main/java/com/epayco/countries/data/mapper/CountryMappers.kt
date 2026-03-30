package com.epayco.countries.data.mapper

import com.epayco.countries.data.local.FavoriteEntity
import com.epayco.countries.data.remote.CountryDto
import com.epayco.countries.domain.model.Country

fun CountryDto.toDomain(): Country {
    return Country(
        cca2 = cca2.orEmpty(),
        commonName = name?.common.orEmpty(),
        officialName = name?.official.orEmpty(),
        capital = capital?.firstOrNull().orEmpty(),
        population = population ?: 0L,
        region = region.orEmpty(),
        subregion = subregion.orEmpty(),
        languages = languages?.values?.joinToString(", ").orEmpty(),
        currencies = currencies?.values
            ?.mapNotNull { currency ->
                val n = currency.name.orEmpty()
                val s = currency.symbol.orEmpty()
                when {
                    n.isBlank() && s.isBlank() -> null
                    s.isBlank() -> n
                    n.isBlank() -> s
                    else -> "$n ($s)"
                }
            }
            ?.joinToString(", ")
            .orEmpty(),
        flagPng = flags?.png.orEmpty(),
        isFavorite = false
    )
}

fun FavoriteEntity.toDomain(): Country {
    return Country(
        cca2 = cca2,
        commonName = commonName,
        officialName = commonName,
        capital = "",
        population = 0L,
        region = "",
        subregion = "",
        languages = "",
        currencies = "",
        flagPng = flagPng,
        isFavorite = true
    )
}

fun Country.toFavoriteEntity(): FavoriteEntity {
    return FavoriteEntity(
        cca2 = cca2,
        commonName = commonName,
        flagPng = flagPng
    )
}
