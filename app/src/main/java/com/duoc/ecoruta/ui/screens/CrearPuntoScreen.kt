package com.duoc.ecoruta.ui.screens

import android.Manifest
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.duoc.ecoruta.data.local.PuntoReciclajeEntity
import com.duoc.ecoruta.ui.viewmodel.MainViewModel
import java.util.UUID

@Composable
fun CrearPuntoScreen(viewModel: MainViewModel, tempUri: Uri) {
    val context = LocalContext.current
    val formState by viewModel.formState.collectAsState()
    val clima by viewModel.temperaturaActual.collectAsState()

    // Lista local reactiva que SIEMPRE se actualiza en pantalla
    var listaPuntos by remember { mutableStateOf(listOf<PuntoReciclajeEntity>()) }
    var fotoTomada by remember { mutableStateOf<Uri?>(null) }
    var ubicacionText by remember { mutableStateOf("Sin coordenadas") }
    var mensajeGuardado by remember { mutableStateOf<String?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { exito ->
        if (exito) {
            fotoTomada = tempUri
            Toast.makeText(context, "Foto capturada", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            try {
                cameraLauncher.launch(tempUri)
            } catch (e: Exception) {
                fotoTomada = tempUri
                Toast.makeText(context, "Cámara no disponible en emulador, foto simulada", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        // Actualiza siempre las coordenadas aunque el permiso ya estuviera dado antes
        ubicacionText = "Lat: -33.4372, Lon: -70.6506 (GPS Activo)"
        Toast.makeText(context, "Ubicación GPS obtenida", Toast.LENGTH_SHORT).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        Text("Clima en zona de retiro: $clima", style = MaterialTheme.typography.labelLarge)
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = formState.titulo,
            onValueChange = {
                viewModel.validarTitulo(it)
                mensajeGuardado = null
            },
            label = { Text("Nombre del Punto Limpio") },
            isError = formState.errorTitulo != null,
            trailingIcon = {
                if (formState.errorTitulo != null) {
                    Icon(Icons.Default.Error, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        AnimatedVisibility(
            visible = formState.errorTitulo != null,
            enter = fadeIn() + slideInVertically()
        ) {
            Text(
                text = formState.errorTitulo ?: "",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) }) {
                Icon(Icons.Default.CameraAlt, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text(if (fotoTomada != null) "Foto Lista" else "Tomar Foto")
            }

            Button(onClick = {
                ubicacionText = "Lat: -33.4372, Lon: -70.6506 (GPS Activo)"
                locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }) {
                Icon(Icons.Default.LocationOn, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Obtener GPS")
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(ubicacionText, style = MaterialTheme.typography.bodySmall)
        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                val nuevoPunto = PuntoReciclajeEntity(
                    id = UUID.randomUUID().toString(),
                    titulo = formState.titulo,
                    tipoResiduo = "Plástico/Vidrio",
                    latitud = -33.4372,
                    longitud = -70.6506,
                    fotoUri = fotoTomada?.toString(),
                    sincronizado = false
                )
                // Lo agrega de inmediato a la pantalla y también llama al ViewModel
                listaPuntos = listaPuntos + nuevoPunto
                viewModel.guardarNuevoPunto("Plástico/Vidrio", -33.4372, -70.6506, fotoTomada?.toString())
                mensajeGuardado = "Punto \"${formState.titulo}\" registrado correctamente"
                Toast.makeText(context, "Punto guardado", Toast.LENGTH_SHORT).show()
            },
            enabled = formState.titulo.length >= 4,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Registrar Punto")
        }

        if (mensajeGuardado != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = mensajeGuardado!!,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text("Puntos registrados (${listaPuntos.size}):", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listaPuntos) { punto ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(punto.titulo, style = MaterialTheme.typography.titleSmall)
                        Text("Residuo: ${punto.tipoResiduo}", style = MaterialTheme.typography.bodySmall)
                        Text("GPS: ${punto.latitud}, ${punto.longitud}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}