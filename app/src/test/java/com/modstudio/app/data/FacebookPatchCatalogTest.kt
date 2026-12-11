package com.modstudio.app.data

import app.morphe.patcher.patch.Patch
import com.modstudio.app.patcher.FileHasher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.lang.reflect.Modifier
import java.net.URLClassLoader
import java.util.jar.JarFile

class FacebookPatchCatalogTest {

    @Test
    fun `catalog ids are unique and map back to their titles`() {
        val ids = FacebookPatchCatalog.patches.map { it.id }
        assertEquals(132, ids.size)
        assertEquals(127, FacebookPatchCatalog.patches.count { it.defaultSelected })
        assertEquals(ids.size, ids.toSet().size)
        FacebookPatchCatalog.patches.forEach { patch ->
            assertEquals(patch.title, FacebookPatchCatalog.nameForId(patch.id))
            assertEquals(patch.title, FacebookPatchCatalog.upstreamPatchId(patch.id))
            assertTrue(FacebookPatchCatalog.isFacebookPatchId(patch.id))
        }
        assertEquals("core.permissions", FacebookPatchCatalog.upstreamPatchId("core.permissions"))
    }

    @Test
    fun `pinned bundle contains every cataloged patch`() {
        val bundle = File(requireNotNull(System.getProperty("facebookPatchBundle")))
        assertTrue("Missing pinned Facebook bundle at $bundle", bundle.isFile)
        assertEquals(11_372_884L, bundle.length())
        assertEquals(
            "4ada487d8d55480592fe2bfca601638f9bf953a02feee23cc4a394fe11e4ca99",
            FileHasher.sha256(bundle).lowercase().replace(":", ""),
        )
        val classNames = JarFile(bundle).use { jar ->
            jar.entries().asSequence()
                .filter { it.name.endsWith(".class") && !it.name.startsWith("META-INF/versions/") }
                .map { it.name.removeSuffix(".class").replace('/', '.') }
                .toList()
        }
        assertTrue("Facebook bundle has no class files", classNames.isNotEmpty())

        val resources = File(requireNotNull(System.getProperty("facebookPatchResources")))
        val names = mutableSetOf<String>()
        URLClassLoader(
            arrayOf(bundle.toURI().toURL(), resources.toURI().toURL()),
            Patch::class.java.classLoader,
        ).use { loader ->
            classNames.forEach { className ->
                val type = runCatching { loader.loadClass(className) }.getOrNull() ?: return@forEach
                val patches = type.fields.mapNotNull { field ->
                    if (Patch::class.java.isAssignableFrom(field.type) && Modifier.isStatic(field.modifiers)) {
                        runCatching { field.get(null) as? Patch }.getOrNull()
                    } else {
                        null
                    }
                } + type.methods.mapNotNull { method ->
                    if (Patch::class.java.isAssignableFrom(method.returnType) &&
                        method.parameterCount == 0 &&
                        Modifier.isStatic(method.modifiers)
                    ) {
                        runCatching { method.invoke(null) as? Patch }.getOrNull()
                    } else {
                        null
                    }
                }
                patches.mapNotNullTo(names) { it.name }
            }
        }

        val missing = FacebookPatchCatalog.patches.filter { it.title !in names }
        assertTrue("Facebook bundle is missing: ${missing.joinToString { it.title }}", missing.isEmpty())
        assertTrue("Expected at least 132 Facebook patches, found ${names.size}", names.size >= 132)
    }
}
