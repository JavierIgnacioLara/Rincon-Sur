package com.example.proyectorinconsur.data.database

import com.example.proyectorinconsur.data.remote.RetrofitClient
import android.content.Context
import com.example.proyectorinconsur.data.session.UserPreferences
import com.example.proyectorinconsur.data.repository.RegistroRepository
import com.example.proyectorinconsur.data.repository.TurnoRepository
import com.example.proyectorinconsur.data.repository.UsuarioRepository
import com.example.proyectorinconsur.data.session.FiltroHistorial
import com.example.proyectorinconsur.data.session.SessionManager
import com.example.proyectorinconsur.model.Turno
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

class AppContainer private constructor(context: Context) {

    private val preferencias = UserPreferences(context.applicationContext)

    val usuarioRepository = UsuarioRepository(RetrofitClient.api)
    val turnoRepository = TurnoRepository(RetrofitClient.api)
    val registroRepository = RegistroRepository(RetrofitClient.api)
    val sesion = SessionManager(preferencias, usuarioRepository)
    val filtroHistorial = FiltroHistorial()


    @OptIn(ExperimentalCoroutinesApi::class)
    val turnoActivo: Flow<Turno?> = sesion.usuarioId.flatMapLatest { id ->
        if (id == null) flowOf(null) else turnoRepository.observarActivo(id)
    }

    companion object {
        @Volatile private var instancia: AppContainer? = null

        fun obtener(context: Context): AppContainer =
            instancia ?: synchronized(this) {
                instancia ?: AppContainer(context.applicationContext).also { instancia = it }
            }
    }
}