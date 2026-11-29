package com.navarro.showcase.ui.showdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.navarro.showcase.domain.model.ShowError
import com.navarro.showcase.domain.usecase.GetShowDetailsUseCase
import com.navarro.showcase.ui.navigation.ShowDetailDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ShowDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getShowDetails: GetShowDetailsUseCase,
) : ViewModel() {

    private val showId: Int = savedStateHandle.toRoute<ShowDetailDestination>().showId

    private val _uiState = MutableStateFlow<ShowDetailUiState>(ShowDetailUiState.Loading)
    val uiState: StateFlow<ShowDetailUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadShow()
    }

    fun retry() {
        loadShow()
    }

    private fun loadShow() {
        if (loadJob?.isActive == true) return

        loadJob = viewModelScope.launch {
            _uiState.value = ShowDetailUiState.Loading
            _uiState.value = getShowDetails(showId).fold(
                onSuccess = { ShowDetailUiState.Success(it) },
                onFailure = { error ->
                    ShowDetailUiState.Error(error as? ShowError ?: ShowError.Unknown(error))
                },
            )
        }
    }
}
