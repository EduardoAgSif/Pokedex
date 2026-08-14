package com.example.pokedex.data.remote

import com.example.pokedex.data.remote.dto.EvolutionChainDto
import com.example.pokedex.data.remote.dto.MoveDetailDto
import com.example.pokedex.data.remote.dto.PokemonDetailDto
import com.example.pokedex.data.remote.dto.PokemonListResponseDto
import com.example.pokedex.data.remote.dto.PokemonSpeciesDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Url

interface PokeApiService {

    @GET("pokemon")
    suspend fun getPokemonList(
        @Query("limit") limit: Int = 151,
        @Query("offset") offset: Int = 0
    ): PokemonListResponseDto

    @GET("pokemon/{idOrName}")
    suspend fun getPokemonDetail(@Path("idOrName") idOrName: String): PokemonDetailDto

    @GET("pokemon-species/{idOrName}")
    suspend fun getPokemonSpecies(@Path("idOrName") idOrName: String): PokemonSpeciesDto

    @GET("move/{name}")
    suspend fun getMoveDetail(@Path("name") name: String): MoveDetailDto

    // Species response gives a full URL for the evolution chain, so this
    // hits that URL directly rather than building a path.
    @GET
    suspend fun getEvolutionChain(@Url url: String): EvolutionChainDto
}
