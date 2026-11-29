package com.example.proyectorinconsur.model

data class OperadoresUIState(
    val usuarios: List<Usuario> = emptyList(),
    val cargando: Boolean = false,
    val mensaje: String? = null
)
