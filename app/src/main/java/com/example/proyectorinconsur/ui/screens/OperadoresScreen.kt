package com.example.proyectorinconsur.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.proyectorinconsur.model.ROL_ADMIN
import com.example.proyectorinconsur.model.ROL_OPERADOR
import com.example.proyectorinconsur.model.Usuario
import com.example.proyectorinconsur.validation.validateEmail
import com.example.proyectorinconsur.viewmodel.OperadoresViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OperadoresScreen(
    viewModel: OperadoresViewModel,
    onVolver: () -> Unit
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val usuarioActualId by viewModel.usuarioActualId.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var mostrarFormulario by remember { mutableStateOf(false) }
    var usuarioAEditar by remember { mutableStateOf<Usuario?>(null) }
    var usuarioAEliminar by remember { mutableStateOf<Usuario?>(null) }

    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumirMensaje()
        }
    }

    if (mostrarFormulario) {
        DialogoUsuario(
            inicial = usuarioAEditar,
            onGuardar = { nombre, correo, clave, rol ->
                val editando = usuarioAEditar
                if (editando == null) viewModel.crear(nombre, correo, clave, rol)
                else viewModel.editar(editando.id, nombre, correo, clave.ifBlank { null }, rol)
                mostrarFormulario = false
                usuarioAEditar = null
            },
            onCancelar = {
                mostrarFormulario = false
                usuarioAEditar = null
            }
        )
    }

    usuarioAEliminar?.let { usuario ->
        AlertDialog(
            onDismissRequest = { usuarioAEliminar = null },
            title = { Text("Eliminar usuario") },
            text = { Text("¿Eliminar a ${usuario.nombre}? Si ya registró turnos, el sistema no permitirá borrarlo.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminar(usuario.id)
                    usuarioAEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { usuarioAEliminar = null }) { Text("Cancelar") } }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Operadores", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                usuarioAEditar = null
                mostrarFormulario = true
            }) { Icon(Icons.Default.Add, contentDescription = "Agregar usuario") }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(estado.usuarios, key = { it.id }) { usuario ->
                FilaUsuario(
                    usuario = usuario,
                    esActual = usuario.id == usuarioActualId,
                    onEditar = {
                        usuarioAEditar = usuario
                        mostrarFormulario = true
                    },
                    onEliminar = { usuarioAEliminar = usuario }
                )
            }
        }
    }
}

@Composable
private fun FilaUsuario(
    usuario: Usuario,
    esActual: Boolean,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    val esAdmin = usuario.rol == ROL_ADMIN
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (esActual) "${usuario.nombre} (tú)" else usuario.nombre,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    usuario.correo,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    if (esAdmin) "Administrador" else "Operador",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onEditar) {
                Icon(Icons.Default.Edit, contentDescription = "Editar")
            }
            // El administrador conectado no puede borrarse a sí mismo
            if (!esActual) {
                IconButton(onClick = onEliminar) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogoUsuario(
    inicial: Usuario?,
    onGuardar: (nombre: String, correo: String, clave: String, rol: String) -> Unit,
    onCancelar: () -> Unit
) {
    val editando = inicial != null
    var nombre by rememberSaveable { mutableStateOf(inicial?.nombre.orEmpty()) }
    var correo by rememberSaveable { mutableStateOf(inicial?.correo.orEmpty()) }
    var clave by rememberSaveable { mutableStateOf("") }
    var rol by rememberSaveable { mutableStateOf(inicial?.rol ?: ROL_OPERADOR) }
    var intento by rememberSaveable { mutableStateOf(false) }

    val errorNombre = if (nombre.isBlank()) "El nombre es obligatorio" else null
    val errorCorreo = validateEmail(correo)
    val errorClave = when {
        editando && clave.isEmpty() -> null // al editar, vacío = conservar la clave actual
        clave.length < 4 -> "La clave debe tener al menos 4 caracteres"
        else -> null
    }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(if (editando) "Editar usuario" else "Nuevo usuario") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    isError = intento && errorNombre != null,
                    supportingText = { if (intento && errorNombre != null) Text(errorNombre) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = correo,
                    onValueChange = { correo = it },
                    label = { Text("Correo") },
                    isError = intento && errorCorreo != null,
                    supportingText = { if (intento && errorCorreo != null) Text(errorCorreo) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true
                )
                OutlinedTextField(
                    value = clave,
                    onValueChange = { clave = it },
                    label = { Text(if (editando) "Clave nueva (opcional)" else "Clave") },
                    isError = intento && errorClave != null,
                    supportingText = { if (intento && errorClave != null) Text(errorClave) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(
                        selected = rol == ROL_OPERADOR,
                        onClick = { rol = ROL_OPERADOR },
                        label = { Text("Operador") }
                    )
                    Spacer(Modifier.width(8.dp))
                    FilterChip(
                        selected = rol == ROL_ADMIN,
                        onClick = { rol = ROL_ADMIN },
                        label = { Text("Administrador") }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                intento = true
                if (errorNombre == null && errorCorreo == null && errorClave == null) {
                    onGuardar(nombre, correo, clave, rol)
                }
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}
