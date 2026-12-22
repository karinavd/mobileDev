package com.example.lab2.dto

data class SwapiPlanetResponseDto(
    val count: Int = 0,
    val results: List<PlanetDto> = emptyList()
)

data class PlanetDto(
    val name: String,
    val climate: String,
    val url: String? = null
)
