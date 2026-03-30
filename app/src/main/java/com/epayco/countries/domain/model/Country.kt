package com.epayco.countries.domain.model

data class Country(
    val cca2: String,
    val commonName: String,
    val officialName: String,
    val capital: String,
    val population: Long,
    val region: String,
    val subregion: String,
    val languages: String,
    val currencies: String,
    val flagPng: String,
    val isFavorite: Boolean = false
)
