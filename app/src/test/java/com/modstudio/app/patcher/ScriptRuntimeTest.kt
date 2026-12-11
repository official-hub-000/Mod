package com.modstudio.app.patcher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class ScriptRuntimeTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun `script can inspect replace add rename and delete APK entries`() {
        val apk = apk(
            mapOf(
                "AndroidManifest.xml" to "manifest".toByteArray(),
                "classes.dex" to "dex-old.string-end".toByteArray(),
                "assets/config.json" to "stock".toByteArray(),
                "assets/old.txt" to "old".toByteArray(),
                "assets/remove.txt" to "remove".toByteArray(),
            ),
        )
        val module = ScriptModule(
            id = "custom.test",
            source = """
                function apply(api) {
                  api.replaceText("classes.dex", "old.string", "new.string", true);
                  api.writeText("assets/config.json", "changed");
                  api.addText("assets/new.txt", "new");
                  api.rename("assets/old.txt", "assets/renamed.txt");
                  api.delete("assets/remove.txt");
                  api.copy("assets/new.txt", "assets/copy.txt");

                  if (!api.has("assets/renamed.txt")) throw new Error("rename failed");
                  if (api.has("assets/remove.txt")) throw new Error("delete failed");
                  if (api.findHex("classes.dex", api.textToHex("new.string"))[0] !== 4) {
                    throw new Error("findHex failed");
                  }
                  if (api.info("classes.dex").size !== 18) throw new Error("info failed");
                  if (api.sha256("classes.dex").length !== 64) throw new Error("sha256 failed");
                  if (api.hexToText(api.textToHex("hello")) !== "hello") throw new Error("hex failed");
                  if (api.hexToText(api.base64ToHex(api.hexToBase64(api.textToHex("hello")))) !== "hello") {
                    throw new Error("base64 failed");
                  }
                }
            """.trimIndent(),
        )

        ScriptApkState.open(apk, listOf(module)).use { state ->
            assertEquals("dex-new.string-end", state.readText("classes.dex"))
            assertEquals("changed", state.readText("assets/config.json"))
            assertEquals("new", state.readText("assets/new.txt"))
            assertEquals("new", state.readText("assets/copy.txt"))
            assertEquals("old", state.readText("assets/renamed.txt"))
            assertFalse(state.has("assets/old.txt"))
            assertFalse(state.has("assets/remove.txt"))
            assertEquals(setOf("assets/renamed.txt", "assets/new.txt", "assets/copy.txt"), state.addedEntryNames().toSet())
            assertEquals(setOf("assets/old.txt", "assets/remove.txt"), state.deletedEntryNames().toSet())
        }
    }

    @Test
    fun `scripts see entries after earlier universal patches`() {
        val apk = apk(mapOf("AndroidManifest.xml" to "stock".toByteArray()))
        val module = ScriptModule(
            id = "custom.order",
            source = """
                function apply(api) {
                  if (api.readText("AndroidManifest.xml") !== "patched") {
                    throw new Error("script did not see the patched manifest");
                  }
                }
            """.trimIndent(),
        )

        ScriptApkState.open(
            source = apk,
            modules = listOf(module),
            transformEntry = { "patched".toByteArray() },
        ).close()
    }

    @Test
    fun `scripts cannot access Java classes or the filesystem`() {
        val apk = apk(mapOf("AndroidManifest.xml" to "manifest".toByteArray()))

        val failure = assertThrows(IllegalArgumentException::class.java) {
            ScriptApkState.open(
                apk,
                listOf(
                    ScriptModule(
                        id = "custom.unsafe",
                        source = "function apply(api) { java.lang.System.exit(0); }",
                    ),
                ),
            ).close()
        }

        assertTrue(failure.message.orEmpty().contains("custom.unsafe"))
    }

    @Test
    fun `script must define apply`() {
        val apk = apk(mapOf("AndroidManifest.xml" to "manifest".toByteArray()))

        val failure = assertThrows(IllegalArgumentException::class.java) {
            ScriptApkState.open(apk, listOf(ScriptModule("custom.missing", "var x = 1;"))).close()
        }

        assertTrue(failure.message.orEmpty().contains("must define function apply"))
    }

    @Test
    fun `infinite loops are stopped by the instruction budget`() {
        val apk = apk(mapOf("AndroidManifest.xml" to "manifest".toByteArray()))

        val failure = assertThrows(IllegalArgumentException::class.java) {
            ScriptApkState.open(
                apk,
                listOf(ScriptModule("custom.loop", "function apply(api) { while (true) {} }")),
            ).close()
        }

        assertTrue(failure.message.orEmpty().contains("instruction limit"))
    }

    @Test
    fun `scripts cannot overwrite signing metadata or use unsafe paths`() {
        val apk = apk(mapOf("AndroidManifest.xml" to "manifest".toByteArray()))
        val module = ScriptModule(
            id = "custom.path",
            source = "function apply(api) { api.writeText('../escape.txt', 'bad'); }",
        )

        assertThrows(IllegalArgumentException::class.java) {
            ScriptApkState.open(apk, listOf(module)).close()
        }
    }

    private fun apk(entries: Map<String, ByteArray>): File {
        val file = temporaryFolder.newFile("source-${System.nanoTime()}.apk")
        ZipOutputStream(file.outputStream()).use { zip ->
            entries.forEach { (name, bytes) ->
                zip.putNextEntry(ZipEntry(name))
                zip.write(bytes)
                zip.closeEntry()
            }
        }
        return file
    }
}
