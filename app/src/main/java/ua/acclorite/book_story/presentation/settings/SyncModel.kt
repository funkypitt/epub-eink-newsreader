/*
 * Book's Story — free and open-source Material You eBook reader.
 * Copyright (C) 2024-2026 Acclorite
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ua.acclorite.book_story.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.acclorite.book_story.data.settings.SettingsManager
import ua.acclorite.book_story.data.worker.IssueRetention
import ua.acclorite.book_story.data.worker.KDriveAutoSync
import javax.inject.Inject

data class SyncState(
    val isSyncing: Boolean = false,
    val lastResultMessage: String? = null,
    /** What the issues take on the phone; null until counted. */
    val onPhone: IssueRetention.OnPhone? = null
)

@HiltViewModel
class SyncModel @Inject constructor(
    private val autoSync: KDriveAutoSync,
    private val retention: IssueRetention,
    private val settingsManager: SettingsManager
) : ViewModel() {

    private val _state = MutableStateFlow(SyncState())
    val state = _state.asStateFlow()

    init { refreshOnPhone() }

    /** The same run as the background's and pull-to-refresh's: never two at once. */
    fun syncNow() {
        if (_state.value.isSyncing) return

        viewModelScope.launch {
            _state.update { it.copy(isSyncing = true, lastResultMessage = null) }

            val outcome = autoSync.run()
            if (outcome == null) {
                _state.update { it.copy(isSyncing = false, lastResultMessage = "Already syncing") }
                return@launch
            }
            outcome.fold(
                onSuccess = { result ->
                    _state.update {
                        it.copy(
                            isSyncing = false,
                            lastResultMessage = "${result.downloaded} new, ${result.skipped} skipped" +
                                    if (result.failed > 0) ", ${result.failed} failed" else ""
                        )
                    }
                },
                onFailure = { e ->
                    _state.update {
                        it.copy(
                            isSyncing = false,
                            lastResultMessage = "Failed: ${e.message}"
                        )
                    }
                }
            )
            refreshOnPhone()
        }
    }

    /** The span after which issues leave the phone was changed: the old ones go now. */
    fun keepDaysChanged(days: Int) {
        settingsManager.syncKeepDays.update(days)
        viewModelScope.launch { runCatching { retention.run() }; refreshOnPhone() }
    }

    /** Deleted issues no longer skipped: the next sync fetches them again. */
    fun forgetDeleted() {
        settingsManager.syncDeletedNames.update(emptyList())
    }

    fun refreshOnPhone() {
        viewModelScope.launch { _state.update { it.copy(onPhone = runCatching { retention.onPhone() }.getOrNull()) } }
    }
}
