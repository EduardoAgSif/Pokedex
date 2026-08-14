package com.example.pokedex.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PokemonListResponseDto(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<PokemonListItemDto>
)

data class PokemonListItemDto(
    val name: String,
    val url: String // e.g. "https://pokeapi.co/api/v2/pokemon/1/" — id is parsed out of this
)
