package com.navarro.showcase.data.remote.api

import com.navarro.showcase.data.remote.dto.SearchResultDto
import com.navarro.showcase.data.remote.dto.ShowDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TvMazeApi {

    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<SearchResultDto>

    @GET("shows/{id}")
    suspend fun getShow(@Path("id") id: Int): ShowDto

    companion object {
        const val BASE_URL = "https://api.tvmaze.com/"
    }
}
