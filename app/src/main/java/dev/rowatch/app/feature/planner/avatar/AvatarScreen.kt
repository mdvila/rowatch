package dev.rowatch.app.feature.planner.avatar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import dev.rowatch.app.R
import dev.rowatch.app.core.ui.formatRobux
import dev.rowatch.app.feature.alerts.search.ItemThumbnail

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AvatarScreen(
    onBack: () -> Unit,
    onItemClick: (itemType: String, id: Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AvatarViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    var showSaveDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(viewModel.username, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.common_back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        when (val s = state) {
            AvatarUiState.Loading -> Centered(padding) { CircularProgressIndicator() }

            AvatarUiState.NotFound -> Centered(padding) {
                Text(
                    stringResource(R.string.outfits_user_not_found),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
            }

            AvatarUiState.Error -> Centered(padding) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        stringResource(R.string.search_error_body),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(onClick = { viewModel.load() }) {
                        Text(stringResource(R.string.common_retry))
                    }
                }
            }

            is AvatarUiState.Loaded -> LazyColumn(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
                item {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        if (s.look.avatarImageUrl != null) {
                            AsyncImage(
                                model = s.look.avatarImageUrl,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(160.dp)
                                    .clip(RoundedCornerShape(16.dp)),
                            )
                            Spacer(Modifier.height(12.dp))
                        }
                        Text(
                            stringResource(R.string.avatar_wearing_title, s.look.user.displayName),
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(8.dp))
                        CostSummary(total = s.look.totalCost, unpriced = s.look.unpricedCount)
                        Spacer(Modifier.height(12.dp))
                        FilledTonalButton(
                            onClick = { showSaveDialog = true },
                            enabled = !s.savedAsOutfit,
                        ) {
                            Text(
                                stringResource(
                                    if (s.savedAsOutfit) R.string.avatar_outfit_saved
                                    else R.string.avatar_save_outfit,
                                ),
                            )
                        }
                    }
                    HorizontalDivider()
                }
                items(s.look.items.size, key = { s.look.items[it].assetId }) { index ->
                    val item = s.look.items[index]
                    ListItem(
                        modifier = Modifier.clickable { onItemClick("Asset", item.assetId) },
                        leadingContent = { ItemThumbnail(item.thumbnailUrl, size = 48) },
                        headlineContent = {
                            Text(item.name, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        },
                        supportingContent = {
                            item.assetTypeName?.let { Text(it, maxLines = 1) }
                        },
                        trailingContent = {
                            Text(
                                item.price?.let { formatRobux(it) }
                                    ?: stringResource(R.string.price_off_sale),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        },
                    )
                    HorizontalDivider()
                }
            }
        }
    }

    if (showSaveDialog) {
        val loaded = state as? AvatarUiState.Loaded
        var name by remember {
            mutableStateOf(loaded?.look?.user?.displayName.orEmpty())
        }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text(stringResource(R.string.avatar_save_outfit)) },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.outfit_name_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    enabled = name.isNotBlank(),
                    onClick = {
                        viewModel.saveAsOutfit(name.trim())
                        showSaveDialog = false
                    },
                ) { Text(stringResource(R.string.common_save)) }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text(stringResource(R.string.common_cancel))
                }
            },
        )
    }
}

@Composable
private fun Centered(
    padding: androidx.compose.foundation.layout.PaddingValues,
    content: @Composable () -> Unit,
) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(32.dp),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
fun CostSummary(total: Long, unpriced: Int, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(R.string.avatar_total_cost),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.size(8.dp))
        Text(formatRobux(total), style = MaterialTheme.typography.titleMedium)
        if (unpriced > 0) {
            Spacer(Modifier.size(8.dp))
            Text(
                stringResource(R.string.avatar_unpriced_note, unpriced),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
