package dev.rowatch.app.core.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import dev.rowatch.app.R
import java.text.NumberFormat
import java.util.Locale

// Locale-aware Robux amount, e.g. "1,234 Robux" / "1.234 Robux".
@Composable
fun formatRobux(amount: Long): String {
    val locale = LocalConfiguration.current.locales[0]
    val formatted = NumberFormat.getIntegerInstance(locale).format(amount)
    return stringResource(R.string.price_robux, formatted)
}

// Non-composable variant for notifications and other non-UI callers.
fun formatRobux(context: Context, amount: Long): String {
    val formatted = NumberFormat.getIntegerInstance(Locale.getDefault()).format(amount)
    return context.getString(R.string.price_robux, formatted)
}