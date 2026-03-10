package com.aa.android.pokedex.viewmodel

import android.util.Log
import androidx.lifecycle.*
import com.aa.android.pokedex.api.entity.PokemonDTO
import com.aa.android.pokedex.model.UiState
import com.aa.android.pokedex.repository.PokemonRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val repository: PokemonRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val pokemonName: String = savedStateHandle.get<String>("pokemonName")
        ?: throw IllegalArgumentException("pokemonName is required")

    val pokemonDetail: LiveData<UiState<PokemonDTO>> = liveData(Dispatchers.IO) {
        emit(UiState.Loading())
        try {
            val pokemon = repository.getPokemon(pokemonName)
            emit(UiState.Ready(pokemon))
        } catch (e: Exception) {
            Log.e(this@DetailViewModel::class.simpleName, e.message, e)
            emit(UiState.Error(e))
        }
    }
}
