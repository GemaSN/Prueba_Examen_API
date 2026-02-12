package com.ieselgrao.prueba_examen_api.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Person(
    val id: String,
    val name: String,
    val gender: String = "",
    val age: String = "",

    @SerialName("eye_color")
    val eyeColor: String = "",

    @SerialName("hair_color")
    val hairColor: String = "",

    val films: List<String> = emptyList(),
    val species: String = "",
    val url: String = ""
)