package dev.rowatch.app.feature.alerts.detail

import android.Manifest
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import dev.rowatch.app.R
import dev.rowatch.app.core.api.CatalogItem
import dev.rowatch.app.core.api.ResaleData
import dev.rowatch.app.core.ui.formatRobux
import dev.rowatch.app.feature.alerts.search.LimitedBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ItemDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    val title = (state as? DetailUiState.Loaded)?.item?.name.orEmpty()
                    Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
        when (val s = state) {
            DetailUiState.Loading -> Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }

            DetailUiState.Error -> Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) {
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

            is DetailUiState.Loaded -> Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            ) {
                ItemHeader(s)
                Spacer(Modifier.height(16.dp))
                PriceSection(s.item, s.resale)
                s.item.description?.takeIf { it.isNotBlank() }?.let { desc ->
                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(16.dp))
                    Text(desc, style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(Modifier.height(24.dp))
                WatchControls(viewModel)
                if (viewModel.itemType == "Asset") {
                    Spacer(Modifier.height(12.dp))
                    OutfitControls(viewModel)
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        val url = if (viewModel.itemType == "Bundle") {
                            "https://www.roblox.com/bundles/${viewModel.itemId}"
                        } else {
                            "https://www.roblox.com/catalog/${viewModel.itemId}"
                        }
                        CustomTabsIntent.Builder().build().launchUrl(context, Uri.parse(url))
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        Icons.AutoMirrored.Outlined.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.size(8.dp))
                    Text(stringResource(R.string.detail_open_in_roblox))
                }
            }
        }
    }
}

@Composable
private fun WatchControls(viewModel: ItemDetailViewModel) {
    val watched by viewModel.watched.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    // Alerts arrive as notifications, so ask for permission when a watch is saved (13+).
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { }

    if (watched == null) {
        FilledTonalButton(onClick = { showDialog = true }, modifier = Modifier.fillMaxWidth()) {
            Icon(
                Icons.Outlined.NotificationsNone,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.size(8.dp))
            Text(stringResource(R.string.watch_add))
        }
    } else {
        Row(Modifier.fillMaxWidth()) {
            FilledTonalButton(onClick = { showDialog = true }, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.watch_edit))
            }
            Spacer(Modifier.size(12.dp))
            OutlinedButton(onClick = { viewModel.removeWatch() }, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.watch_remove))
            }
        }
    }

    if (showDialog) {
        WatchConfigDialog(
            existing = watched,
            onDismiss = { showDialog = false },
            onSave = { restock, priceDrop, threshold ->
                viewModel.saveWatch(restock, priceDrop, threshold)
                showDialog = false
                if (Build.VERSION.SDK_INT >= 33) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            },
        )
    }
}

@Composable
private fun OutfitControls(viewModel: ItemDetailViewModel) {
    var showDialog by remember { mutableStateOf(false) }

    OutlinedButton(onClick = { showDialog = true }, modifier = Modifier.fillMaxWidth()) {
        Icon(
            Icons.Outlined.Checkroom,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.size(8.dp))
        Text(stringResource(R.string.detail_add_to_outfit))
    }

    if (showDialog) {
        val outfits by viewModel.outfits.collectAsState()
        var newName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(stringResource(R.string.detail_add_to_outfit)) },
            text = {
                Column {
                    outfits.forEach { outfit ->
                        Text(
                            outfit.name,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.addToOutfit(outfit.outfitId)
                                    showDialog = false
                                }
                                .padding(vertical = 12.dp),
                        )
                    }
                    if (outfits.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                    }
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text(stringResource(R.string.outfit_new_placeholder)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = newName.isNotBlank(),
                    onClick = {
                        viewModel.addToNewOutfit(newName.trim())
                        showDialog = false
                    },
                ) { Text(stringResource(R.string.common_add)) }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text(stringResource(R.string.common_cancel))
                }
            },
        )
    }
}

@Composable
private fun WatchConfigDialog(
    existing: dev.rowatch.app.core.db.WatchedItemEntity?,
    onDismiss: () -> Unit,
    onSave: (watchRestock: Boolean, watchPriceDrop: Boolean, priceThreshold: Long?) -> Unit,
) {
    var restock by remember { mutableStateOf(existing?.watchRestock ?: true) }
    var priceDrop by remember { mutableStateOf(existing?.watchPriceDrop ?: true) }
    var thresholdText by remember { mutableStateOf(existing?.priceThreshold?.toString().orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.watch_config_title)) },
        text = {
            Column {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(R.string.watch_restock_label),
                        modifier = Modifier.weight(1f),
                    )
                    Switch(checked = restock, onCheckedChange = { restock = it })
                }
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(R.string.watch_price_drop_label),
                        modifier = Modifier.weight(1f),
                    )
                    Switch(checked = priceDrop, onCheckedChange = { priceDrop = it })
                }
                if (priceDrop) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = thresholdText,
                        onValueChange = { new -> thresholdText = new.filter { it.isDigit() } },
                        label = { Text(stringResource(R.string.watch_threshold_label)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = restock || priceDrop,
                onClick = { onSave(restock, priceDrop, thresholdText.toLongOrNull()) },
            ) { Text(stringResource(R.string.common_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) }
        },
    )
}

@Composable
private fun ItemHeader(s: DetailUiState.Loaded) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        if (s.thumbnailUrl != null) {
            AsyncImage(
                model = s.thumbnailUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(180.dp)
                    .clip(RoundedCornerShape(16.dp)),
            )
            Spacer(Modifier.height(16.dp))
        }
        Text(
            s.item.name,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        s.item.creatorName?.let {
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(R.string.detail_creator, it),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (s.item.isLimited) {
            Spacer(Modifier.height(8.dp))
            LimitedBadge()
        }
    }
}

@Composable
private fun PriceSection(item: CatalogItem, resale: ResaleData?) {
    Column(Modifier.fillMaxWidth()) {
        val price = item.price ?: item.lowestResalePrice
        StatRow(
            label = stringResource(R.string.detail_price_label),
            value = when {
                price != null && price > 0 -> formatRobux(price)
                price == 0L -> stringResource(R.string.price_free)
                else -> stringResource(R.string.price_off_sale)
            },
        )
        item.lowestResalePrice?.let {
            StatRow(stringResource(R.string.detail_lowest_resale_label), formatRobux(it))
        }
        resale?.recentAveragePrice?.let {
            StatRow(stringResource(R.string.detail_rap_label), formatRobux(it))
        }
        resale?.numberRemaining?.let {
            StatRow(stringResource(R.string.detail_remaining_label), it.toString())
        }
        resale?.sales?.let {
            StatRow(stringResource(R.string.detail_sales_label), it.toString())
        }
        item.unitsAvailableForConsumption?.takeIf { resale == null }?.let {
            StatRow(stringResource(R.string.detail_remaining_label), it.toString())
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
