package com.example.lab2.repository

import android.content.Context
import com.example.lab2.db.AppDatabase
import com.example.lab2.db.CharacterEntity
import com.example.lab2.db.PlanetEntity
import com.example.lab2.model.Character
import com.example.lab2.model.HorizontalList
import com.example.lab2.model.MyListable
import com.example.lab2.model.Planet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class AppRepositoryImpl(context: Context) : AppRepository {
    private val database = AppDatabase.getDatabase(context)
    private val planetDao = database.planetDao()
    private val characterDao = database.characterDao()

    override fun getItems(): Flow<List<MyListable>> {
        return combine(
            planetDao.getAllPlanets(),
            characterDao.getCharactersWithPlanet()
        ) { planetsList, charactersList ->
            val planets = planetsList.map { it.toDomain() }
            val characters = charactersList.map { it.toDomain() }

            val listableItems = mutableListOf<MyListable>()
            if (planets.isNotEmpty()) {
                listableItems.add(HorizontalList(planets, 200))
            }
            listableItems.addAll(planets)
            listableItems.addAll(characters)
            listableItems
        }
    }

    override suspend fun addPlanet(name: String, climate: String) {
        planetDao.insertPlanet(PlanetEntity(name = name, climate = climate))
    }

    override suspend fun updatePlanet(id: Int, name: String, climate: String) {
        planetDao.updatePlanet(PlanetEntity(id = id, name = name, climate = climate))
    }

    override suspend fun deletePlanet(planet: Planet) {
        planetDao.deletePlanet(PlanetEntity.fromDomain(planet))
    }

    override suspend fun addCharacter(name: String, species: String, planetId: Int?) {
        characterDao.insertCharacter(CharacterEntity(name = name, species = species, planetId = planetId))
    }

    override suspend fun updateCharacter(id: Int, name: String, species: String, planetId: Int?) {
        characterDao.updateCharacter(CharacterEntity(id = id, name = name, species = species, planetId = planetId))
    }

    override suspend fun deleteCharacter(character: Character) {
        characterDao.deleteCharacter(
            CharacterEntity(
                id = character.id,
                name = character.name,
                species = character.species,
                planetId = character.planet?.id
            )
        )
    }
}
