package com.example.lab2.repository

import android.content.Context
import com.example.lab2.api.AppRetrofitApi
import com.example.lab2.api.AppRetrofitClient
import com.example.lab2.db.AppDatabase
import com.example.lab2.db.CharacterEntity
import com.example.lab2.db.PlanetEntity
import com.example.lab2.dto.CharacterDto
import com.example.lab2.dto.PlanetDto
import com.example.lab2.model.Character
import com.example.lab2.model.HorizontalList
import com.example.lab2.model.MyListable
import com.example.lab2.model.Planet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext

class AppRepositoryImpl(context: Context) : AppRepository {
    private val database = AppDatabase.getDatabase(context)
    private val planetDao = database.planetDao()
    private val characterDao = database.characterDao()

    private val retrofitApi: AppRetrofitApi by lazy {
        AppRetrofitClient.instance.create(AppRetrofitApi::class.java)
    }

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

    override suspend fun addPlanet(name: String, climate: String): Long = withContext(Dispatchers.IO) {
        planetDao.insertPlanet(PlanetEntity(name = name, climate = climate))
    }

    override suspend fun updatePlanet(id: Int, name: String, climate: String) = withContext(Dispatchers.IO) {
        planetDao.updatePlanet(PlanetEntity(id = id, name = name, climate = climate))
    }

    override suspend fun deletePlanet(planet: Planet) = withContext(Dispatchers.IO) {
        planetDao.deletePlanet(PlanetEntity.fromDomain(planet))
    }

    override suspend fun addCharacter(name: String, species: String, planetId: Int?) = withContext(Dispatchers.IO) {
        characterDao.insertCharacter(CharacterEntity(name = name, species = species, planetId = planetId))
        Unit
    }

    override suspend fun updateCharacter(id: Int, name: String, species: String, planetId: Int?) = withContext(Dispatchers.IO) {
        characterDao.updateCharacter(CharacterEntity(id = id, name = name, species = species, planetId = planetId))
    }

    override suspend fun deleteCharacter(character: Character) = withContext(Dispatchers.IO) {
        characterDao.deleteCharacter(
            CharacterEntity(
                id = character.id,
                name = character.name,
                species = character.species,
                planetId = character.planet?.id
            )
        )
    }

    override suspend fun loadPlanetsFromApi(): List<PlanetDto> = withContext(Dispatchers.IO) {
        val response = retrofitApi.getPlanets()
        if (!response.isSuccessful) return@withContext emptyList()
        response.body() ?: emptyList()
    }

    override suspend fun loadCharactersFromApi(): List<CharacterDto> = withContext(Dispatchers.IO) {
        val response = retrofitApi.getCharacters()
        if (!response.isSuccessful) return@withContext emptyList()
        response.body() ?: emptyList()
    }

    override suspend fun saveApiDataToDb(
        planets: List<PlanetDto>,
        characters: List<CharacterDto>
    ) = withContext(Dispatchers.IO) {
        val planetEntities = planets.mapNotNull { dto ->
            val id = extractIdFromUrl(dto.url) ?: return@mapNotNull null
            PlanetEntity(
                id = id,
                name = dto.name,
                climate = dto.climate
            )
        }
        if (planetEntities.isNotEmpty()) {
            planetDao.insertAllPlanets(planetEntities)
        }

        val validPlanetIds = planetEntities.map { it.id }.toSet()

        val characterEntities = characters.mapNotNull { dto ->
            val id = extractIdFromUrl(dto.url) ?: return@mapNotNull null
            val homeworldId = extractIdFromUrl(dto.homeworld)
            val planetId = if (homeworldId in validPlanetIds) homeworldId else null
            CharacterEntity(
                id = id,
                name = dto.name,
                species = dto.species,
                planetId = planetId
            )
        }
        if (characterEntities.isNotEmpty()) {
            characterDao.insertAllCharacters(characterEntities)
        }
    }

    override suspend fun clearAllData() = withContext(Dispatchers.IO) {
        characterDao.deleteAllCharacters()
        planetDao.deleteAllPlanets()
        Unit
    }

    private fun extractIdFromUrl(url: String?): Int? {
        if (url.isNullOrBlank()) return null
        return url.trimEnd('/').substringAfterLast('/').toIntOrNull()
    }
}
