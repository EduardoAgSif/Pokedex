package com.example.pokedex.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PokemonDetailDto(
    val id: Int,
    val name: String,
    val height: Int, // decimeters
    val weight: Int, // hectograms
    val types: List<PokemonTypeSlotDto> = emptyList(),
    val stats: List<PokemonStatSlotDto> = emptyList(),
    val abilities: List<PokemonAbilitySlotDto> = emptyList(),
    val sprites: PokemonSpritesDto,
    val species: NamedApiResourceDto,
    val moves: List<PokemonMoveEntryDto> = emptyList()
)

data class PokemonTypeSlotDto(
    val slot: Int,
    val type: NamedApiResourceDto
)

data class PokemonStatSlotDto(
    @SerializedName("base_stat") val baseStat: Int,
    val stat: NamedApiResourceDto
)

data class PokemonAbilitySlotDto(
    val ability: NamedApiResourceDto,
    @SerializedName("is_hidden") val isHidden: Boolean
)

data class PokemonSpritesDto(
    val other: PokemonOtherSpritesDto? = null
)

data class PokemonOtherSpritesDto(
    @SerializedName("official-artwork") val officialArtwork: OfficialArtworkDto? = null
)

data class OfficialArtworkDto(
    @SerializedName("front_default") val frontDefault: String? = null,
    @SerializedName("front_shiny") val frontShiny: String? = null
)

data class PokemonMoveEntryDto(
    val move: NamedApiResourceDto,
    @SerializedName("version_group_details") val versionGroupDetails: List<MoveVersionGroupDetailDto> = emptyList()
)

data class MoveVersionGroupDetailDto(
    @SerializedName("level_learned_at") val levelLearnedAt: Int,
    @SerializedName("move_learn_method") val moveLearnMethod: NamedApiResourceDto
)

/** Shared shape used all over PokeAPI for {"name": ..., "url": ...} references. */
data class NamedApiResourceDto(
    val name: String,
    val url: String
)
