package com.example.pokedex.ui.screens.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokedex.data.PokemonListEntry
import com.example.pokedex.data.PokemonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface PokemonListUiState {
    data object Loading : PokemonListUiState
    data class Success(val pokemon: List<PokemonListEntry>) : PokemonListUiState
    data class Error(val message: String) : PokemonListUiState
}

class PokemonListViewModel(
    private val repository: PokemonRepository = PokemonRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<PokemonListUiState>(PokemonListUiState.Loading)
    val uiState: StateFlow<PokemonListUiState> = _uiState.asStateFlow()

    init {
        loadPokemon()
    }

    fun loadPokemon() {
        viewModelScope.launch {
            _uiState.value = PokemonListUiState.Loading
            try {
                repository.getPokemonList(151).collect { pokemonList ->
                    _uiState.value = PokemonListUiState.Success(pokemonList)
                }
            } catch (e: Exception) {
                _uiState.value = PokemonListUiState.Error(e.message ?: "No se pudo cargar la lista de Pokemon")
            }
        }
    }
}
