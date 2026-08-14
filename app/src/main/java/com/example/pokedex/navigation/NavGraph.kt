package com.example.pokedex.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.pokedex.ui.screens.detail.PokemonDetailScreen
import com.example.pokedex.ui.screens.list.PokemonListScreen
import com.example.pokedex.ui.screens.splash.SplashScreen

object Routes {
    const val SPLASH = "splash"
    const val LIST = "list"
    const val DETAIL = "detail/{pokemonId}"
    fun detail(pokemonId: String) = "detail/$pokemonId"
}

// Bulbasaur's official artwork, used as the splash screen's featured silhouette.
private const val SPLASH_ARTWORK_URL =
    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/1.png"

@Composable
fun PokedexNavGraph(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            SplashScreen(
                featuredArtworkUrl = SPLASH_ARTWORK_URL,
                onTap = {
                    navController.navigate(Routes.LIST) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.LIST) {
            PokemonListScreen(
                onPokemonClick = { pokemon ->
                    navController.navigate(Routes.detail(pokemon.id))
                }
            )
        }
        composable(Routes.DETAIL) { backStackEntry ->
            val pokemonId = backStackEntry.arguments?.getString("pokemonId") ?: "1"
            PokemonDetailScreen(
                pokemonId = pokemonId,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
