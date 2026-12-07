package com.modstudio.app.data

import com.modstudio.app.model.PatchStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BuiltInCatalogTest {

    @Test
    fun `universal permission patch is available for every target`() {
        BuiltInCatalog.targets.forEach { target ->
            val available = BuiltInCatalog.availablePatchesFor(target.id)
            assertTrue(
                "${target.name} is missing the permission remover",
                available.any { it.id == "core.permissions" },
            )
        }
    }

    @Test
    fun `games expose permission and asset overlay patches`() {
        val available = BuiltInCatalog.availablePatchesFor("games").map { it.id }.toSet()
        assertTrue("core.permissions" in available)
        assertTrue("core.asset_overlay" in available)
    }

    @Test
    fun `planned patches are never exposed as available`() {
        BuiltInCatalog.patches.forEach { patch ->
            if (patch.status == PatchStatus.Planned) {
                assertFalse(
                    "${patch.id} must not be in the available list",
                    BuiltInCatalog.availablePatchesFor(patch.targetIds.first()).any { it.id == patch.id },
                )
            }
        }
    }

    @Test
    fun `social targets reject unrelated packages and games accept any package`() {
        val instagram = requireNotNull(BuiltInCatalog.target("instagram"))
        val games = requireNotNull(BuiltInCatalog.target("games"))

        assertTrue(instagram.accepts("com.instagram.android"))
        assertFalse(instagram.accepts("com.facebook.katana"))
        assertTrue(games.accepts("com.example.game"))
    }

    @Test
    fun `catalog target ids are unique`() {
        val ids = BuiltInCatalog.targets.map { it.id }
        assertEquals(ids.size, ids.distinct().size)
    }
}
