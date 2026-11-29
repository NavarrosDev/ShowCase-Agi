package com.navarro.showcase.data.repository

import com.navarro.showcase.data.remote.api.TvMazeApi
import com.navarro.showcase.data.remote.dto.SearchResultDto
import com.navarro.showcase.data.remote.dto.ShowDto
import com.navarro.showcase.domain.model.ShowError
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class TvShowRepositoryImplTest {

    private val api: TvMazeApi = mockk()
    private val repository = TvShowRepositoryImpl(api)

    private val showDto = ShowDto(id = 9551, name = "Postman Pat")

    @Test
    fun `busca com sucesso retorna os programas mapeados`() = runTest {
        coEvery { api.searchShows("postman") } returns listOf(SearchResultDto(show = showDto))

        val result = repository.searchShows("postman")

        assertEquals(listOf(9551), result.getOrThrow().map { it.id })
    }

    @Test
    fun `detalhe de um programa já buscado vem do cache sem nova requisição`() = runTest {
        coEvery { api.searchShows(any()) } returns listOf(SearchResultDto(show = showDto))
        repository.searchShows("postman")

        val result = repository.getShow(9551)

        assertEquals("Postman Pat", result.getOrThrow().name)
        coVerify(exactly = 0) { api.getShow(any()) }
    }

    @Test
    fun `detalhe fora do cache é buscado na API`() = runTest {
        coEvery { api.getShow(9551) } returns showDto

        val result = repository.getShow(9551)

        assertEquals("Postman Pat", result.getOrThrow().name)
        coVerify(exactly = 1) { api.getShow(9551) }
    }

    @Test
    fun `falha de conexão vira ShowError NoConnection`() = runTest {
        coEvery { api.searchShows(any()) } throws IOException()

        val error = repository.searchShows("postman").exceptionOrNull()

        assertTrue(error is ShowError.NoConnection)
    }

    @Test
    fun `HTTP 404 vira ShowError NotFound`() = runTest {
        coEvery { api.getShow(any()) } throws httpException(404)

        val error = repository.getShow(1).exceptionOrNull()

        assertTrue(error is ShowError.NotFound)
    }

    @Test
    fun `HTTP 500 vira ShowError Server com o código`() = runTest {
        coEvery { api.searchShows(any()) } throws httpException(500)

        val error = repository.searchShows("postman").exceptionOrNull()

        assertTrue(error is ShowError.Server && error.code == 500)
    }

    @Test
    fun `erro inesperado vira ShowError Unknown`() = runTest {
        coEvery { api.searchShows(any()) } throws IllegalStateException()

        val error = repository.searchShows("postman").exceptionOrNull()

        assertTrue(error is ShowError.Unknown)
    }

    @Test(expected = CancellationException::class)
    fun `cancelamento da coroutine não é convertido em erro`() = runTest {
        coEvery { api.searchShows(any()) } throws CancellationException()

        repository.searchShows("postman")
    }

    private fun httpException(code: Int) =
        HttpException(Response.error<Any>(code, "".toResponseBody()))
}
