package com.example.proyectorinconsur.data.repository

import com.example.proyectorinconsur.data.remote.ApiService
import com.example.proyectorinconsur.data.remote.TurnoDto
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk


class TurnoRepositoryTest : StringSpec({

    "cerrarTurno devuelve true cuando el servidor responde bien" {

        val api = mockk<ApiService>()
        val turnoCerrado = TurnoDto(5, 1, 1_700_000_000_000L, 1_700_000_100_000L, "CERRADO", null)
        coEvery { api.cerrarTurno(5) } returns turnoCerrado


        val resultado = TurnoRepository(api).cerrarTurno(5)


        resultado shouldBe true
    }
})