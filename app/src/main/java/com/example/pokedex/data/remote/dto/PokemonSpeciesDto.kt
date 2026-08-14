package com.example.pokedex.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PokemonSpeciesDto(
    val genera: List<GenusDto> = emptyList(),
    @SerializedName("flavor_text_entries") val flavorTextEntries: List<FlavorTextEntryDto> = emptyList(),
    @SerializedName("evolution_chain") val evolutionChain: EvolutionChainRefDto,
    val varieties: List<PokemonVarietyDto> = emptyList()
)

data class PokemonVarietyDto(
    @SerializedName("is_default") val isDefault: Boolean,
    val pokemon: NamedApiResourceDto
)

data class GenusDto(
    val genus: String,
    val language: NamedApiResourceDto
)

data class FlavorTextEntryDto(
    @SerializedName("flavor_text") val flavorText: String,
    val language: NamedApiResourceDto
)

data class EvolutionChainRefDto(
    val url: String // e.g. "https://pokeapi.co/api/v2/evolution-chain/1/"
)
