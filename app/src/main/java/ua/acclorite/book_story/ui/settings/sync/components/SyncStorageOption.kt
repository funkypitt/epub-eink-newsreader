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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ua.acclorite.book_story.R
import ua.acclorite.book_story.data.worker.sizeLabel
import ua.acclorite.book_story.presentation.settings.SyncModel
import ua.acclorite.book_story.ui.common.components.common.StyledText
import ua.acclorite.book_story.ui.common.helpers.LocalSettings

/** What the issues take on the phone; and, when some were deleted, a tap to let the next sync fetch them again. */
@Composable
fun SyncStorageOption(
    syncModel: SyncModel = hiltViewModel()
) {
    val settings = LocalSettings.current
    val state = syncModel.state.collectAsStateWithLifecycle()
    val deleted = settings.syncDeletedNames.value.size

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = deleted > 0) { syncModel.forgetDeleted() }
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.Center
    ) {
        StyledText(
            text = stringResource(id = R.string.sync_storage),
            style = MaterialTheme.typography.titleMedium.copy(
                color = MaterialTheme.colorScheme.onSurface
            )
        )
        Spacer(modifier = Modifier.height(2.dp))
        val onPhone = state.value.onPhone
        StyledText(
            text = if (onPhone == null) "…" else stringResource(
                id = R.string.sync_storage_line, onPhone.issues, sizeLabel(onPhone.bytes), onPhone.kept
            ),
            style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
        if (deleted > 0) {
            Spacer(modifier = Modifier.height(2.dp))
            StyledText(
                text = stringResource(id = R.string.sync_forget_deleted, deleted) + " — " + stringResource(id = R.string.sync_forget_deleted_desc),
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}
