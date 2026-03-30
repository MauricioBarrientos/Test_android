package com.epayco.countries

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.epayco.countries.presentation.countries.CountriesViewModel
import com.epayco.countries.presentation.navigation.CountriesNavGraph
import com.epayco.countries.presentation.theme.CountriesAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { CountriesAppRoot() }
    }
}

@Composable
private fun CountriesAppRoot() {
    val systemDarkTheme = isSystemInDarkTheme()
    var isDarkTheme by rememberSaveable { mutableStateOf(systemDarkTheme) }

    CountriesAppTheme(
        darkTheme = isDarkTheme,
        dynamicColor = false
    ) {
        val viewModel: CountriesViewModel = hiltViewModel()
        CountriesNavGraph(
            viewModel = viewModel,
            isDarkTheme = isDarkTheme,
            onToggleTheme = { isDarkTheme = !isDarkTheme }
        )
    }
}
