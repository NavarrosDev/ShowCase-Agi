package com.navarro.showcase.ui.showdetail

import com.navarro.showcase.domain.model.ShowError
import com.navarro.showcase.domain.model.TvShow

sealed interface ShowDetailUiState {
    data object Loading : ShowDetailUiState
    data class Success(val show: TvShow) : ShowDetailUiState
    data class Error(val error: ShowError) : ShowDetailUiState
}
