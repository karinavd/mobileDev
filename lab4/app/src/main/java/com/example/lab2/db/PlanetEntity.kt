package com.example.lab2.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.lab2.model.Planet

@Entity(tableName = "planets")
data class PlanetEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val climate: String
) {
    fun toDomain(): Planet = Planet(name = name, climate = climate, id = id)

    companion object {
        fun fromDomain(planet: Planet): PlanetEntity = PlanetEntity(
            id = planet.id,
            name = planet.name,
            climate = planet.climate
        )
    }
}
