package com.navarro.showcase.domain.usecase

import com.navarro.showcase.domain.model.TvShow
import com.navarro.showcase.domain.repository.TvShowRepository
import javax.inject.Inject

class SearchShowsUseCase @Inject constructor(
    private val repository: TvShowRepository,
) {
    suspend operator fun invoke(query: String): Result<List<TvShow>> =
        repository.searchShows(query.trim())
}
