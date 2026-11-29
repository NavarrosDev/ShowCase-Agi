package com.navarro.showcase.ui.showlist

import com.navarro.showcase.domain.model.ShowError
import com.navarro.showcase.domain.model.TvShow
import com.navarro.showcase.domain.usecase.SearchShowsUseCase
import com.navarro.showcase.testutil.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ShowListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val searchShows: SearchShowsUseCase = mockk()

    private val shows = listOf(
        TvShow(1, "Postman Pat", "https://img/1.jpg", "<p>Resumo</p>", "https://tvmaze.com/1"),
        TvShow(2, "Lastman", null, null, null),
    )

    @Test
    fun `estado inicial é Loading enquanto a busca não termina`() = runTest {
        coEvery { searchShows(any()) } returns Result.success(shows)

        val viewModel = ShowListViewModel(searchShows)

        assertEquals(ShowListUiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun `quando a busca retorna programas o estado é Success com a lista`() = runTest {
        coEvery { searchShows(any()) } returns Result.success(shows)

        val viewModel = ShowListViewModel(searchShows)
        advanceUntilIdle()

        assertEquals(ShowListUiState.Success(shows), viewModel.uiState.value)
    }

    @Test
    fun `quando a busca retorna lista vazia o estado é Empty`() = runTest {
        coEvery { searchShows(any()) } returns Result.success(emptyList())

        val viewModel = ShowListViewModel(searchShows)
        advanceUntilIdle()

        assertEquals(ShowListUiState.Empty, viewModel.uiState.value)
    }

    @Test
    fun `quando a busca falha o estado é Error com o erro recebido`() = runTest {
        val error = ShowError.NoConnection()
        coEvery { searchShows(any()) } returns Result.failure(error)

        val viewModel = ShowListViewModel(searchShows)
        advanceUntilIdle()

        assertEquals(ShowListUiState.Error(error), viewModel.uiState.value)
    }

    @Test
    fun `falha inesperada é convertida em ShowError Unknown`() = runTest {
        coEvery { searchShows(any()) } returns Result.failure(IllegalStateException())

        val viewModel = ShowListViewModel(searchShows)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is ShowListUiState.Error && state.error is ShowError.Unknown)
    }

    @Test
    fun `retry após erro carrega novamente e exibe Success`() = runTest {
        coEvery { searchShows(any()) } returnsMany listOf(
            Result.failure(ShowError.NoConnection()),
            Result.success(shows),
        )
        val viewModel = ShowListViewModel(searchShows)
        advanceUntilIdle()

        viewModel.retry()
        advanceUntilIdle()

        assertEquals(ShowListUiState.Success(shows), viewModel.uiState.value)
        coVerify(exactly = 2) { searchShows(any()) }
    }

    @Test
    fun `retry durante um carregamento em andamento não dispara nova busca`() = runTest {
        coEvery { searchShows(any()) } coAnswers {
            delay(1_000)
            Result.success(shows)
        }
        val viewModel = ShowListViewModel(searchShows)
        runCurrent()

        viewModel.retry()
        viewModel.retry()
        advanceUntilIdle()

        coVerify(exactly = 1) { searchShows(any()) }
        assertEquals(ShowListUiState.Success(shows), viewModel.uiState.value)
    }

    @Test
    fun `busca usa o termo postman`() = runTest {
        coEvery { searchShows(any()) } returns Result.success(shows)

        ShowListViewModel(searchShows)
        advanceUntilIdle()

        coVerify { searchShows("postman") }
    }
}
