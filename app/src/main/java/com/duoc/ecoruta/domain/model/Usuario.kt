package com.duoc.ecoruta.domain.model

sealed class Usuario(
    open val id: String,
    open val nombre: String,
    open val email: String,
    open val rol: String
) {
    abstract fun obtenerPermisos(): List<String>

    data class Vecino(
        override val id: String,
        override val nombre: String,
        override val email: String
    ) : Usuario(id, nombre, email, "VECINO") {
        override fun obtenerPermisos() = listOf("CREAR_RETIRO", "VER_PUNTOS", "EDITAR_PERFIL")
    }

    data class Recolector(
        override val id: String,
        override val nombre: String,
        override val email: String,
        val patenteVehiculo: String
    ) : Usuario(id, nombre, email, "RECOLECTOR") {
        override fun obtenerPermisos() = listOf("VER_RUTAS", "COMPLETAR_RETIRO", "EDITAR_PERFIL")
    }

    data class Moderador(
        override val id: String,
        override val nombre: String,
        override val email: String
    ) : Usuario(id, nombre, email, "MODERADOR") {
        override fun obtenerPermisos() = listOf("VALIDAR_PUNTOS", "ELIMINAR_REPORTES", "EDITAR_PERFIL")
    }

    data class Admin(
        override val id: String,
        override val nombre: String,
        override val email: String
    ) : Usuario(id, nombre, email, "ADMIN") {
        override fun obtenerPermisos() = listOf("ALL_ACCESS")
    }
}