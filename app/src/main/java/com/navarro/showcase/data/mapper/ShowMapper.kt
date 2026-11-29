package com.navarro.showcase.data.mapper

import com.navarro.showcase.data.remote.dto.SearchResultDto
import com.navarro.showcase.data.remote.dto.ShowDto
import com.navarro.showcase.domain.model.TvShow

fun ShowDto.toDomain(): TvShow = TvShow(
    id = id,
    name = name.trim(),
    imageUrl = (image?.medium ?: image?.original).nullIfBlank(),
    summaryHtml = summary.nullIfBlank(),
    pageUrl = url.nullIfBlank(),
)

fun List<SearchResultDto>.toDomain(): List<TvShow> = map { it.show.toDomain() }

private fun String?.nullIfBlank(): String? = this?.takeIf { it.isNotBlank() }
