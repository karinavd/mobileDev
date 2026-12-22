package com.example.lab2.db

import androidx.room.Embedded
import androidx.room.Relation
import com.example.lab2.model.Character

data class CharacterWithPlanet(
    @Embedded
    val character: CharacterEntity,
    @Relation(
        parentColumn = "planetId",
        entityColumn = "id"
    )
    val planet: PlanetEntity?
) {
    fun toDomain(): Character {
        return Character(
            name = character.name,
            species = character.species,
            planet = planet?.toDomain(),
            id = character.id
        )
    }
}
