package com.navarro.showcase.ui.showlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.navarro.showcase.domain.model.ShowError
import com.navarro.showcase.domain.usecase.SearchShowsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ShowListViewModel @Inject constructor(
    private val searchShows: SearchShowsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ShowListUiState>(ShowListUiState.Loading)
    val uiState: StateFlow<ShowListUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadShows()
    }

    fun retry() {
        loadShows()
    }

    private fun loadShows() {
        if (loadJob?.isActive == true) return

        loadJob = viewModelScope.launch {
            _uiState.value = ShowListUiState.Loading
            _uiState.value = searchShows(DEFAULT_QUERY).fold(
                onSuccess = { shows ->
                    if (shows.isEmpty()) ShowListUiState.Empty else ShowListUiState.Success(shows)
                },
                onFailure = { error ->
                    ShowListUiState.Error(error as? ShowError ?: ShowError.Unknown(error))
                },
            )
        }
    }

    private companion object {
        const val DEFAULT_QUERY = "postman"
    }
}
