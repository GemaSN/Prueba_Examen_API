package com.ieselgrao.prueba_examen_api.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Ghibli (
    val id: String,
    val title: String,

    @SerialName("original_title")
    val originalTitle: String,

    @SerialName("image")
    val imageURL: String,

    val description: String = "",
    val director: String = "",
    val producer: String = "",

    @SerialName("release_date")
    val releaseDate: String = "",

    @SerialName("running_time")
    val runningTime: String = "",

    @SerialName("rt_score")
    val rtScore: String = ""
)