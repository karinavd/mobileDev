package com.example.lab2.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PlanetDao {
    @Query("SELECT * FROM planets")
    fun getAllPlanets(): Flow<List<PlanetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlanet(planet: PlanetEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllPlanets(planets: List<PlanetEntity>): List<Long>

    @Update
    suspend fun updatePlanet(planet: PlanetEntity)

    @Delete
    suspend fun deletePlanet(planet: PlanetEntity)

    @Query("DELETE FROM planets")
    suspend fun deleteAllPlanets()

    @Query("SELECT COUNT(*) FROM planets")
    suspend fun getCount(): Int
}
