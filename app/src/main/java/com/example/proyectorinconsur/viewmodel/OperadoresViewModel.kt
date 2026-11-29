package com.example.proyectorinconsur.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectorinconsur.data.repository.ResultadoOperacion
import com.example.proyectorinconsur.data.repository.ResultadoRegistro
import com.example.proyectorinconsur.data.repository.UsuarioRepository
import com.example.proyectorinconsur.data.session.SessionManager
import com.example.proyectorinconsur.model.OperadoresUIState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class OperadoresViewModel(
    private val repositorio: UsuarioRepository,
    sesion: SessionManager
) : ViewModel() {

    private val _estado = MutableStateFlow(OperadoresUIState())
    val estado: StateFlow<OperadoresUIState> = _estado

    val usuarioActualId: StateFlow<Long?> = sesion.usuarioId

    init { cargar() }

    fun cargar() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true) }
            val lista = repositorio.listar()
            _estado.update {
                it.copy(
                    usuarios = lista,
                    cargando = false,
                    mensaje = if (lista.isEmpty()) "No se pudo cargar la lista. Revisa la conexión." else it.mensaje
                )
            }
        }
    }

    fun crear(nombre: String, correo: String, clave: String, rol: String) {
        viewModelScope.launch {
            val mensaje = when (val r = repositorio.crearConRol(nombre, correo, clave, rol)) {
                is ResultadoRegistro.Exito -> "Usuario creado"
                ResultadoRegistro.CorreoDuplicado -> "Ya existe un usuario con ese correo"
                is ResultadoRegistro.Error -> r.mensaje
            }
            _estado.update { it.copy(mensaje = mensaje) }
            cargar()
        }
    }

    fun editar(id: Long, nombre: String, correo: String, clave: String?, rol: String) {
        viewModelScope.launch {
            val mensaje = when (val r = repositorio.editar(id, nombre, correo, clave, rol)) {
                ResultadoOperacion.Exito -> "Usuario actualizado"
                is ResultadoOperacion.Error -> r.mensaje
            }
            _estado.update { it.copy(mensaje = mensaje) }
            cargar()
        }
    }

    fun eliminar(id: Long) {
        viewModelScope.launch {
            val mensaje = when (val r = repositorio.eliminar(id)) {
                ResultadoOperacion.Exito -> "Usuario eliminado"
                is ResultadoOperacion.Error -> r.mensaje
            }
            _estado.update { it.copy(mensaje = mensaje) }
            cargar()
        }
    }

    fun consumirMensaje() = _estado.update { it.copy(mensaje = null) }
}
