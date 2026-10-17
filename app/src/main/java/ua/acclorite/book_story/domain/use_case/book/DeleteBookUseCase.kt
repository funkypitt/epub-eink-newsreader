/*
 * Book's Story — free and open-source Material You eBook reader.
 * Copyright (C) 2024-2026 Acclorite
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ua.acclorite.book_story.domain.use_case.book

import android.app.Application
import ua.acclorite.book_story.core.log.logE
import ua.acclorite.book_story.core.log.logI
import ua.acclorite.book_story.core.log.logW
import ua.acclorite.book_story.data.settings.SettingsManager
import ua.acclorite.book_story.domain.model.library.Book
import ua.acclorite.book_story.domain.repository.BookRepository
import ua.acclorite.book_story.domain.service.CoverImageHandler
import java.io.File
import javax.inject.Inject

private const val TAG = "DeleteBook"

/** Names of deleted issues remembered at most, the oldest forgotten first. */
private const val DELETED_REMEMBERED = 2000

class DeleteBookUseCase @Inject constructor(
    private val application: Application,
    private val settings: SettingsManager,
    private val bookRepository: BookRepository,
    private val coverImageHandler: CoverImageHandler
) {

    suspend operator fun invoke(book: Book) {
        logI(TAG, "Deleting [${book.title}].")

        // Deleting cover image
        book.coverImage?.let { coverImageHandler.deleteCover(it) }?.onFailure {
            logW(TAG, "Could not delete cover image with error: ${it.message}")
        }

        // The app's own copy of the file (synced or imported) goes too: the row alone would
        // leave it for ever. A synced issue would also come back at the next sync, so its name
        // is remembered and skipped from then on.
        val file = File(book.filePath)
        if (ownFile(file)) {
            if (file.parentFile?.name == SYNC_DIR) {
                val deleted = settings.syncDeletedNames.lastValue + file.name.lowercase()
                settings.syncDeletedNames.update(deleted.takeLast(DELETED_REMEMBERED))
            }
            if (!file.delete() && file.exists()) logW(TAG, "Could not delete the file of [${book.title}].")
        }

        // Deleting book
        bookRepository.deleteBook(book).fold(
            onSuccess = {
                logI(TAG, "Successfully deleted [${book.title}].")
            },
            onFailure = {
                logE(TAG, "Could not delete [${book.title}] with error: ${it.message}")
            }
        )
    }

    /** A file the app holds itself, under its own storage — not a file of the user's picked by SAF. */
    private fun ownFile(file: File) = file.absolutePath.startsWith(application.filesDir.absolutePath + File.separator)

    companion object {
        /** The folder of the app's storage where synced issues land. */
        const val SYNC_DIR = "synced"
    }
}
