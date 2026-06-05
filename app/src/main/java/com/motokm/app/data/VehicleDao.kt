package com.motokm.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VehicleDao {

    @Query("SELECT * FROM vehicles ORDER BY id ASC")
    fun observeAll(): Flow<List<VehicleEntity>>

    @Query("SELECT * FROM vehicles WHERE isSelected = 1 LIMIT 1")
    fun observeSelected(): Flow<VehicleEntity?>

    @Query("SELECT * FROM vehicles WHERE id = :id")
    suspend fun getById(id: Long): VehicleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vehicle: VehicleEntity): Long

    @Update
    suspend fun update(vehicle: VehicleEntity)

    @Delete
    suspend fun delete(vehicle: VehicleEntity)

    @Query("UPDATE vehicles SET isSelected = 0")
    suspend fun clearSelection()

    @Query("UPDATE vehicles SET isSelected = 1 WHERE id = :id")
    suspend fun selectById(id: Long)

    @Transaction
    suspend fun selectVehicle(id: Long) {
        clearSelection()
        selectById(id)
    }

    @Query("DELETE FROM vehicles")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM vehicles")
    suspend fun count(): Int

    @Query("SELECT * FROM vehicles ORDER BY id ASC LIMIT 1")
    suspend fun getFirst(): VehicleEntity?
}
