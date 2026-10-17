package ua.acclorite.book_story.data.worker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Which issues leave the phone by themselves. */
class IssueRetentionTest {
    private val day = 24 * 60 * 60 * 1000L
    private val now = 100 * day

    @Test fun nothingLeavesWhenTheSpanIsNever() {
        assertFalse(IssueRetention.leaves(kept = false, synced = true, fetched = now - 400 * day, days = 0, now = now))
    }

    @Test fun onlySyncedIssuesOlderThanTheSpanAndNotKept() {
        assertTrue(IssueRetention.leaves(kept = false, synced = true, fetched = now - 10 * day, days = 7, now = now))
        assertFalse(IssueRetention.leaves(kept = false, synced = true, fetched = now - 3 * day, days = 7, now = now))
        assertFalse(IssueRetention.leaves(kept = true, synced = true, fetched = now - 10 * day, days = 7, now = now))
        assertFalse(IssueRetention.leaves(kept = false, synced = false, fetched = now - 10 * day, days = 7, now = now))
        assertFalse(IssueRetention.leaves(kept = false, synced = true, fetched = 0L, days = 7, now = now))
    }

    @Test fun anySpanSnapsToOneOfTheOffered() {
        assertEquals(0, keepDaysStep(0))
        assertEquals(7, keepDaysStep(10))
        assertEquals(30, keepDaysStep(40))
        assertEquals(90, keepDaysStep(365))
    }

    @Test fun sizesReadAsKilobytesOrMegabytes() {
        assertEquals("0 KB", sizeLabel(0))
        assertEquals("1 KB", sizeLabel(300))
        assertEquals("512 KB", sizeLabel(512_000))
        // the decimal mark is the device's
        assertTrue(sizeLabel(12_345_678) in setOf("12.3 MB", "12,3 MB"))
    }
}
