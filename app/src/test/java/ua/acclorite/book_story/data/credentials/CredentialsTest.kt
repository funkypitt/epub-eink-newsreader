/*
 * Book's Story — free and open-source Material You eBook reader.
 * Copyright (C) 2024-2026 Acclorite
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ua.acclorite.book_story.data.credentials

import org.junit.Assert.assertEquals
import org.junit.Test

/** The credentials file is named after the app that exports it (org.json is not on the JVM test class path: the format itself is exercised on the phone). */
class CredentialsTest {

    @Test
    fun exportIsNamedAfterTheApp() {
        assertEquals("magazine-reader-credentials.json", Credentials.FILE_NAME)
        assertEquals("magazine-reader", Credentials.SECTION)
    }
}
