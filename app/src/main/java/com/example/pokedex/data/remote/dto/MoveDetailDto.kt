package com.example.pokedex.data.remote.dto

data class MoveDetailDto(
    val name: String,
    val power: Int? = null,
    val pp: Int? = null,
    val accuracy: Int? = null,
    val type: NamedApiResourceDto
)
