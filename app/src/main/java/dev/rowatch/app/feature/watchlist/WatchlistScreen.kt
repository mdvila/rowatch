package dev.rowatch.app.feature.watchlist

import android.content.Intent
import android.provider.Settings
import android.text.format.DateUtils
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import dev.rowatch.app.R
import dev.rowatch.app.core.db.WatchedItemEntity
import dev.rowatch.app.core.prefs.SettingsRepository
import dev.rowatch.app.core.ui.formatRobux
import dev.rowatch.app.feature.alerts.search.ItemThumbnail

@Composable
fun WatchlistScreen(
    onItemClick: (itemType: String, id: Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: WatchlistViewModel = hiltViewModel(),
) {
    val items by viewModel.items.collectAsState()
    val interval by viewModel.pollIntervalMinutes.collectAsState()

    if (items.isEmpty()) {
        EmptyWatchlist(modifier)
    } else {
        Column(modifier = modifier.fillMaxSize()) {
            NotificationsOffBanner()
            PollIntervalSelector(
                selected = interval,
                onSelect = viewModel::setPollInterval,
            )
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(items.size, key = { items[it].assetId }) { index ->
                    val item = items[index]
                    WatchedRow(
                        item = item,
                        onClick = { onItemClick(item.itemType, item.assetId) },
                        onRemove = { viewModel.remove(item.assetId) },
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

// If system notifications are disabled (e.g. the user denied the runtime prompt),
// alerts silently never fire — so tell them, with a one-tap path to settings.
@Composable
private fun NotificationsOffBanner() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var enabled by remember {
        mutableStateOf(NotificationManagerCompat.from(context).areNotificationsEnabled())
    }
    // Re-check on resume so returning from settings clears the banner.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                enabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (enabled) return

    Surface(color = MaterialTheme.colorScheme.errorContainer) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Outlined.NotificationsOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
            )
            Spacer(Modifier.size(12.dp))
            Text(
                stringResource(R.string.watchlist_notifications_off),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = {
                context.startActivity(
                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
                )
            }) {
                Text(stringResource(R.string.watchlist_notifications_enable))
            }
        }
    }
}

@Composable
private fun PollIntervalSelector(selected: Int, onSelect: (Int) -> Unit) {
    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.watchlist_interval_label),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
            )
            SingleChoiceSegmentedButtonRow {
                SettingsRepository.POLL_CHOICES.forEachIndexed { index, minutes ->
                    SegmentedButton(
                        selected = selected == minutes,
                        onClick = { onSelect(minutes) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = SettingsRepository.POLL_CHOICES.size,
                        ),
                    ) {
                        Text(stringResource(R.string.watchlist_interval_minutes, minutes))
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            stringResource(R.string.watchlist_poll_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun WatchedRow(
    item: WatchedItemEntity,
    onClick: () -> Unit,
    onRemove: () -> Unit,
) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        leadingContent = { ItemThumbnail(item.thumbnailUrl, size = 48) },
        headlineContent = { Text(item.name, maxLines = 2, overflow = TextOverflow.Ellipsis) },
        supportingContent = {
            val price = item.lastPrice ?: item.lastLowestResalePrice
            val priceText = if (price != null && price > 0) {
                formatRobux(price)
            } else if (price == 0L) {
                stringResource(R.string.price_free)
            } else {
                stringResource(R.string.price_off_sale)
            }
            val checkedText = item.lastCheckedAtMillis?.let {
                DateUtils.getRelativeTimeSpanString(it).toString()
            } ?: stringResource(R.string.watchlist_never_checked)
            Text("$priceText · $checkedText", maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        trailingContent = {
            IconButton(onClick = onRemove) {
                Icon(
                    Icons.Outlined.Delete,
                    contentDescription = stringResource(R.string.watch_remove),
                )
            }
        },
    )
}

@Composable
private fun EmptyWatchlist(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            Icons.Outlined.NotificationsNone,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            stringResource(R.string.watchlist_empty_title),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.watchlist_empty_body),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
