package io.github.recrivenvi.mishkax.platform.privileged

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class PrivilegedNetworkSessionTest {
    private val rules = FakeOperations()
    private var journal = ByteArray(0)
    private fun session(
        uid: Int = UID,
        boot: Int = BOOT,
        authorizer: Authorizer = Authorizer.Root,
        save: (ByteArray) -> Unit = { journal = it.copyOf() },
    ) = PrivilegedNetworkSession(rules, XmsfRecoveryStore(uid, boot, journal, save), authorizer)

    @Test
    fun normalRestorationRespectsTheOriginalChainAndDisarmsRecovery() {
        for (authorizer in listOf(Authorizer.Root, Authorizer.Shizuku)) {
            for (enabled in listOf(true, false)) {
                rules.chain = enabled
                val session = session(authorizer = authorizer)
                assertTrue(session.beginWindow())
                assertFalse(rules.allow!!)
                assertTrue(rules.chain!!)
                assertEquals(XmsfRecoveryRecord(authorizer, enabled), XmsfRecoveryStore.decode(journal, UID, BOOT))
                assertTrue(session.restore())
                assertEquals(enabled, rules.chain)
                assertTrue(rules.allow!!)
                assertNull(XmsfRecoveryStore.decode(journal, UID, BOOT))
            }
        }
    }

    @Test
    fun preexistingDenyBelongsToAnotherOwner() {
        for (enabled in listOf(true, false)) {
            rules.allow = false
            rules.chain = enabled
            val session = session()
            assertTrue(session.beginWindow())
            assertTrue(session.restore())
            assertTrue(session.close())
            assertFalse(rules.allow!!)
            assertEquals(enabled, rules.chain)
            assertEquals(0, rules.writes)
            assertTrue(journal.isEmpty())
        }
    }

    @Test
    fun unknownRulesDoNotTriggerWrites() {
        rules.allow = null
        assertFalse(session().beginWindow())
        rules.allow = true
        rules.chain = null
        assertFalse(session().beginWindow())
        assertEquals(0, rules.writes)
    }

    @Test
    fun crashBetweenUpdatesDoesNotUndoALaterExternalDeny() {
        val first = session()
        assertTrue(first.beginWindow())
        assertTrue(first.restore())
        val writes = rules.writes
        rules.allow = false
        rules.chain = true
        assertTrue(session().restore())
        assertEquals(writes, rules.writes)
        assertFalse(rules.allow!!)
        assertTrue(rules.chain!!)
    }

    @Test
    fun helperDeathDuringAWindowCanBeRecoveredByTheOtherBackend() {
        assertTrue(session().beginWindow())
        assertTrue(session(authorizer = Authorizer.Shizuku).restore())
        assertTrue(rules.allow!!)
        assertFalse(rules.chain!!)
        assertNull(XmsfRecoveryStore.decode(journal, UID, BOOT))
    }

    @Test
    fun staleOrTruncatedRecordsCannotUndoOtherRules() {
        assertTrue(session().beginWindow())
        val writes = rules.writes
        assertTrue(session(boot = BOOT + 1).restore())
        assertTrue(session(uid = UID + 1).restore())
        journal = journal.copyOf(7)
        assertTrue(session().restore())
        assertEquals(writes, rules.writes)
    }

    @Test
    fun failedJournalWriteLeavesFirewallUntouched() {
        val session = session { throw IOException("disk full") }
        assertTrue(runCatching { session.beginWindow() }.exceptionOrNull() is IOException)
        assertEquals(0, rules.writes)
    }

    @Test
    fun failedChainSetupRollsBackOnlyTheNewDeny() {
        rules.failEnable = true
        val session = session()
        assertFalse(session.beginWindow())
        assertTrue(rules.allow!!)
        assertFalse(rules.chain!!)
        assertNull(XmsfRecoveryStore.decode(journal, UID, BOOT))
    }

    @Test
    fun ownerDeathRestoresAndRejectsLateRequests() {
        val session = session()
        assertTrue(session.beginWindow())
        assertFalse(session.beginWindow())
        assertTrue(session.close())
        assertTrue(rules.allow!!)
        assertFalse(rules.chain!!)
        val writes = rules.writes
        assertFalse(session.beginWindow())
        assertFalse(session.restore())
        assertTrue(session.close())
        assertEquals(writes, rules.writes)
    }

    @Test
    fun failedRestoreKeepsTheRecordForARetry() {
        val session = session()
        assertTrue(session.beginWindow())
        rules.failRestore = true
        assertFalse(session.close())
        assertFalse(session.beginWindow())
        assertEquals(Authorizer.Root, XmsfRecoveryStore.decode(journal, UID, BOOT)?.authorizer)
        rules.failRestore = false
        assertTrue(session.close())
        assertTrue(rules.allow!!)
        assertFalse(rules.chain!!)
    }

    @Test
    fun unknownChainDuringRecoveryDoesNotOverwriteItOrLeaveAStaleUidClaim() {
        val session = session()
        assertTrue(session.beginWindow())
        rules.chain = null
        assertFalse(session.restore())
        assertTrue(rules.allow!!)
        assertNull(rules.chain)
        assertNull(XmsfRecoveryStore.decode(journal, UID, BOOT))
    }

    @Test
    fun anotherProgramRestoringTheUidEndsOurOwnership() {
        val session = session()
        assertTrue(session.beginWindow())
        rules.allow = true
        val writes = rules.writes
        assertTrue(session.restore())
        assertEquals(writes, rules.writes)
        assertTrue(rules.chain!!)
        assertNull(XmsfRecoveryStore.decode(journal, UID, BOOT))
    }

    private class FakeOperations : PrivilegedOperations {
        var allow: Boolean? = true
        var chain: Boolean? = false
        var failEnable = false
        var failRestore = false
        var writes = 0

        override fun isPackageFirewallChainEnabled(): Boolean? = chain
        override fun isPackageNetworkingEnabled(uid: Int): Boolean? = allow

        override fun setPackageFirewallChainEnabled(enabled: Boolean): Boolean {
            writes++
            if (enabled && failEnable) return false
            chain = enabled
            return true
        }

        override fun setPackageNetworkingEnabled(uid: Int, enabled: Boolean): Boolean {
            writes++
            if (enabled && failRestore) return false
            allow = enabled
            return true
        }
    }

    private companion object {
        const val UID = 10_194
        const val BOOT = 11
    }
}
