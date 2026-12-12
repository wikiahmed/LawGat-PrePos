package com.lawgat.prep.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lawgat.prep.config.AppConfig

/** Persistent, non-dismissible demo label (owner-approved wording). */
@Composable
fun DemoBanner(modifier: Modifier = Modifier) {
    if (!AppConfig.DEMO_CONTENT) return
    Surface(
        modifier = modifier.fillMaxWidth().testTag("demo_banner"),
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer
    ) {
        Text(
            text = AppConfig.DEMO_BANNER_TEXT,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}
