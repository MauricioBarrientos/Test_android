package com.epayco.countries.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.epayco.countries.presentation.countries.CountriesScreen
import com.epayco.countries.presentation.countries.CountriesViewModel
import com.epayco.countries.presentation.detail.DetailScreen

@Composable
fun CountriesNavGraph(
    viewModel: CountriesViewModel,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.COUNTRIES) {
        composable(route = Routes.COUNTRIES) {
            CountriesScreen(
                viewModel = viewModel,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onCountryClick = { country -> navController.navigate(Routes.detail(country.cca2)) }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("cca2") { type = NavType.StringType })
        ) { backStackEntry ->
            val cca2 = backStackEntry.arguments?.getString("cca2").orEmpty()
            DetailScreen(
                cca2 = cca2,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
