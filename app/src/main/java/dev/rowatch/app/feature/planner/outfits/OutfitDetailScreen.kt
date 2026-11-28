package dev.rowatch.app.feature.planner.outfits

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import dev.rowatch.app.R
import dev.rowatch.app.core.ui.formatRobux
import dev.rowatch.app.feature.alerts.search.ItemThumbnail
import dev.rowatch.app.feature.planner.avatar.CostSummary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OutfitDetailScreen(
    onBack: () -> Unit,
    onItemClick: (itemType: String, id: Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OutfitDetailViewModel = hiltViewModel(),
) {
    val outfit by viewModel.outfit.collectAsState()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        outfit?.outfit?.name.orEmpty(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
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
        val current = outfit
        if (current == null) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }
        } else {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
                CostSummary(
                    total = current.totalCost,
                    unpriced = current.unpricedCount,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
                HorizontalDivider()
                if (current.items.isEmpty()) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            stringResource(R.string.outfit_no_items),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    LazyColumn(Modifier.fillMaxSize()) {
                        items(current.items.size, key = { current.items[it].assetId }) { index ->
                            val item = current.items[index]
                            ListItem(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onItemClick("Asset", item.assetId) },
                                leadingContent = { ItemThumbnail(item.thumbnailUrl, size = 48) },
                                headlineContent = {
                                    Text(item.name, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                },
                                supportingContent = {
                                    Text(
                                        item.price?.let { formatRobux(it) }
                                            ?: stringResource(R.string.price_off_sale),
                                    )
                                },
                                trailingContent = {
                                    IconButton(onClick = { viewModel.removeItem(item.assetId) }) {
                                        Icon(
                                            Icons.Outlined.Delete,
                                            contentDescription = stringResource(R.string.outfit_remove_item),
                                        )
                                    }
                                },
                            )
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}
