package com.modstudio.app.patcher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PatchModuleRegistryTest {

    @Test
    fun `resolves only registered modules`() {
        val registry = PatchModuleRegistry.default

        val modules = registry.resolve(setOf("core.permissions", "missing.module"))

        assertEquals(listOf("core.permissions"), modules.map { it.id })
    }

    @Test
    fun `asset overlay is a registered universal module`() {
        val modules = PatchModuleRegistry.default.resolve(setOf("core.asset_overlay"))

        assertEquals(listOf("core.asset_overlay"), modules.map { it.id })
        PatchModuleRegistry.default.requireSupported(setOf("core.asset_overlay"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects unsupported module ids`() {
        PatchModuleRegistry.default.requireSupported(setOf("missing.module"))
    }

    @Test
    fun `app adapter registry honors version support`() {
        val adapter = object : AppAdapter {
            override val id = "test"
            override val packageNames = setOf("com.example.app")
            override fun supports(packageName: String, versionCode: Long): Boolean =
                packageName == "com.example.app" && versionCode in 10..20
        }
        val registry = AppAdapterRegistry(listOf(adapter))

        assertEquals(adapter, registry.adapterFor("com.example.app", 15))
        assertNull(registry.adapterFor("com.example.app", 21))
        assertNull(registry.adapterFor("com.other.app", 15))
    }
}
