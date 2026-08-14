package com.example.pokedex.data

import com.example.pokedex.data.remote.NetworkModule
import com.example.pokedex.data.remote.PokeApiService
import com.example.pokedex.data.remote.dto.EvolutionNodeDto
import com.example.pokedex.data.remote.dto.PokemonSpeciesDto
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.concurrent.ConcurrentHashMap

class PokemonRepository(
    private val api: PokeApiService = NetworkModule.pokeApiService
) {
    // Stable in-memory cache
    private val detailCache = ConcurrentHashMap<String, Pokemon>()

    fun getPokemonList(limit: Int = 151, offset: Int = 0): Flow<List<PokemonListEntry>> = flow {
        val response = api.getPokemonList(limit = limit, offset = offset)
        var currentList = response.results.map { item ->
            val id = idFromUrl(item.url)
            PokemonListEntry(
                id = id,
                name = item.name.replaceFirstChar { it.uppercase() },
                artworkUrl = artworkUrl(id),
                types = detailCache[id]?.types ?: emptyList()
            )
        }.sortedBy { it.id.toIntOrNull() ?: Int.MAX_VALUE }

        emit(currentList)

        // Fetch types for items that don't have them in cache
        val missingIds = currentList.filter { it.types.isEmpty() }.map { it.id }
        
        // Process in chunks to avoid overwhelming the network/CPU
        missingIds.chunked(15).forEach { chunk ->
            coroutineScope {
                val results = chunk.map { id ->
                    async {
                        try {
                            val types = api.getPokemonDetail(id).types
                                .sortedBy { it.slot }
                                .map { PokemonType(it.type.name) }
                            id to types
                        } catch (e: Exception) {
                            id to emptyList<PokemonType>()
                        }
                    }
                }.awaitAll()

                results.forEach { (id, types) ->
                    currentList = currentList.map { 
                        if (it.id == id) it.copy(types = types) else it 
                    }
                }
            }
            emit(currentList)
        }
    }

    suspend fun getPokemonDetail(idOrName: String): Pokemon = coroutineScope {
        detailCache[idOrName]?.let { return@coroutineScope it }

        // Fetch primary data in parallel
        val detailDeferred = async { api.getPokemonDetail(idOrName) }
        val speciesDeferred = async { api.getPokemonSpecies(idOrName) }
        val detail = detailDeferred.await()
        val species = speciesDeferred.await()

        // Fetch sub-resources in parallel
        val evolutionChainDeferred = async {
            try {
                val chainDto = api.getEvolutionChain(species.evolutionChain.url)
                flattenEvolutionChain(chainDto.chain)
            } catch (e: Exception) {
                emptyList()
            }
        }

        val megaVariety = species.varieties.firstOrNull { it.pokemon.name.contains("-mega") }
        val gmaxVariety = species.varieties.firstOrNull { it.pokemon.name.contains("-gmax") }
        val megaDeferred = megaVariety?.let { v -> async { runCatching { api.getPokemonDetail(v.pokemon.name) }.getOrNull() } }
        val gmaxDeferred = gmaxVariety?.let { v -> async { runCatching { api.getPokemonDetail(v.pokemon.name) }.getOrNull() } }

        val levelUpMoves = detail.moves
            .mapNotNull { entry ->
                val levelDetail = entry.versionGroupDetails.firstOrNull { it.moveLearnMethod.name == "level-up" }
                if (levelDetail != null) entry.move.name to levelDetail.levelLearnedAt else null
            }
            .distinctBy { it.first }
            .sortedBy { it.second }
            .take(8)
            
        val movesDeferred = levelUpMoves.map { (moveName, _) ->
            async { runCatching { api.getMoveDetail(moveName) }.getOrNull() }
        }

        val pokemon = Pokemon(
            id = detail.id.toString().padStart(3, '0'),
            name = detail.name.replaceFirstChar { it.uppercase() },
            subhead = species.genera.firstOrNull { it.language.name == "es" }?.genus 
                ?: species.genera.firstOrNull { it.language.name == "en" }?.genus ?: "",
            types = detail.types.sortedBy { it.slot }.map { PokemonType(it.type.name) },
            heightMeters = detail.height / 10.0,
            weightKg = detail.weight / 10.0,
            abilities = detail.abilities.joinToString(", ") {
                it.ability.name.replaceFirstChar { c -> c.uppercase() }
            },
            interestingFacts = distinctFacts(species),
            stats = Stats(
                hp = detail.stats.find { it.stat.name == "hp" }?.baseStat ?: 0,
                attack = detail.stats.find { it.stat.name == "attack" }?.baseStat ?: 0,
                defense = detail.stats.find { it.stat.name == "defense" }?.baseStat ?: 0,
                spAttack = detail.stats.find { it.stat.name == "special-attack" }?.baseStat ?: 0,
                spDefense = detail.stats.find { it.stat.name == "special-defense" }?.baseStat ?: 0,
                speed = detail.stats.find { it.stat.name == "speed" }?.baseStat ?: 0
            ),
            evolutionChain = evolutionChainDeferred.await(),
            artworkUrl = detail.sprites.other?.officialArtwork?.frontDefault ?: artworkUrl(detail.id.toString()),
            shinyArtworkUrl = detail.sprites.other?.officialArtwork?.frontShiny,
            moves = movesDeferred.awaitAll().filterNotNull().map { m ->
                MoveSummary(
                    name = m.name.replace("-", " ").replaceFirstChar { it.uppercase() },
                    type = PokemonType(m.type.name),
                    power = m.power,
                    pp = m.pp,
                    accuracy = m.accuracy
                )
            },
            megaEvolution = megaDeferred?.await()?.let {
                SpecialForm(
                    displayName = "Mega " + detail.name.replaceFirstChar { it.uppercase() },
                    artworkUrl = it.sprites.other?.officialArtwork?.frontDefault ?: ""
                )
            },
            gigantamax = gmaxDeferred?.await()?.let {
                SpecialForm(
                    displayName = "Gigantamax " + detail.name.replaceFirstChar { it.uppercase() },
                    artworkUrl = it.sprites.other?.officialArtwork?.frontDefault ?: ""
                )
            }
        )
        
        detailCache[idOrName] = pokemon
        pokemon
    }

    private fun distinctFacts(species: PokemonSpeciesDto): List<String> {
        return species.flavorTextEntries
            .filter { it.language.name == "es" || it.language.name == "en" }
            .map { it.flavorText.replace("\n", " ").replace("\u000c", " ").replace(Regex("\\s+"), " ").trim() }
            .distinct()
            .take(3)
    }

    private fun flattenEvolutionChain(node: EvolutionNodeDto): List<EvolutionStage> {
        val stages = mutableListOf<EvolutionStage>()
        var current: EvolutionNodeDto? = node
        var isFirst = true
        while (current != null) {
            val level = current.evolutionDetails.firstOrNull()?.minLevel
            val speciesId = idFromUrl(current.species.url)
            stages.add(
                EvolutionStage(
                    name = current.species.name.replaceFirstChar { it.uppercase() },
                    artworkUrl = artworkUrl(speciesId),
                    level = if (isFirst) null else level?.let { "Lvl $it" }
                )
            )
            isFirst = false
            current = current.evolvesTo.firstOrNull()
        }
        return stages
    }

    private fun idFromUrl(url: String): String = url.trimEnd('/').substringAfterLast('/')
    private fun artworkUrl(id: String): String = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png"
}
