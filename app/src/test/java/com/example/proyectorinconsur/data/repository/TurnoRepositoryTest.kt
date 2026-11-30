package com.example.proyectorinconsur.data.repository

import com.example.proyectorinconsur.data.remote.ApiService
import com.example.proyectorinconsur.data.remote.FotoRequestDto
import com.example.proyectorinconsur.data.remote.TurnoDto
import com.example.proyectorinconsur.data.remote.TurnoRequestDto
import io.kotest.core.spec.style.StringSpec          // KOTEST: estilo de escritura de los tests
import io.kotest.matchers.shouldBe                   // KOTEST: aserciones ("esto debe ser igual a...")
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.coEvery                              // MOCKK: define qué responde un objeto falso
import io.mockk.coVerify                             // MOCKK: comprueba que se llamó a un método
import io.mockk.mockk                                // MOCKK: crea el objeto falso
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

/**
 * Prueba unitaria de TurnoRepository (Javiera).
 *
 * Idea: probar SOLO el repositorio, sin servidor real ni emulador.
 *  - La API (Retrofit) se reemplaza por un objeto falso con MockK.
 *  - Le decimos qué responde el "servidor" (turno creado, error 409, sin conexión...).
 *  - Comprobamos con Kotest que el repositorio traduce esas respuestas al resultado correcto.
 *
class TurnoRepositoryTest : StringSpec({

    /** Crea el error que lanzaría Retrofit cuando el backend responde con un código HTTP (409, 400...). */
    fun httpError(code: Int, mensaje: String? = null): HttpException {
        val json = if (mensaje != null) """{"mensaje":"$mensaje"}""" else ""
        val cuerpo = json.toResponseBody("application/json".toMediaType())
        return HttpException(Response.error<Any>(code, cuerpo))
    }

    val turnoDto = TurnoDto(5, 1, 1_700_000_000_000L, null, "ACTIVO", "content://foto")

    "iniciarTurno devuelve Exito con los datos del turno creado" {
        val api = mockk<ApiService>()
        coEvery { api.abrirTurno(TurnoRequestDto(1, "content://foto")) } returns turnoDto

        val r = TurnoRepository(api).iniciarTurno(1, "content://foto")

        r.shouldBeInstanceOf<ResultadoTurno.Exito>()
        r.turno.id shouldBe 5
        r.turno.estado shouldBe "ACTIVO"
        r.turno.fotoUri shouldBe "content://foto"
    }

    "iniciarTurno con 409 devuelve YaHayTurnoActivo" {
        val api = mockk<ApiService>()
        coEvery { api.abrirTurno(any()) } throws httpError(409, "El usuario ya tiene un turno activo")

        TurnoRepository(api).iniciarTurno(1, null) shouldBe ResultadoTurno.YaHayTurnoActivo
    }

    "iniciarTurno con otro error del servidor devuelve su mensaje" {
        val api = mockk<ApiService>()
        coEvery { api.abrirTurno(any()) } throws httpError(400, "Datos inválidos")

        val r = TurnoRepository(api).iniciarTurno(1, null)

        r.shouldBeInstanceOf<ResultadoTurno.Error>()
        r.mensaje shouldBe "Datos inválidos"
    }

    "iniciarTurno sin conexión devuelve el mensaje de conexión" {
        val api = mockk<ApiService>()
        coEvery { api.abrirTurno(any()) } throws IOException("sin red")

        val r = TurnoRepository(api).iniciarTurno(1, null)

        r.shouldBeInstanceOf<ResultadoTurno.Error>()
        r.mensaje shouldBe SIN_CONEXION
    }

    "cerrarTurno devuelve true cuando el servidor responde bien" {
        val api = mockk<ApiService>()
        coEvery { api.cerrarTurno(5) } returns turnoDto.copy(estado = "CERRADO", horaFin = 1_700_000_100_000L)

        TurnoRepository(api).cerrarTurno(5) shouldBe true
    }

    "cerrarTurno devuelve false si falla" {
        val api = mockk<ApiService>()
        coEvery { api.cerrarTurno(any()) } throws IOException()

        TurnoRepository(api).cerrarTurno(5) shouldBe false
    }

    "actualizarFoto envía la ruta de la foto al servidor" {
        val api = mockk<ApiService>()
        coEvery { api.actualizarFoto(any(), any()) } returns turnoDto

        val ok = TurnoRepository(api).actualizarFoto(5, "content://nueva")

        ok shouldBe true
        coVerify { api.actualizarFoto(5, FotoRequestDto("content://nueva")) }
    }

    "actualizarFoto con null no llama al servidor" {
        val api = mockk<ApiService>()

        val ok = TurnoRepository(api).actualizarFoto(5, null)

        ok shouldBe true
        coVerify(exactly = 0) { api.actualizarFoto(any(), any()) }
    }
})