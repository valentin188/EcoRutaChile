package com.duoc.ecoruta.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.ecoruta.data.local.PuntoDao
import com.duoc.ecoruta.data.local.PuntoReciclajeEntity
import com.duoc.ecoruta.data.remote.ClimaExternoApi
import com.duoc.ecoruta.data.remote.MicroservicioPuntosApi
import com.duoc.ecoruta.data.remote.PuntoDto
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

data class FormState(
    val titulo: String = "",
    val errorTitulo: String? = null,
    val email: String = "",
    val errorEmail: String? = null,
    val esValido: Boolean = false
)

class MainViewModel(
    private val puntosApi: MicroservicioPuntosApi,
    private val climaApi: ClimaExternoApi,
    private val puntoDao: PuntoDao
) : ViewModel() {

    private val _formState = MutableStateFlow(FormState())
    val formState: StateFlow<FormState> = _formState.asStateFlow()

    private val _temperaturaActual = MutableStateFlow("Cargando clima...")
    val temperaturaActual: StateFlow<String> = _temperaturaActual.asStateFlow()

    val puntosLocales: StateFlow<List<PuntoReciclajeEntity>> = puntoDao.obtenerTodos()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun validarTitulo(nuevoTitulo: String) {
        val error = when {
            nuevoTitulo.isBlank() -> "El título es obligatorio"
            nuevoTitulo.length < 4 -> "Mínimo 4 caracteres"
            else -> null
        }
        _formState.update { it.copy(titulo = nuevoTitulo, errorTitulo = error, esValido = error == null) }
    }

    fun validarEmail(nuevoEmail: String) {
        val regex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$".toRegex()
        val error = if (!nuevoEmail.matches(regex)) "Formato de correo inválido" else null
        _formState.update { it.copy(email = nuevoEmail, errorEmail = error) }
    }

    fun cargarDatosIniciales(lat: Double = -33.4489, lon: Double = -70.6693) {
        viewModelScope.launch {
            try {
                val clima = climaApi.obtenerClima(lat, lon)
                _temperaturaActual.value = "${clima.current_weather.temperature}°C"

                val remotos = puntosApi.getPuntos()
                puntoDao.insertarTodos(remotos.map {
                    PuntoReciclajeEntity(it.id, it.titulo, it.tipoResiduo, it.latitud, it.longitud, it.fotoUri)
                })
            } catch (e: Exception) {
                _temperaturaActual.value = "Sin conexión al clima"
            }
        }
    }

    fun guardarNuevoPunto(tipo: String, lat: Double, lon: Double, fotoUri: String?) {
        if (!_formState.value.esValido) return
        viewModelScope.launch {
            val id = UUID.randomUUID().toString()
            val nuevo = PuntoDto(id, _formState.value.titulo, tipo, lat, lon, fotoUri)
            try {
                puntosApi.crearPunto(nuevo)
                puntoDao.insertar(PuntoReciclajeEntity(id, nuevo.titulo, tipo, lat, lon, fotoUri, true))
            } catch (e: Exception) {
                puntoDao.insertar(PuntoReciclajeEntity(id, nuevo.titulo, tipo, lat, lon, fotoUri, false))
            }
        }
    }
}