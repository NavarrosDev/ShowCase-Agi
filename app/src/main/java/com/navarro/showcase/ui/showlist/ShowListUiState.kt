package com.navarro.showcase.ui.showlist

import com.navarro.showcase.domain.model.ShowError
import com.navarro.showcase.domain.model.TvShow

sealed interface ShowListUiState {
    data object Loading : ShowListUiState
    data object Empty : ShowListUiState
    data class Success(val shows: List<TvShow>) : ShowListUiState
    data class Error(val error: ShowError) : ShowListUiState
}
