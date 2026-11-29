package com.example.proyectorinconsur.data.remote

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow


@OptIn(ExperimentalCoroutinesApi::class)
internal fun <T> Flow<Int>.sondear(
    intervaloMs: Long = 5_000,
    obtener: suspend () -> T
): Flow<T> = flatMapLatest {
    flow {
        while (true) {
            val resultado = try {
                Result.success(obtener())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
            resultado.onSuccess { emit(it) }
            delay(intervaloMs)
        }
    }
}
