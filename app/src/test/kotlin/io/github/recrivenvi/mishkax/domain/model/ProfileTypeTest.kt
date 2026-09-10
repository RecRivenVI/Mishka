package io.github.recrivenvi.mishkax.domain.model

import io.github.recrivenvi.mishkax.data.database.PendingEntity
import io.github.recrivenvi.mishkax.data.database.ProfileTypeConverter
import io.github.recrivenvi.mishkax.data.repository.ImportError
import io.github.recrivenvi.mishkax.data.repository.enforceFieldValid
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileTypeTest {
    private val converter = ProfileTypeConverter()

    @Test
    fun existingTypesKeepTheirStorageNames() {
        for (name in listOf("File", "Url", "External")) {
            val type = converter.toType(name)
            assertTrue(type.isSupported)
            assertEquals(name, converter.fromType(type))
            assertEquals("\"$name\"", Json.encodeToString(type))
        }
    }

    @Test
    fun unknownTypeSurvivesStorageAndSerializationWithoutBecomingAUrl() {
        val type = converter.toType("FutureProfile")
        assertFalse(type.isSupported)
        assertFalse(Subscription(type = type, url = "https://example.org/profile").canUpdate)
        val restored = Json.decodeFromString<ProfileType>(Json.encodeToString(type))
        assertEquals("FutureProfile", converter.fromType(restored))
    }

    @Test
    fun fixedIdentityAppliesToNewAndRestoredRemoteProfiles() {
        val type = converter.toType("Ninja")
        assertTrue(type.isSupported && type.isRemote)
        assertEquals(ProfileType.NINJA_USER_AGENT, type.effectiveUserAgent(""))
        assertEquals(ProfileType.NINJA_USER_AGENT, type.effectiveUserAgent("old agent"))
        assertEquals("custom", ProfileType.Url.effectiveUserAgent(" custom "))
    }

    @Test(expected = ImportError.UnsupportedType::class)
    fun pendingUnknownTypeCannotBeApplied() {
        PendingEntity("id", "test", ProfileType("FutureProfile"), "https://example.org/profile", createdAt = 0)
            .enforceFieldValid()
    }
}
