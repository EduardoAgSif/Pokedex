package com.example.pokedex.data.remote.dto

import com.google.gson.annotations.SerializedName

data class EvolutionChainDto(
    val chain: EvolutionNodeDto
)

data class EvolutionNodeDto(
    val species: NamedApiResourceDto,
    @SerializedName("evolution_details") val evolutionDetails: List<EvolutionDetailDto> = emptyList(),
    @SerializedName("evolves_to") val evolvesTo: List<EvolutionNodeDto> = emptyList()
)

data class EvolutionDetailDto(
    @SerializedName("min_level") val minLevel: Int? = null
)
