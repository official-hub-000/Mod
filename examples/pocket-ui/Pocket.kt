// Pocket UI — personal, experimental Android resource edits. Not made by Meta or Morphe.
// No network, injected code, changes to permissions, or changes to the package ID.
@file:Suppress("unused")

package dev.pocket.ui

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchDefinition
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.resourceXmlOrNull
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.hasResourceId
import app.morphe.patcher.xml.XmlElement
import java.security.MessageDigest
import java.util.logging.Logger

private const val APP = "com.facebook.katana"
// Optional: set this to the exact versionName from your first SCAN, then rebuild.
private const val ONLY_VERSION = ""
private val facebook = Compatibility(
    packageName = APP,
    name = "Facebook",
    description = "Experimental local resource edits. Inspect this build before making changes.",
    targets = listOf(AppTarget(version = ONLY_VERSION.ifEmpty { null }, isExperimental = true))
)

private fun stop(reason: String): Nothing = throw PatchException("Pocket: $reason")
private fun note(line: String) = Logger.getLogger("PocketUI").info("Pocket | " + line.replace('\n', ' ').replace('\r', ' '))
private fun PatchDefinition.pickOption() = stringOption(
    key = "pick", title = "Pick", default = "SCAN", required = true,
    description = "SCAN lists candidates. Use one 8-digit selection from the log to edit the original. " +
        "Use CHECK followed by a space and the same digits on the exported file to verify.",
    validator = { it.orEmpty().trim().uppercase().matches(Regex("SCAN|(?:CHECK )?[0-9]{8}")) }
)

private data class Row<T>(val key: String, val details: String, val value: T)

// A short, reproducible selector for typing on a phone. Not a signature or an authenticity check.
// Use stable locations, not mutable values, so a CHECK can find the same field after rebuilding.
private class Run(private val topic: String, pick: String?) {
    private val command = pick.orEmpty().trim().uppercase()
    val checking = command.startsWith("CHECK ")
    private val code = command.removePrefix("CHECK ")
    private val build: String

    init {
        val apk = packageMetadata
        if (apk.packageName != APP) stop("Expected the regular Android Facebook app, not Lite.")
        if (apk.versionName.isBlank() || apk.versionCode.toLongOrNull() == null) stop("Missing build information.")
        if (ONLY_VERSION.isNotEmpty() && ONLY_VERSION != apk.versionName) stop("Not the version you pinned.")
        build = "$APP|${apk.versionName}|${apk.versionCode}"
        note("$topic | BUILD | ${apk.versionName} (${apk.versionCode})")
    }

    private fun selector(key: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest("$build|$topic|$key".toByteArray())
        var n = 0L
        for (i in 0..3) n = n * 256 + (bytes[i].toInt() and 255)
        return (n % 100_000_000).toString().padStart(8, '0')
    }

    fun missing() {
        if (command != "SCAN") stop("$topic: expected resource not found. Check the input and options.")
        note("$topic | NO_MATCH | No unique eligible resource. No edit.")
    }

    fun <T> select(rows: List<Row<T>>): T? {
        val groups = rows.groupBy { selector(it.key) }
        val choices = groups.filterValues { it.size == 1 }
        if (command == "SCAN") {
            if (choices.isEmpty()) missing()
            for ((id, group) in choices.entries.take(24)) {
                val row = group.single()
                note("$topic | SCAN | $id | ${row.key} | ${row.details}")
            }
            if (choices.size > 24) note("$topic | LIMIT | First 24 results shown.")
            return null
        }
        val chosen = choices[code]?.singleOrNull()
            ?: stop("$topic: no unique match. Check the build, input, Pick and options. SCAN the original again.")
        return chosen.value
    }

    fun done(expected: Boolean) {
        if (!expected) stop("$topic: expected change not found in this resource.")
        note("$topic | ${if (checking) "CONFIRMED" else "EDIT"} | $code")
    }
}

private fun plain(value: String?): String {
    val text = value.orEmpty().trim()
    if (!text.matches(Regex("""[\p{L}\p{N}][\p{L}\p{N}\p{M} ._-]{0,31}"""))) {
        stop("Use 1–32 letters, marks, spaces, numbers, dots, _ or -. Start with a letter or number.")
    }
    return text
}

// 1. Work on an actual launcher activity or alias, not a guessed string called app_name.
private const val MARK = "pocket_ui_badge_1"
private val icons = mapOf("Keep existing" to "keep", "Teal" to "#12695D", "Indigo" to "#4C46A6", "Berry" to "#A52F61")
private fun addMark(color: String) {
    if (color !in icons.values || color == "keep") stop("Unknown badge color.")
    if (hasResourceId(ResourceType.DRAWABLE, MARK)) stop("Badge already exists. Start from the original.")
    val file = resourceFile("res/drawable/$MARK.xml", copy = false)
    if (file.exists()) stop("Badge path already in use.")
    file.parentFile?.mkdirs()
    file.writeText("""
        <vector xmlns:android="http://schemas.android.com/apk/res/android"
            android:width="48dp" android:height="48dp" android:viewportWidth="48" android:viewportHeight="48">
            <path android:fillColor="$color" android:pathData="M12,2 H36 Q46,2 46,12 V36 Q46,46 36,46 H12 Q2,46 2,36 V12 Q2,2 12,2 Z"/>
            <path android:fillColor="#FFFFFF" android:pathData="M12,13 H36 V29 L24,36 L12,29 Z"/>
            <path android:fillColor="$color" android:pathData="M15,19 H33 V22 H15 Z M15,25 H26 V28 H15 Z"/>
        </vector>
    """.trimIndent())
}

private fun checkMark(color: String): Boolean {
    val file = resourceXmlOrNull("res/drawable/$MARK.xml") ?: return false
    return file.use { xml ->
        val fill = xml.root.children("path").firstOrNull()?.attribute("android:fillColor")
        fill != null && fill.startsWith("#") && fill.takeLast(6).equals(color.drop(1), true)
    }
}

private fun XmlElement.launchFilters() = children("intent-filter").filter { f ->
    f.children("action").any { it.attribute("android:name") == "android.intent.action.MAIN" } &&
        f.children("category").any { it.attribute("android:name") == "android.intent.category.LAUNCHER" }
}

val launcherPatch = patch(
    name = "Pocket - Launcher", default = false,
    description = "Label one launcher entry with a Lab suffix. Optionally give it a colored pocket icon."
) {
    compatibleWith(facebook)
    val pick by pickOption()
    val label by stringOption(key = "label", title = "Name", default = "আমার ফিড", required = true)
    val badge by stringOption(key = "badge", title = "Icon", default = "keep", values = icons, required = true)
    execute {
        val run = Run("Launcher", pick)
        val title = plain(label) + " · Lab"
        val color = badge?.takeIf { it in icons.values } ?: stop("Choose an icon from the menu.")
        resourceXml("AndroidManifest.xml").use { manifest ->
            val app = manifest.root.children("application").singleOrNull() ?: stop("Expected one application.")
            val rows = app.children.mapNotNull { node ->
                if (node.tag != "activity" && node.tag != "activity-alias") return@mapNotNull null
                if (node.launchFilters().isEmpty()) return@mapNotNull null
                val name = node.attribute("android:name") ?: return@mapNotNull null
                val state = node.attribute("android:enabled") ?: "default"
                Row("${node.tag}:$name", "enabled=$state", node)
            }
            val entry = run.select(rows) ?: return@use
            val filters = entry.launchFilters()
            val labels = listOf(entry) + filters.filter { it.hasAttribute("android:label") }
            val badges = listOf(entry) + filters.filter { it.hasAttribute("android:icon") }
            if (!run.checking) {
                if (color != "keep") {
                    addMark(color)
                    badges.forEach { it.setAttribute("android:icon", "@drawable/$MARK") }
                    if (entry.hasAttribute("android:roundIcon")) entry.setAttribute("android:roundIcon", "@drawable/$MARK")
                }
                labels.forEach { it.setAttribute("android:label", title) }
            }
            val badgeReady = color == "keep" || (
                badges.all { it.attribute("android:icon") == "@drawable/$MARK" } &&
                (!entry.hasAttribute("android:roundIcon") || entry.attribute("android:roundIcon") == "@drawable/$MARK") &&
                (!run.checking || checkMark(color))
            )
            run.done(labels.all { it.attribute("android:label") == title } && badgeReady)
        }
    }
}

// 2 and 3. Only plain, named navigation resources. Never replace a word or a color app-wide.
private val navName = Regex("(?:^|_)(?:tabs?|tabbar|nav|navbar|navigation|shortcuts?|bookmarks?|reels?|feeds?|home|friends|groups|menu|topbar|bottombar)(?:_|$)", RegexOption.IGNORE_CASE)
private val unrelated = Regex("login|sign_in|auth|password|credential|consent|privacy|permission|security|report|delete|warning|accessibility|content_description", RegexOption.IGNORE_CASE)
private val resourceName = Regex("[A-Za-z][A-Za-z0-9_]{0,127}")
private fun navKey(key: String) = key.matches(resourceName) &&
    navName.containsMatchIn(key) && !unrelated.containsMatchIn(key)

private val locales = mapOf("Default" to "values", "বাংলা" to "values-bn", "বাংলা (BD)" to "values-bn-rBD", "English" to "values-en")
private val words = listOf("Reels", "Home", "Feeds", "Friends", "Groups", "Menu", "Videos", "রিলস", "হোম", "ফিড", "বন্ধুরা", "গ্রুপ", "মেনু", "ভিডিও").associateWith { it }

val wordPatch = patch(
    name = "Pocket - Navigation text", default = false,
    description = "Change one plain navigation string in one language. Shared uses of that resource also change."
) {
    compatibleWith(facebook)
    val pick by pickOption()
    val folder by stringOption(key = "folder", title = "Language", default = "values", values = locales, required = true)
    val original by stringOption(key = "original", title = "Current word", default = "Reels", values = words, required = true)
    val replacement by stringOption(key = "replacement", title = "New word", default = "ছোট ভিডিও", required = true)
    execute {
        val run = Run("Text", pick)
        val dir = folder?.takeIf { it in locales.values } ?: stop("Select a language.")
        val before = original?.takeIf { it in words.values } ?: stop("Choose a navigation word.")
        val after = plain(replacement)
        val file = resourceXmlOrNull("res/$dir/strings.xml") ?: return@execute run.missing()
        file.use { strings ->
            val match = if (run.checking) after else before
            val rows = strings.root.children("string").mapNotNull { node ->
                val key = node.attribute("name") ?: return@mapNotNull null
                if (!navKey(key) || node.children.isNotEmpty() || node.text != match) return@mapNotNull null
                Row("$dir/string/$key", before, node)
            }
            val node = run.select(rows) ?: return@use
            if (before == after) stop("Choose a different word.")
            if (!run.checking) node.text = after
            run.done(node.text == after)
        }
    }
}

private val themes = mapOf("Default" to "values", "Night" to "values-night")
private val shade = Regex("#[a-fA-F0-9]{6}")
private val swatch = Regex("#(?:[a-fA-F0-9]{2})?[a-fA-F0-9]{6}")
val colorPatch = patch(
    name = "Pocket - Navigation color", default = false,
    description = "Edit one literal navigation color, retaining its opacity. Does not replace the app theme."
) {
    compatibleWith(facebook)
    val pick by pickOption()
    val folder by stringOption(key = "folder", title = "Theme", default = "values", values = themes, required = true)
    val contains by stringOption(key = "contains", title = "Part of resource name", default = "tab", required = true)
    val color by stringOption(key = "shade", title = "New RGB (#RRGGBB)", default = "#12695D", required = true)
    execute {
        val run = Run("Color", pick)
        val dir = folder?.takeIf { it in themes.values } ?: stop("Select a theme.")
        val term = contains.orEmpty().trim()
        if (!term.matches(Regex("[A-Za-z0-9_]{2,48}"))) stop("Use a short name fragment, e.g. tab or nav.")
        val rgb = color.orEmpty().trim()
        if (!shade.matches(rgb)) stop("Use six RGB digits with a #, for example #12695D.")
        val file = resourceXmlOrNull("res/$dir/colors.xml") ?: return@execute run.missing()
        file.use { colors ->
            val rows = colors.root.children("color").mapNotNull { node ->
                val key = node.attribute("name") ?: return@mapNotNull null
                if (!navKey(key) || !key.contains(term, ignoreCase = true) || node.children.isNotEmpty()) return@mapNotNull null
                if (!swatch.matches(node.text)) return@mapNotNull null
                Row("$dir/color/$key", node.text, node)
            }
            val node = run.select(rows) ?: return@use
            val result = node.text.dropLast(6) + rgb.drop(1)
            if (!run.checking) {
                if (node.text.equals(result, true)) stop("Choose a different color.")
                node.text = result
            }
            run.done(node.text.equals(result, true))
        }
    }
}

// 4. An optional experiment. Dynamic tabs and server-generated feed content are not XML views.
private val likelyFile = Regex("reel|tab_bar|tabbar|tabs|shortcut|nav_bar|navbar|navigation|feed_tray|main_menu")
private val reelId = Regex("@\\+?id/(?:[a-z0-9]+_)*(?:reels?_(?:tab|shortcut|shelf|tray|row)|(?:tab|shortcut|nav|shelf|tray|row)_reels?)")
private fun eligibleId(view: XmlElement, menu: Boolean): String? {
    if (view.parent == null || (menu && view.tag != "item")) return null
    if (!menu && view.tag in setOf("merge", "include", "fragment", "layout", "data")) return null
    val id = view.attribute("android:id") ?: return null
    return id.takeIf { reelId.matches(it) && !unrelated.containsMatchIn(it) }
}

private data class Location(val path: String, val menu: Boolean, val tag: String, val id: String)

val reelsPatch = patch(
    name = "Pocket - Static Reels view", default = false,
    description = "Hide one clearly named XML tab, shortcut or shelf if present. Not a feed filter."
) {
    compatibleWith(facebook)
    val pick by pickOption()
    execute {
        val run = Run("Reels", pick)
        val paths = (listDecodableFiles("res/menu*/*.xml") + listDecodableFiles("res/layout*/*.xml"))
            .filter { likelyFile.containsMatchIn(it.substringAfterLast('/')) && !unrelated.containsMatchIn(it) }
            .sortedByDescending { "reel" in it }
        // Opening an XML file can retain a parsed document in the patcher's cache. Bound phone memory use.
        if (paths.size > 48) note("Reels | LIMIT | First 48 likely XML files only.")
        val rows = mutableListOf<Row<Location>>()
        for (path in paths.take(48)) {
            val menu = path.startsWith("res/menu")
            resourceXmlOrNull(path)?.use { xml ->
                for (view in xml.elements()) {
                    val id = eligibleId(view, menu) ?: continue
                    val where = Location(path, menu, view.tag, id)
                    rows += Row("$path:$id", view.tag, where)
                }
            }
        }
        val where = run.select(rows) ?: return@execute
        resourceXml(where.path).use { xml ->
            val node = xml.elements().filter { it.attribute("android:id") == where.id }.singleOrNull()
                ?: stop("The view ID is ambiguous.")
            if (node.tag != where.tag || eligibleId(node, where.menu) != where.id) stop("View changed. Scan again.")
            val attribute = if (where.menu) "android:visible" else "android:visibility"
            val hidden = if (where.menu) "false" else "gone"
            if (!run.checking) {
                val old = node.attribute(attribute)
                if (old != null && old != (if (where.menu) "true" else "visible")) stop("Not a simple visible view.")
                node.setAttribute(attribute, hidden)
            }
            run.done(node.attribute(attribute) == hidden)
        }
    }
}
