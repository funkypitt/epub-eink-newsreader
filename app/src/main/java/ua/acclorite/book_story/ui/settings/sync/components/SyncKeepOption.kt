/*
 * Book's Story — free and open-source Material You eBook reader.
 * Copyright (C) 2024-2026 Acclorite
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ua.acclorite.book_story.ui.settings.sync.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import ua.acclorite.book_story.R
import ua.acclorite.book_story.data.worker.SYNC_KEEP_DAYS
import ua.acclorite.book_story.data.worker.keepDaysStep
import ua.acclorite.book_story.presentation.settings.SyncModel
import ua.acclorite.book_story.ui.common.components.common.StyledText
import ua.acclorite.book_story.ui.common.helpers.LocalSettings

/** How long synced issues stay on the phone: a tap goes to the next span (never, a week, a month, three months). */
@Composable
fun SyncKeepOption(
    syncModel: SyncModel = hiltViewModel()
) {
    val settings = LocalSettings.current
    val days = keepDaysStep(settings.syncKeepDays.value)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                syncModel.keepDaysChanged(SYNC_KEEP_DAYS[(SYNC_KEEP_DAYS.indexOf(days) + 1) % SYNC_KEEP_DAYS.size])
            }
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.Center
    ) {
        StyledText(
            text = stringResource(id = R.string.sync_keep_option) + " — " + keepDaysLabel(days),
            style = MaterialTheme.typography.titleMedium.copy(
                color = MaterialTheme.colorScheme.onSurface
            )
        )
        Spacer(modifier = Modifier.height(2.dp))
        StyledText(
            text = stringResource(id = R.string.sync_keep_desc),
            style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
}

@Composable
fun keepDaysLabel(days: Int): String = stringResource(
    id = when (days) {
        7 -> R.string.sync_keep_week
        30 -> R.string.sync_keep_month
        90 -> R.string.sync_keep_three_months
        else -> R.string.sync_keep_never
    }
)
