package com.navarro.showcase.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class SearchResultDto(
    val score: Double? = null,
    val show: ShowDto,
)
