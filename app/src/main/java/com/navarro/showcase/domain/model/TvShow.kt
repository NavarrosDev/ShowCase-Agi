package com.navarro.showcase.domain.model

data class TvShow(
    val id: Int,
    val name: String,
    val imageUrl: String?,
    val summaryHtml: String?,
    val pageUrl: String?,
)
