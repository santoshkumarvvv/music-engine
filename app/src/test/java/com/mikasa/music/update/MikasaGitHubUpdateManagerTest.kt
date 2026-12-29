package com.mikasa.music.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MikasaGitHubUpdateManagerTest {

    @Test
    fun `newer dotted version is detected`() {
        assertTrue(MikasaGitHubUpdateManager.isNewerVersion("v1.0.111", "1.0.110"))
        assertTrue(MikasaGitHubUpdateManager.isNewerVersion("1.1.0", "1.0.999"))
        assertTrue(MikasaGitHubUpdateManager.isNewerVersion("2", "1.9.9"))
    }

    @Test
    fun `same or older version is not newer`() {
        assertFalse(MikasaGitHubUpdateManager.isNewerVersion("v1.0.110", "1.0.110"))
        assertFalse(MikasaGitHubUpdateManager.isNewerVersion("1.0.109", "v1.0.110"))
        assertFalse(MikasaGitHubUpdateManager.isNewerVersion("1.0.110", "1.0.110.0"))
    }

    @Test
    fun `suffixes are ignored for the numeric comparison`() {
        assertTrue(MikasaGitHubUpdateManager.isNewerVersion("v1.0.111-beta1", "1.0.110"))
        assertFalse(MikasaGitHubUpdateManager.isNewerVersion("1.0.110+build7", "1.0.110"))
    }

    @Test
    fun `throttle interval is twelve hours`() {
        assertEquals(12L * 60L * 60L * 1000L, MikasaGitHubUpdateManager.CHECK_INTERVAL_MILLIS)
    }
}
