package com.ieselgrao.prueba_examen_api.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Ghibli (
    val id: String, // Cambiado de Int a String

    val title: String,

    @SerialName("original_title")
    val originalTitle: String,

    @SerialName("image") // El campo real en el JSON es "image"
    val imageURL: String
)