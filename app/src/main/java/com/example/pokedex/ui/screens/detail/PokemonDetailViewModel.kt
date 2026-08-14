package com.example.pokedex.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokedex.data.Pokemon
import com.example.pokedex.data.PokemonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface PokemonDetailUiState {
    data object Loading : PokemonDetailUiState
    data class Success(val pokemon: Pokemon) : PokemonDetailUiState
    data class Error(val message: String) : PokemonDetailUiState
}

class PokemonDetailViewModel(
    private val repository: PokemonRepository = PokemonRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<PokemonDetailUiState>(PokemonDetailUiState.Loading)
    val uiState: StateFlow<PokemonDetailUiState> = _uiState.asStateFlow()

    private var loadedId: String? = null

    fun loadPokemon(idOrName: String) {
        if (loadedId == idOrName) return // avoid re-fetching on recomposition
        loadedId = idOrName
        viewModelScope.launch {
            _uiState.value = PokemonDetailUiState.Loading
            _uiState.value = try {
                val pokemon = repository.getPokemonDetail(idOrName)
                PokemonDetailUiState.Success(pokemon)
            } catch (e: Exception) {
                loadedId = null // Allow retry
                PokemonDetailUiState.Error(e.message ?: "No se pudo cargar este Pokemon")
            }
        }
    }
}
