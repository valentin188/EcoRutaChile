package com.duoc.ecoruta

import com.duoc.ecoruta.data.local.PuntoDao
import com.duoc.ecoruta.data.remote.ClimaExternoApi
import com.duoc.ecoruta.data.remote.MicroservicioPuntosApi
import com.duoc.ecoruta.ui.viewmodel.MainViewModel
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class MainViewModelTest {

    private lateinit var viewModel: MainViewModel
    private val puntosApi: MicroservicioPuntosApi = mockk(relaxed = true)
    private val climaApi: ClimaExternoApi = mockk(relaxed = true)
    private val puntoDao: PuntoDao = mockk(relaxed = true)

    @Before
    fun setup() {
        every { puntoDao.obtenerTodos() } returns flowOf(emptyList())
        viewModel = MainViewModel(puntosApi, climaApi, puntoDao)
    }

    @Test
    fun `validarTitulo con texto corto debe retornar error y formulario invalido`() {
        viewModel.validarTitulo("Abc")
        assertEquals("Mínimo 4 caracteres", viewModel.formState.value.errorTitulo)
        assertFalse(viewModel.formState.value.esValido)
    }

    @Test
    fun `validarTitulo con texto valido limpia errores y habilita formulario`() {
        viewModel.validarTitulo("Punto Reciclaje Centro")
        assertNull(viewModel.formState.value.errorTitulo)
        assertTrue(viewModel.formState.value.esValido)
    }

    @Test
    fun `validarEmail detecta formato incorrecto`() {
        viewModel.validarEmail("correo_sin_arroba.cl")
        assertEquals("Formato de correo inválido", viewModel.formState.value.errorEmail)
    }
}