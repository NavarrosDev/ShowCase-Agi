package com.navarro.showcase.domain.usecase

import com.navarro.showcase.domain.model.TvShow
import com.navarro.showcase.domain.repository.TvShowRepository
import javax.inject.Inject

class GetShowDetailsUseCase @Inject constructor(
    private val repository: TvShowRepository,
) {
    suspend operator fun invoke(id: Int): Result<TvShow> = repository.getShow(id)
}
