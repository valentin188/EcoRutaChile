package com.duoc.ecoruta

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.core.content.FileProvider
import com.duoc.ecoruta.data.local.PuntoDao
import com.duoc.ecoruta.data.local.PuntoReciclajeEntity
import com.duoc.ecoruta.data.remote.ClimaExternoApi
import com.duoc.ecoruta.data.remote.MicroservicioPuntosApi
import com.duoc.ecoruta.ui.screens.CrearPuntoScreen
import com.duoc.ecoruta.ui.viewmodel.MainViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // DAO en memoria para evitar crash de AppDatabase_Impl en AGP 9.0 sin kapt/ksp
        val memoriaPuntos = MutableStateFlow<List<PuntoReciclajeEntity>>(emptyList())
        val puntoDaoEnMemoria = object : PuntoDao {
            override fun obtenerTodos(): Flow<List<PuntoReciclajeEntity>> = memoriaPuntos

            override suspend fun insertarTodos(puntos: List<PuntoReciclajeEntity>) {
                memoriaPuntos.value = puntos
            }

            override suspend fun insertar(punto: PuntoReciclajeEntity) {
                memoriaPuntos.value = memoriaPuntos.value + punto
            }
        }

        val climaApi = Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ClimaExternoApi::class.java)

        val puntosApi = Retrofit.Builder()
            .baseUrl("http://10.0.2.2:8082/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MicroservicioPuntosApi::class.java)

        val viewModel = MainViewModel(puntosApi, climaApi, puntoDaoEnMemoria)
        viewModel.cargarDatosIniciales()

        val tempFile = File.createTempFile("punto_", ".jpg", cacheDir)
        val tempUri: Uri = FileProvider.getUriForFile(
            this,
            "${packageName}.fileprovider",
            tempFile
        )

        setContent {
            MaterialTheme {
                Surface {
                    CrearPuntoScreen(viewModel = viewModel, tempUri = tempUri)
                }
            }
        }
    }
}