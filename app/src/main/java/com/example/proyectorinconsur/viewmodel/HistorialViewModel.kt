package com.example.proyectorinconsur.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectorinconsur.data.repository.RegistroRepository
import com.example.proyectorinconsur.data.repository.ResultadoOperacion
import com.example.proyectorinconsur.data.session.FiltroHistorial
import com.example.proyectorinconsur.data.session.SessionManager
import com.example.proyectorinconsur.model.HistorialUIState
import com.example.proyectorinconsur.model.Registro
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class HistorialViewModel(
    private val filtro: FiltroHistorial,
    private val registros: RegistroRepository,
    sesion: SessionManager
) : ViewModel() {

    val estado: StateFlow<HistorialUIState> = combine(filtro.fecha, filtro.acceso) { fecha, acceso -> fecha to acceso }
        .flatMapLatest { (fecha, acceso) ->
            registros.observarPorFecha(fecha).map { lista -> HistorialUIState(fecha, acceso, lista) }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            HistorialUIState(filtro.fecha.value, filtro.acceso.value)
        )

    /** Solo el administrador ve los botones Editar / Eliminar. */
    val esAdmin: StateFlow<Boolean> = sesion.esAdmin

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje

    fun seleccionarFecha(inicioDelDiaLocal: Long) { filtro.fecha.value = inicioDelDiaLocal }
    fun seleccionarAcceso(accesoId: Int) { filtro.acceso.value = accesoId }

    fun editar(registro: Registro) {
        viewModelScope.launch {
            _mensaje.value = when (val r = registros.editar(registro)) {
                ResultadoOperacion.Exito -> "Registro actualizado"
                is ResultadoOperacion.Error -> r.mensaje
            }
        }
    }

    fun eliminar(id: Long) {
        viewModelScope.launch {
            _mensaje.value = when (val r = registros.eliminar(id)) {
                ResultadoOperacion.Exito -> "Registro eliminado"
                is ResultadoOperacion.Error -> r.mensaje
            }
        }
    }

    fun consumirMensaje() { _mensaje.value = null }
}