package com.navarro.showcase.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ShowDto(
    val id: Int,
    val name: String,
    val url: String? = null,
    val image: ImageDto? = null,
    val summary: String? = null,
)

@Serializable
data class ImageDto(
    val medium: String? = null,
    val original: String? = null,
)
