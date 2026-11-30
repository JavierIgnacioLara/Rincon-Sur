package com.example.proyectorinconsur.data.repository

import com.example.proyectorinconsur.data.remote.ApiService
import com.example.proyectorinconsur.data.remote.RegistroDto
import com.example.proyectorinconsur.data.remote.RegistroRequestDto
import com.example.proyectorinconsur.data.remote.sondear
import com.example.proyectorinconsur.model.Registro
import com.example.proyectorinconsur.utils.finDelDia
import com.example.proyectorinconsur.utils.inicioDelDia
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import retrofit2.HttpException

sealed class ResultadoRegistroPersona {
    data object Exito : ResultadoRegistroPersona()
    data object SinTurnoActivo : ResultadoRegistroPersona()
    data class Error(val mensaje: String) : ResultadoRegistroPersona()
}

internal fun RegistroDto.toDomain() = Registro(
    id = id,
    turnoId = turnoId,
    fechaHora = fechaHora,
    accesoEntradaId = accesoEntradaId,
    accesoSalidaId = accesoSalidaId,
    generoId = generoId,
    rangoEtarioId = rangoEtarioId,
    tipoRegistroId = tipoRegistroId,
    acompAdultos = acompAdultos,
    acompNinos = acompNinos
)

open class RegistroRepository(private val api: ApiService) {

    private val cambios = MutableStateFlow(0)
    private fun refrescar() = cambios.update { it + 1 }

    open fun contarPorTurno(turnoId: Long): Flow<Int> =
        observarPorTurno(turnoId).map { it.size }

    open fun observarPorTurno(turnoId: Long): Flow<List<Registro>> =
        cambios.sondear { api.listarRegistros(turnoId = turnoId).map { it.toDomain() } }

    open fun observarPorFecha(diaMs: Long): Flow<List<Registro>> =
        cambios.sondear {
            api.listarRegistros(desde = inicioDelDia(diaMs), hasta = finDelDia(diaMs))
                .map { it.toDomain() }
        }

    open suspend fun registrar(
        turnoId: Long,
        accesoEntradaId: Int,
        accesoSalidaId: Int,
        generoId: Int,
        rangoEtarioId: Int,
        tipoRegistroId: Int,
        acompAdultos: Int = 0,
        acompNinos: Int = 0
    ): ResultadoRegistroPersona =
        try {
            api.crearRegistro(
                RegistroRequestDto(
                    turnoId = turnoId,
                    fechaHora = System.currentTimeMillis(),
                    accesoEntradaId = accesoEntradaId,
                    accesoSalidaId = accesoSalidaId,
                    generoId = generoId,
                    rangoEtarioId = rangoEtarioId,
                    tipoRegistroId = tipoRegistroId,
                    acompAdultos = acompAdultos,
                    acompNinos = acompNinos
                )
            )
            refrescar()
            ResultadoRegistroPersona.Exito
        } catch (e: HttpException) {
            // 409 = turno cerrado, 404 = turno inexistente
            if (e.code() == 409 || e.code() == 404) ResultadoRegistroPersona.SinTurnoActivo
            else ResultadoRegistroPersona.Error("No se pudo guardar el registro. Inténtalo nuevamente.")
        } catch (e: IOException) {
            ResultadoRegistroPersona.Error(SIN_CONEXION)
        } catch (e: Exception) {
            ResultadoRegistroPersona.Error("No se pudo guardar el registro. Inténtalo nuevamente.")
        }

    // ---------- Edición y borrado del historial (solo ADMIN en la UI) ----------

    open suspend fun editar(registro: Registro): ResultadoOperacion =
        try {
            api.editarRegistro(
                registro.id,
                RegistroRequestDto(
                    turnoId = registro.turnoId,
                    fechaHora = registro.fechaHora,
                    accesoEntradaId = registro.accesoEntradaId,
                    accesoSalidaId = registro.accesoSalidaId,
                    generoId = registro.generoId,
                    rangoEtarioId = registro.rangoEtarioId,
                    tipoRegistroId = registro.tipoRegistroId,
                    acompAdultos = registro.acompAdultos,
                    acompNinos = registro.acompNinos
                )
            )
            refrescar()
            ResultadoOperacion.Exito
        } catch (e: HttpException) {
            ResultadoOperacion.Error(e.mensajeDelServidor("No se pudo guardar los cambios."))
        } catch (e: IOException) {
            ResultadoOperacion.Error(SIN_CONEXION)
        }

    open suspend fun eliminar(id: Long): ResultadoOperacion =
        try {
            api.eliminarRegistro(id)
            refrescar()
            ResultadoOperacion.Exito
        } catch (e: HttpException) {
            ResultadoOperacion.Error(e.mensajeDelServidor("No se pudo eliminar el registro."))
        } catch (e: IOException) {
            ResultadoOperacion.Error(SIN_CONEXION)
        }
}