package com.example.proyectorinconsur.data.repository

import com.example.proyectorinconsur.data.remote.ApiService
import com.example.proyectorinconsur.data.remote.TurnoDto
import io.kotest.core.spec.style.StringSpec          // KOTEST: estilo de escritura de los tests
import io.kotest.matchers.shouldBe                   // KOTEST: aserciones ("esto debe ser igual a...")
import io.mockk.coEvery                              // MOCKK: define qué responde un objeto falso
import io.mockk.mockk                                // MOCKK: crea el objeto falso

/**
 * Prueba unitaria de TurnoRepository.cerrarTurno() (Javiera).
 * Comprueba que, si el servidor responde bien, cerrarTurno devuelve true.
 * La API (Retrofit) es un objeto falso (MockK): no se usa servidor ni emulador.
 */
class TurnoRepositoryTest : StringSpec({

    "cerrarTurno devuelve true cuando el servidor responde bien" {
        // ARRANGE: API falsa que responde con un turno cerrado
        val api = mockk<ApiService>()
        val turnoCerrado = TurnoDto(5, 1, 1_700_000_000_000L, 1_700_000_100_000L, "CERRADO", null)
        coEvery { api.cerrarTurno(5) } returns turnoCerrado

        // ACT: llamamos a la función real del repositorio
        val resultado = TurnoRepository(api).cerrarTurno(5)

        // ASSERT: el repositorio informa que salió bien
        resultado shouldBe true
    }
})