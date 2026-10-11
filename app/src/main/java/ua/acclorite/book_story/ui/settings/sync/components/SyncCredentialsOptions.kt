/*
 * Book's Story — free and open-source Material You eBook reader.
 * Copyright (C) 2024-2026 Acclorite
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ua.acclorite.book_story.ui.settings.sync.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Share
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import ua.acclorite.book_story.R
import ua.acclorite.book_story.data.credentials.Credentials
import ua.acclorite.book_story.data.credentials.CredentialsShare
import ua.acclorite.book_story.ui.common.components.dialog.Dialog
import ua.acclorite.book_story.ui.common.helpers.LocalSettings
import ua.acclorite.book_story.ui.common.helpers.showToast

/**
 * The share link or the WebDAV account as one Reader's credentials file, for another device:
 * saved where the person chooses, then offered to the share menu.
 */
@Composable
fun SyncExportCredentialsOption() {
    val settings = LocalSettings.current
    val context = LocalContext.current
    val title = stringResource(id = R.string.sync_export_credentials)
    val configured = settings.kdriveShareLink.value.isNotBlank() || settings.kdriveSyncUrl.value.isNotBlank()
    if (!configured) return
    var saved by remember { mutableStateOf(false) }
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        saved = CredentialsShare.save(
            context, uri, Credentials.FILE_NAME,
            Credentials.build(
                settings.kdriveShareLink.lastValue, settings.kdriveSyncUrl.lastValue,
                settings.kdriveSyncUsername.lastValue, settings.kdriveSyncPassword.lastValue
            )
        )
    }
    TextSettingOption(
        title = title,
        currentValue = stringResource(id = R.string.sync_export_credentials_desc),
        onClick = { runCatching { save.launch(Credentials.FILE_NAME) } }
    )
    if (saved) {
        val shareTitle = stringResource(id = R.string.sync_share_export)
        Dialog(
            title = title,
            icon = Icons.Outlined.Share,
            description = stringResource(id = R.string.sync_export_saved, Credentials.FILE_NAME),
            actionEnabled = true,
            actionText = shareTitle,
            onDismiss = { saved = false },
            onAction = {
                CredentialsShare.share(context, Credentials.FILE_NAME, "application/json", shareTitle)
                saved = false
            },
            withContent = false
        )
    }
}

/** A Reader's credentials file from another device or app sets the sync up in one step. */
@Composable
fun SyncImportCredentialsOption() {
    val settings = LocalSettings.current
    val context = LocalContext.current
    val notCredentials = stringResource(id = R.string.sync_credentials_not_a_file)
    val nothingForUs = stringResource(id = R.string.sync_credentials_nothing)
    val imported = stringResource(id = R.string.sync_credentials_imported)
    val importedFrom = stringResource(id = R.string.sync_credentials_imported_from)
    val unreadable = stringResource(id = R.string.sync_credentials_unreadable)
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val message = try {
            val got = Credentials.read(CredentialsShare.readText(context, uri))
            val a = got.account
            // a file that names a share link replaces the account: a link and an address never both apply
            if (a.share != null) {
                settings.kdriveShareLink.update(a.share)
                settings.kdriveSyncUrl.update(""); settings.kdriveSyncUsername.update(""); settings.kdriveSyncPassword.update("")
            } else {
                settings.kdriveShareLink.update("")
                a.url?.let { settings.kdriveSyncUrl.update(it) }
                a.username?.let { settings.kdriveSyncUsername.update(it) }
                a.password?.let { settings.kdriveSyncPassword.update(it) }
            }
            if (got.fromFallback) importedFrom else imported
        } catch (e: Credentials.NotCredentials) { notCredentials
        } catch (e: Credentials.NothingForUs) { nothingForUs
        } catch (e: Exception) { unreadable.format(e.message ?: e.javaClass.simpleName) }
        message.showToast(context)
    }
    TextSettingOption(
        title = stringResource(id = R.string.sync_import_credentials),
        currentValue = stringResource(id = R.string.sync_import_credentials_desc),
        onClick = { pick.launch(arrayOf("application/json", "text/plain", "application/octet-stream", "*/*")) }
    )
}
