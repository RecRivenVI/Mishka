package io.github.recrivenvi.mishkax.service

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationSessionTest {
    private val session = NotificationSession<String>()
    private val service = Any()

    @Test
    fun aNewStyleSupersedesAnUpdateWaitingForPermission() {
        val published = mutableListOf<String>()
        session.begin(service, "island") {}
        val pending = session.latest!!
        session.update(service, "standard")
        val current = session.latest!!
        assertTrue(session.post(current) { published.add(current.content) })
        assertFalse(session.post(pending) { published.add(pending.content) })
        assertEquals(listOf("standard"), published)
    }

    @Test
    fun stoppedOwnerCannotOverwriteOrReleaseItsSuccessor() {
        session.begin(service, "VPN") {}
        val first = session.latest!!
        val other = Any()
        session.begin(other, "ROOT") {}
        session.end(service)
        session.update(service, "late update")
        assertFalse(session.post(first) { error("stale post") })
        val current = session.latest!!
        assertEquals("ROOT", current.content)
        session.end(other)
        assertNull(session.latest)
        assertFalse(session.post(current) { error("post after stop") })
    }

    @Test
    fun aSettingsRefreshInvalidatesEvenIdenticalContent() {
        session.begin(service, "ready") {}
        val pending = session.latest!!
        session.refresh()
        assertFalse(session.post(pending) { error("old style") })
        assertFalse(session.latest!!.foreground)
        assertEquals(pending.content, session.latest!!.content)
    }

    @Test
    fun onlyTheLastTrafficSampleIsQueued() {
        session.begin(service, "loading") {}
        repeat(100) { session.update(service, it.toString()) }
        assertTrue(session.changes.tryReceive().isSuccess)
        assertTrue(session.changes.tryReceive().isFailure)
        assertEquals("99", session.latest!!.content)
    }
}
