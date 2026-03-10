package com.aa.android.pokedex.model


sealed class UiState<T> {
    class Loading<T>: UiState<T>()
    class Error<T>(val error: Throwable): UiState<T>()
    class Ready<T>(val data: T): UiState<T>()
}
