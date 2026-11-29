package com.navarro.showcase.ui.showdetail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.navarro.showcase.R
import com.navarro.showcase.domain.model.TvShow
import com.navarro.showcase.ui.common.messageRes
import com.navarro.showcase.ui.components.ErrorContent
import com.navarro.showcase.ui.components.LoadingContent

@Composable
fun ShowDetailRoute(
    onBack: () -> Unit,
    viewModel: ShowDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ShowDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::retry,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowDetailScreen(
    uiState: ShowDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (uiState is ShowDetailUiState.Success) {
                        Text(
                            text = uiState.show.name,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)

        when (uiState) {
            ShowDetailUiState.Loading -> LoadingContent(contentModifier)

            is ShowDetailUiState.Error -> ErrorContent(
                message = stringResource(uiState.error.messageRes()),
                onRetry = onRetry,
                modifier = contentModifier,
            )

            is ShowDetailUiState.Success -> ShowDetailContent(
                show = uiState.show,
                modifier = contentModifier,
            )
        }
    }
}

@Composable
private fun ShowDetailContent(show: TvShow, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(16.dp)) {
        Text(text = show.name, style = MaterialTheme.typography.headlineSmall)
    }
}
