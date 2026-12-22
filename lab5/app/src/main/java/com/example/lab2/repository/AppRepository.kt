package com.example.lab2.repository

import com.example.lab2.dto.CharacterDto
import com.example.lab2.dto.PlanetDto
import com.example.lab2.model.Character
import com.example.lab2.model.MyListable
import com.example.lab2.model.Planet
import kotlinx.coroutines.flow.Flow

interface AppRepository {
    fun getItems(): Flow<List<MyListable>>
    suspend fun addPlanet(name: String, climate: String): Long
    suspend fun updatePlanet(id: Int, name: String, climate: String)
    suspend fun deletePlanet(planet: Planet)

    suspend fun addCharacter(name: String, species: String, planetId: Int?)
    suspend fun updateCharacter(id: Int, name: String, species: String, planetId: Int?)
    suspend fun deleteCharacter(character: Character)

    suspend fun loadPlanetsFromApi(): List<PlanetDto>
    suspend fun loadCharactersFromApi(): List<CharacterDto>
    suspend fun saveApiDataToDb(planets: List<PlanetDto>, characters: List<CharacterDto>)

    suspend fun clearAllData()
}
