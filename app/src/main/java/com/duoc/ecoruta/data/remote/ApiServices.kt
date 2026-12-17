package com.duoc.ecoruta.data.remote

import retrofit2.http.*

data class PuntoDto(
    val id: String,
    val titulo: String,
    val tipoResiduo: String,
    val latitud: Double,
    val longitud: Double,
    val fotoUri: String?
)

interface MicroservicioPuntosApi {
    @GET("api/puntos")
    suspend fun getPuntos(): List<PuntoDto>

    @POST("api/puntos")
    suspend fun crearPunto(@Body punto: PuntoDto): PuntoDto

    @PUT("api/puntos/{id}")
    suspend fun actualizarPunto(@Path("id") id: String, @Body punto: PuntoDto): PuntoDto

    @DELETE("api/puntos/{id}")
    suspend fun eliminarPunto(@Path("id") id: String)
}

data class ClimaResponse(val current_weather: CurrentWeather)
data class CurrentWeather(val temperature: Double, val windspeed: Double)

interface ClimaExternoApi {
    @GET("v1/forecast?current_weather=true")
    suspend fun obtenerClima(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double
    ): ClimaResponse
}