package com.modstudio.app.data

import com.modstudio.app.model.CustomModule
import com.modstudio.app.model.PatchStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CustomModuleTest {

    @Test
    fun `permission module maps to an available custom patch for every target`() {
        val module = CustomModule(
            id = "custom.location",
            name = "Remove location",
            permissions = listOf("android.permission.ACCESS_FINE_LOCATION"),
        )

        val patch = module.toPatchDefinition()

        assertEquals("custom.location", patch.id)
        assertEquals(PatchStatus.Available, patch.status)
        assertTrue(patch.isCustom)
        assertTrue(patch.supports("games"))
        assertTrue(patch.supports("facebook"))
    }

    @Test
    fun `code only module maps to an available custom patch for every target`() {
        val module = CustomModule(
            id = "custom.code_only",
            name = "Code only",
            hasScript = true,
        )

        val patch = module.toPatchDefinition()

        assertTrue(patch.isCustom)
        assertTrue(patch.supports("games"))
        assertTrue(patch.supports("facebook"))
        assertEquals("code script", module.operationSummary())
    }

    @Test
    fun `generated ids satisfy the module id format`() {
        assertTrue(CustomModule.ID_REGEX.matches(CustomModule.newId()))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `module requires at least one operation`() {
        CustomModule(id = "custom.empty", name = "Empty")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `module rejects malformed permission names`() {
        CustomModule(
            id = "custom.bad_permission",
            name = "Bad permission",
            permissions = listOf("not a permission"),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun `module rejects duplicate permissions`() {
        CustomModule(
            id = "custom.duplicate_permission",
            name = "Duplicate permission",
            permissions = listOf(
                "android.permission.INTERNET",
                "android.permission.INTERNET",
            ),
        )
    }
}
