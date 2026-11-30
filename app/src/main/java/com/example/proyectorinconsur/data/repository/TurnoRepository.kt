package com.example.proyectorinconsur.data.repository

import com.example.proyectorinconsur.data.remote.ApiService
import com.example.proyectorinconsur.data.remote.FotoRequestDto
import com.example.proyectorinconsur.data.remote.TurnoDto
import com.example.proyectorinconsur.data.remote.TurnoRequestDto
import com.example.proyectorinconsur.data.remote.sondear
import com.example.proyectorinconsur.model.Turno
import com.example.proyectorinconsur.utils.inicioDelDia
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import retrofit2.HttpException

sealed class ResultadoTurno {
    data class Exito(val turno: Turno) : ResultadoTurno()
    data object YaHayTurnoActivo : ResultadoTurno()
    data class Error(val mensaje: String) : ResultadoTurno()
}

internal fun TurnoDto.toDomain() = Turno(
    id = id,
    usuarioId = usuarioId,
    fecha = inicioDelDia(horaInicio),
    horaInicio = horaInicio,
    horaFin = horaFin,
    estado = estado,
    fotoUri = foto
)

open class TurnoRepository(private val api: ApiService) {

    /** Sube cada vez que este repositorio modifica algo, para refrescar las pantallas. */
    private val cambios = MutableStateFlow(0)
    private fun refrescar() = cambios.update { it + 1 }

    open fun observarActivo(usuarioId: Long): Flow<Turno?> =
        cambios.sondear { api.turnoActivo(usuarioId)?.toDomain() }

    open suspend fun iniciarTurno(usuarioId: Long, foto: String?): ResultadoTurno =
        try {
            val turno = api.abrirTurno(TurnoRequestDto(usuarioId, foto)).toDomain()
            refrescar()
            ResultadoTurno.Exito(turno)
        } catch (e: HttpException) {
            if (e.code() == 409) ResultadoTurno.YaHayTurnoActivo
            else ResultadoTurno.Error(e.mensajeDelServidor("No se pudo iniciar el turno. Inténtalo nuevamente."))
        } catch (e: IOException) {
            ResultadoTurno.Error(SIN_CONEXION)
        } catch (e: Exception) {
            ResultadoTurno.Error("No se pudo iniciar el turno. Inténtalo nuevamente.")
        }

    open suspend fun cerrarTurno(turnoId: Long): Boolean =
        try {
            api.cerrarTurno(turnoId)
            refrescar()
            true
        } catch (e: Exception) {
            false
        }

    open suspend fun actualizarFoto(turnoId: Long, uri: String?): Boolean =
        try {
            // El backend solo acepta una ruta no vacía; si la foto se quita (uri == null)
            // no se envía nada y la foto anterior queda registrada en el servidor.
            if (uri != null) api.actualizarFoto(turnoId, FotoRequestDto(uri))
            refrescar()
            true
        } catch (e: Exception) {
            false
        }
}