/*
 * Book's Story — free and open-source Material You eBook reader.
 * Copyright (C) 2024-2026 Acclorite
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ua.acclorite.book_story.data.worker

import android.app.Application
import ua.acclorite.book_story.core.log.logI
import ua.acclorite.book_story.data.settings.SettingsManager
import ua.acclorite.book_story.domain.model.library.Book
import ua.acclorite.book_story.domain.repository.BookRepository
import ua.acclorite.book_story.domain.use_case.book.DeleteBookUseCase
import ua.acclorite.book_story.presentation.library.LibraryScreen
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "IssueRetention"
private const val DAY_MS = 24 * 60 * 60 * 1000L

/** Spans a synced issue may stay on the phone before it leaves by itself: never, a week, a month, three months. */
val SYNC_KEEP_DAYS = listOf(0, 7, 30, 90)

/**
 * What the issues take on the phone, and the clearing of the old ones: synced issues older than
 * the days set leave by themselves, unless kept on the phone. Deleted the ordinary way, so
 * they do not come back at the next sync.
 */
@Singleton
class IssueRetention @Inject constructor(
    private val application: Application,
    private val settings: SettingsManager,
    private val bookRepository: BookRepository,
    private val deleteBook: DeleteBookUseCase,
) {
    /** The issues on the phone (the app's own copies, synced or imported), what they take, how many are kept. */
    data class OnPhone(val issues: Int, val bytes: Long, val kept: Int)

    private val own: String get() = application.filesDir.absolutePath + File.separator
    private val synced: String get() = own + DeleteBookUseCase.SYNC_DIR + File.separator

    suspend fun onPhone(): OnPhone {
        val books = bookRepository.searchBooks("").getOrDefault(emptyList()).filter { it.filePath.startsWith(own) }
        return OnPhone(books.size, books.sumOf { File(it.filePath).length() }, books.count { it.kept })
    }

    /** Clears the old issues as the settings say; returns how many left. */
    suspend fun run(): Int {
        val days = settings.syncKeepDays.lastValue
        if (days <= 0) return 0
        val now = System.currentTimeMillis()
        val gone = bookRepository.searchBooks("").getOrDefault(emptyList()).filter { book ->
            leaves(kept = book.kept, synced = book.filePath.startsWith(synced), fetched = File(book.filePath).lastModified(), days = days, now = now)
        }
        gone.forEach { deleteBook(it) }
        if (gone.isNotEmpty()) {
            logI(TAG, "${gone.size} old issues left the phone.")
            LibraryScreen.refreshListChannel.trySend(0)
        }
        return gone.size
    }

    companion object {
        /**
         * Whether an issue leaves: a synced one (the drive has it), not kept, fetched more than
         * `days` days ago. A file with no date (0) is left alone. Never with `days` at 0.
         */
        fun leaves(kept: Boolean, synced: Boolean, fetched: Long, days: Int, now: Long): Boolean =
            days > 0 && synced && !kept && fetched > 0L && fetched < now - days * DAY_MS
    }
}

/** The retention span as a label key: never, a week, a month, three months — the nearest set span for anything else. */
fun keepDaysStep(days: Int): Int = SYNC_KEEP_DAYS.minByOrNull { kotlin.math.abs(it - days) } ?: 0

/** A size for the eye: KB under a megabyte, else MB with one decimal. */
fun sizeLabel(bytes: Long): String = when {
    bytes <= 0L -> "0 KB"
    bytes < 1_000_000L -> "${(bytes / 1000).coerceAtLeast(1)} KB"
    else -> "%.1f MB".format(bytes / 1e6)
}

/** The book is one of the app's own copies, as against a file of the user's reached through SAF. */
fun Book.isOwnCopy(application: Application): Boolean = filePath.startsWith(application.filesDir.absolutePath + File.separator)
