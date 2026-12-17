package com.duoc.ecoruta.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "puntos_reciclaje")
data class PuntoReciclajeEntity(
    @PrimaryKey val id: String,
    val titulo: String,
    val tipoResiduo: String,
    val latitud: Double,
    val longitud: Double,
    val fotoUri: String?,
    val sincronizado: Boolean = true
)

@Dao
interface PuntoDao {
    @Query("SELECT * FROM puntos_reciclaje")
    fun obtenerTodos(): Flow<List<PuntoReciclajeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(puntos: List<PuntoReciclajeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(punto: PuntoReciclajeEntity)
}

@Database(entities = [PuntoReciclajeEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun puntoDao(): PuntoDao
}