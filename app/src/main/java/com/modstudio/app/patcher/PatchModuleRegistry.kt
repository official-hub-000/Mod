package com.modstudio.app.patcher

class PatchModuleRegistry(
    private val modules: List<ApkEntryPatch>,
) {
    private val modulesById = modules.associateBy { it.id }

    init {
        require(modulesById.size == modules.size) { "Patch module ids must be unique" }
    }

    val supportedIds: Set<String> get() = modulesById.keys

    fun resolve(selectedIds: Set<String>): List<ApkEntryPatch> =
        selectedIds.mapNotNull { modulesById[it] }

    fun requireSupported(selectedIds: Set<String>) {
        val unsupported = selectedIds - supportedIds
        require(unsupported.isEmpty()) {
            "No patch module is registered for: ${unsupported.joinToString()}"
        }
    }

    companion object {
        val default: PatchModuleRegistry = PatchModuleRegistry(
            listOf(
                PermissionRemovalEntryPatch(),
                AssetOverlayEntryPatch(),
            ),
        )
    }
}

interface AppAdapter {
    val id: String
    val packageNames: Set<String>

    fun supports(packageName: String, versionCode: Long): Boolean

    fun entryPatches(): List<ApkEntryPatch> = emptyList()
}

class AppAdapterRegistry(
    private val adapters: List<AppAdapter>,
) {
    private val adaptersByPackage = adapters.flatMap { adapter ->
        adapter.packageNames.map { packageName -> packageName to adapter }
    }.toMap()

    fun adapterFor(packageName: String, versionCode: Long): AppAdapter? =
        adaptersByPackage[packageName]?.takeIf { it.supports(packageName, versionCode) }

    fun registeredPackageNames(): Set<String> = adaptersByPackage.keys
}
