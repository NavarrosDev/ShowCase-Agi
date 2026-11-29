package com.navarro.showcase.ui.showdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.navarro.showcase.R
import com.navarro.showcase.domain.model.TvShow
import com.navarro.showcase.ui.common.messageRes
import com.navarro.showcase.ui.common.openUrl
import com.navarro.showcase.ui.components.ErrorContent
import com.navarro.showcase.ui.components.LoadingContent
import com.navarro.showcase.ui.components.ShowPoster
import com.navarro.showcase.ui.theme.ShowCaseTheme
import kotlinx.coroutines.launch

@Composable
fun ShowDetailRoute(
    onBack: () -> Unit,
    viewModel: ShowDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val noBrowserMessage = stringResource(R.string.error_no_browser)

    ShowDetailScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onRetry = viewModel::retry,
        onOpenPage = { url ->
            if (!context.openUrl(url)) {
                scope.launch { snackbarHostState.showSnackbar(noBrowserMessage) }
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowDetailScreen(
    uiState: ShowDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onOpenPage: (String) -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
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
        snackbarHost = { SnackbarHost(snackbarHostState) },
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
                onOpenPage = onOpenPage,
                modifier = contentModifier,
            )
        }
    }
}

@Composable
private fun ShowDetailContent(
    show: TvShow,
    onOpenPage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ShowPoster(
                imageUrl = show.imageUrl,
                title = show.name,
                contentDescription = stringResource(R.string.show_detail_poster_description, show.name),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .fillMaxWidth(0.6f)
                    .aspectRatio(POSTER_ASPECT_RATIO),
            )

            Text(
                text = show.name,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() },
            )

            SummarySection(summaryHtml = show.summaryHtml)

            show.pageUrl?.let { url ->
                PageSection(url = url, onOpenPage = onOpenPage)
            }
        }
    }
}

@Composable
private fun SummarySection(summaryHtml: String?) {
    val summary = remember(summaryHtml) {
        summaryHtml?.let { AnnotatedString.fromHtml(it).trimEnd() }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.show_detail_summary_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        if (!summary.isNullOrBlank()) {
            Text(text = summary, style = MaterialTheme.typography.bodyLarge)
        } else {
            Text(
                text = stringResource(R.string.show_detail_no_summary),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PageSection(url: String, onOpenPage: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.show_detail_page_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = url,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Button(
            onClick = { onOpenPage(url) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.show_detail_more_info))
        }
    }
}

private fun AnnotatedString.trimEnd(): AnnotatedString {
    val end = text.indexOfLast { !it.isWhitespace() } + 1
    return subSequence(0, end)
}

private const val POSTER_ASPECT_RATIO = 210f / 295f

@Preview(showBackground = true)
@Composable
private fun ShowDetailPreview() {
    ShowCaseTheme {
        ShowDetailScreen(
            uiState = ShowDetailUiState.Success(
                TvShow(
                    id = 1,
                    name = "Postman Pat",
                    imageUrl = null,
                    summaryHtml = "<p><b>Postman Pat</b> is a rural postman in <i>Greendale</i>.</p>",
                    pageUrl = "https://www.tvmaze.com/shows/9551/postman-pat",
                ),
            ),
            onBack = {},
            onRetry = {},
            onOpenPage = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ShowDetailMissingFieldsPreview() {
    ShowCaseTheme {
        ShowDetailScreen(
            uiState = ShowDetailUiState.Success(
                TvShow(id = 2, name = "Lastman", imageUrl = null, summaryHtml = null, pageUrl = null),
            ),
            onBack = {},
            onRetry = {},
            onOpenPage = {},
        )
    }
}
