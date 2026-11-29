package com.example.proyectorinconsur.model

data class LoginUIState (
    val correo: String = "",
    val clave: String = "",
    val recordar: Boolean = false,
    val errores: LoginErrores = LoginErrores(),
    val isSubmitting: Boolean = false,
    val errorMsg: String? = null,
    val inicioExitoso: Boolean = false,
    /** True solo cuando todavía no hay usuarios en el sistema (primer arranque). */
    val puedeCrearCuenta: Boolean = false
)
