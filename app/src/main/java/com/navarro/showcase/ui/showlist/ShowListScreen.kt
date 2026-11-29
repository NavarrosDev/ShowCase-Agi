package com.navarro.showcase.ui.showlist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.navarro.showcase.R
import com.navarro.showcase.domain.model.ShowError
import com.navarro.showcase.domain.model.TvShow
import com.navarro.showcase.ui.common.messageRes
import com.navarro.showcase.ui.components.ErrorContent
import com.navarro.showcase.ui.components.LoadingContent
import com.navarro.showcase.ui.components.MessageContent
import com.navarro.showcase.ui.components.ShowPoster
import com.navarro.showcase.ui.theme.ShowCaseTheme

@Composable
fun ShowListRoute(
    onShowClick: (TvShow) -> Unit,
    viewModel: ShowListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ShowListScreen(
        uiState = uiState,
        onRetry = viewModel::retry,
        onShowClick = onShowClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowListScreen(
    uiState: ShowListUiState,
    onRetry: () -> Unit,
    onShowClick: (TvShow) -> Unit,
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.show_list_title)) }) },
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)

        when (uiState) {
            ShowListUiState.Loading -> LoadingContent(contentModifier)

            ShowListUiState.Empty -> MessageContent(
                message = stringResource(R.string.show_list_empty),
                modifier = contentModifier,
            )

            is ShowListUiState.Error -> ErrorContent(
                message = stringResource(uiState.error.messageRes()),
                onRetry = onRetry,
                modifier = contentModifier,
            )

            is ShowListUiState.Success -> ShowList(
                shows = uiState.shows,
                onShowClick = onShowClick,
                contentPadding = innerPadding,
            )
        }
    }
}

@Composable
private fun ShowList(
    shows: List<TvShow>,
    onShowClick: (TvShow) -> Unit,
    contentPadding: PaddingValues,
) {
    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(items = shows, key = { it.id }) { show ->
            ShowListItem(show = show, onClick = { onShowClick(show) })
        }
    }
}

@Composable
private fun ShowListItem(
    show: TvShow,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClickLabel = stringResource(R.string.show_list_item_click_label),
                onClick = onClick,
            ),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ShowPoster(
                imageUrl = show.imageUrl,
                title = show.name,
                modifier = Modifier.size(width = 68.dp, height = 96.dp),
            )
            Text(
                text = show.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private val previewShows = listOf(
    TvShow(1, "Postman Pat", null, null, null),
    TvShow(2, "The Missing Postman", null, null, null),
)

@Preview(showBackground = true)
@Composable
private fun ShowListSuccessPreview() {
    ShowCaseTheme {
        ShowListScreen(ShowListUiState.Success(previewShows), onRetry = {}, onShowClick = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun ShowListErrorPreview() {
    ShowCaseTheme {
        ShowListScreen(ShowListUiState.Error(ShowError.NoConnection()), onRetry = {}, onShowClick = {})
    }
}
