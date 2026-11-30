package com.example.proyectorinconsur.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.proyectorinconsur.model.ACCESOS
import com.example.proyectorinconsur.model.GENEROS
import com.example.proyectorinconsur.model.MAX_ACOMPANANTES
import com.example.proyectorinconsur.model.Opcion
import com.example.proyectorinconsur.model.RANGOS_ETARIOS
import com.example.proyectorinconsur.model.Registro
import com.example.proyectorinconsur.model.TIPOS_REGISTRO

/** Diálogo para que el administrador corrija un registro del historial. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogoEditarRegistro(
    registro: Registro,
    onGuardar: (Registro) -> Unit,
    onCancelar: () -> Unit
) {
    var entrada by rememberSaveable { mutableStateOf(registro.accesoEntradaId) }
    var salida by rememberSaveable { mutableStateOf(registro.accesoSalidaId) }
    var genero by rememberSaveable { mutableStateOf(registro.generoId) }
    var rango by rememberSaveable { mutableStateOf(registro.rangoEtarioId) }
    var tipo by rememberSaveable { mutableStateOf(registro.tipoRegistroId) }
    var adultos by rememberSaveable { mutableStateOf(registro.acompAdultos) }
    var ninos by rememberSaveable { mutableStateOf(registro.acompNinos) }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Editar registro") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SelectorOpciones("Acceso de entrada", ACCESOS, entrada) { entrada = it }
                SelectorOpciones("Acceso de salida", ACCESOS, salida) { salida = it }
                SelectorOpciones("Género", GENEROS, genero) { genero = it }
                SelectorOpciones("Rango etario", RANGOS_ETARIOS, rango) { rango = it }
                SelectorOpciones("Tipo", TIPOS_REGISTRO, tipo) { tipo = it }
                Contador("Acompañantes adultos", adultos) { adultos = it }
                Contador("Acompañantes niños", ninos) { ninos = it }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onGuardar(
                    registro.copy(
                        accesoEntradaId = entrada,
                        accesoSalidaId = salida,
                        generoId = genero,
                        rangoEtarioId = rango,
                        tipoRegistroId = tipo,
                        acompAdultos = adultos,
                        acompNinos = ninos
                    )
                )
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorOpciones(
    titulo: String,
    opciones: List<Opcion>,
    seleccionado: Int,
    onSeleccionar: (Int) -> Unit
) {
    Column {
        Text(titulo, style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            opciones.forEach { opcion ->
                FilterChip(
                    selected = opcion.id == seleccionado,
                    onClick = { onSeleccionar(opcion.id) },
                    label = { Text(opcion.etiqueta) }
                )
            }
        }
    }
}

@Composable
private fun Contador(titulo: String, valor: Int, onCambio: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(titulo, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
        TextButton(onClick = { onCambio((valor - 1).coerceAtLeast(0)) }) { Text("−") }
        Text("$valor", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.width(4.dp))
        TextButton(onClick = { onCambio((valor + 1).coerceAtMost(MAX_ACOMPANANTES)) }) { Text("+") }
    }
}

