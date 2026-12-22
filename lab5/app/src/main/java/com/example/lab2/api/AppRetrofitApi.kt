package com.example.lab2.api

import com.example.lab2.dto.CharacterDto
import com.example.lab2.dto.PlanetDto
import com.example.lab2.dto.SwapiCharacterResponseDto
import com.example.lab2.dto.SwapiPlanetResponseDto
import retrofit2.Response
import retrofit2.http.GET

interface AppRetrofitApi {

    @GET("planets")
    suspend fun getPlanets(): Response<List<PlanetDto>>

    @GET("people")
    suspend fun getCharacters(): Response<List<CharacterDto>>
}
