package com.navarro.showcase.domain.repository

import com.navarro.showcase.domain.model.TvShow

interface TvShowRepository {
    suspend fun searchShows(query: String): Result<List<TvShow>>
    suspend fun getShow(id: Int): Result<TvShow>
}
