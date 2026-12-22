package com.example.lab2.dto

import com.google.gson.annotations.SerializedName

data class SwapiCharacterResponseDto(
    val count: Int = 0,
    val results: List<CharacterDto> = emptyList()
)

data class CharacterDto(
    val name: String,
    @SerializedName("gender")
    val species: String,
    val homeworld: String? = null,
    val url: String? = null
)
