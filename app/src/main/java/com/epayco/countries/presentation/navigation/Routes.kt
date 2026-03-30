package com.epayco.countries.presentation.navigation

object Routes {
    const val COUNTRIES = "countries"
    const val DETAIL = "detail/{cca2}"

    fun detail(cca2: String): String = "detail/$cca2"
}
