package com.example.pokedex.data

import androidx.compose.ui.graphics.Color

/**
 * One entry in a Pokemon's evolution chain, e.g. "Bulbasaur -> Ivysaur -> Venusaur"
 */
data class EvolutionStage(
    val name: String,
    val artworkUrl: String,
    val level: String? = null // e.g. "Lvl 16", null for the base stage
)

data class Stats(
    val hp: Int,
    val attack: Int,
    val defense: Int,
    val spAttack: Int,
    val spDefense: Int,
    val speed: Int
)

/**
 * Lightweight entry used by the list screen. Id and artwork are derived from
 * the list endpoint's url with no extra request, but types require one small
 * parallel fetch per Pokemon (see PokemonRepository) since the bare list
 * endpoint doesn't include them, and the Figma card design needs the type
 * colors for its gradient background.
 */
data class PokemonListEntry(
    val id: String,
    val name: String,
    val artworkUrl: String,
    val types: List<PokemonType> = emptyList()
)

/** Shared helper so both the list card and detail header build the same diagonal gradient. */
fun List<PokemonType>.asGradient(): List<Color> {
    val colors = map { it.color }
    return when {
        colors.isEmpty() -> listOf(Color(0xFF808080), Color(0xFF808080)) // fallback if types failed to load
        colors.size == 1 -> colors + colors
        else -> colors
    }
}

/** One row in the Moves tab table. */
data class MoveSummary(
    val name: String,
    val type: PokemonType,
    val power: Int?,
    val pp: Int?,
    val accuracy: Int?
)

/** An alternate form — Mega Evolution or Gigantamax — shown in the Evolution tab when it exists. */
data class SpecialForm(
    val displayName: String,
    val artworkUrl: String
)

/**
 * Core data model driving the detail screen. Mirrors the fields visible in
 * the Figma "Detailed view-Mobile" frame, now populated from PokeAPI instead
 * of hand-typed sample data.
 */
data class Pokemon(
    val id: String,               // e.g. "001"
    val name: String,             // e.g. "Bulbasaur"
    val subhead: String,          // e.g. "Genus" from the species endpoint
    val types: List<PokemonType>,
    val heightMeters: Double,
    val weightKg: Double,
    val abilities: String,
    val interestingFacts: List<String>,
    val stats: Stats,
    val evolutionChain: List<EvolutionStage>,
    val artworkUrl: String,
    val shinyArtworkUrl: String?,
    val moves: List<MoveSummary>,
    val megaEvolution: SpecialForm?,
    val gigantamax: SpecialForm?
)

/**
 * Pokemon elemental type. PokeAPI returns type names as raw strings (e.g.
 * "grass", "poison"), so this wraps that string with a display label and
 * color rather than being a fixed enum — it covers all 18 canonical types.
 */
data class PokemonType(val rawName: String) {
    val label: String
        get() = rawName.replaceFirstChar { it.uppercase() }

    val color: Color
        get() = colorMap[rawName] ?: Color(0xFF808080) // fallback gray for unknown/new types

    companion object {
        private val colorMap = mapOf(
            "normal" to Color(0xFFA8A878),
            "fire" to Color(0xFFFF5722),
            "water" to Color(0xFF2196F3),
            "electric" to Color(0xFFFFC107),
            "grass" to Color(0xFF4CAF50),
            "ice" to Color(0xFF80DEEA),
            "fighting" to Color(0xFFC03028),
            "poison" to Color(0xFF9C27B0),
            "ground" to Color(0xFFD4A25E),
            "flying" to Color(0xFF90A4E1),
            "psychic" to Color(0xFFF85888),
            "bug" to Color(0xFF8BC34A),
            "rock" to Color(0xFFB8A038),
            "ghost" to Color(0xFF705898),
            "dragon" to Color(0xFF673AB7),
            "dark" to Color(0xFF5D4037),
            "steel" to Color(0xFFB0BEC5),
            "fairy" to Color(0xFFEC407A)
        )
    }
}
