package com.example.proyectorinconsur.model

data class LoginUIState (
    val correo: String = "",
    val clave: String = "",
    val recordar: Boolean = false,
    val errores: LoginErrores = LoginErrores(),
    val isSubmitting: Boolean = false,
    val errorMsg: String? = null,
    val inicioExitoso: Boolean = false,

    val puedeCrearCuenta: Boolean = false
)
