package com.navarro.showcase.data.repository

import com.navarro.showcase.data.mapper.toDomain
import com.navarro.showcase.data.remote.api.TvMazeApi
import com.navarro.showcase.domain.model.ShowError
import com.navarro.showcase.domain.model.TvShow
import com.navarro.showcase.domain.repository.TvShowRepository
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TvShowRepositoryImpl @Inject constructor(
    private val api: TvMazeApi,
) : TvShowRepository {

    private val cache = ConcurrentHashMap<Int, TvShow>()

    override suspend fun searchShows(query: String): Result<List<TvShow>> = safeCall {
        api.searchShows(query).toDomain().also { shows ->
            shows.forEach { cache[it.id] = it }
        }
    }

    override suspend fun getShow(id: Int): Result<TvShow> {
        cache[id]?.let { return Result.success(it) }
        return safeCall {
            api.getShow(id).toDomain().also { cache[id] = it }
        }
    }

    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e.toShowError())
        }

    private fun Exception.toShowError(): ShowError = when (this) {
        is IOException -> ShowError.NoConnection(this)
        is HttpException ->
            if (code() == 404) ShowError.NotFound(this) else ShowError.Server(code(), this)
        else -> ShowError.Unknown(this)
    }
}
