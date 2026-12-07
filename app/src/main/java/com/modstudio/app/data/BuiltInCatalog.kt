package com.modstudio.app.data

import com.modstudio.app.model.AppTarget
import com.modstudio.app.model.PatchCategory
import com.modstudio.app.model.PatchDefinition
import com.modstudio.app.model.PatchStatus
import com.modstudio.app.model.TargetCategory
import com.modstudio.app.model.TargetStatus

object BuiltInCatalog {

    val targets = listOf(
        AppTarget(
            id = "instagram",
            name = "Instagram",
            packageNames = setOf("com.instagram.android"),
            category = TargetCategory.Social,
            accent = 0xFFE1306C,
            monogram = "Ig",
            status = TargetStatus.Planned,
            tagline = "A cleaner, quieter Instagram",
            description = "Planned feed controls, media tools, privacy switches, and appearance options. Exact patch support will depend on the installed Instagram version.",
        ),
        AppTarget(
            id = "facebook",
            name = "Facebook",
            packageNames = setOf("com.facebook.katana"),
            category = TargetCategory.Social,
            accent = 0xFF1877F2,
            monogram = "f",
            status = TargetStatus.Experimental,
            tagline = "Make Facebook work for you",
            description = "Universal permission and asset patches are available now, including split-APK bundles. Facebook-specific feed, ad, media, privacy, and appearance modules are being implemented for exact supported versions.",
        ),
        AppTarget(
            id = "threads",
            name = "Threads",
            packageNames = setOf("com.instagram.barcelona"),
            category = TargetCategory.Social,
            accent = 0xFF8B5CF6,
            monogram = "Th",
            status = TargetStatus.Planned,
            tagline = "Less noise, more conversations",
            description = "Planned recommendation controls, interface cleanup, and media tools for compatible Threads releases.",
        ),
        AppTarget(
            id = "x",
            name = "X / Twitter",
            packageNames = setOf("com.twitter.android"),
            category = TargetCategory.Social,
            accent = 0xFF38BDF8,
            monogram = "X",
            status = TargetStatus.Planned,
            tagline = "Your timeline, your rules",
            description = "Planned timeline controls, ad and recommendation filters, media tools, and appearance patches for supported versions.",
        ),
        AppTarget(
            id = "games",
            name = "Games & other apps",
            packageNames = emptySet(),
            category = TargetCategory.Games,
            accent = 0xFFF59E0B,
            monogram = "G",
            status = TargetStatus.Experimental,
            tagline = "A universal starting point",
            description = "Use universal permission removal and safe assets/ overlays on any APK. Engine-specific game adapters and gameplay-neutral tweaks are on the roadmap.",
        ),
    )

    val patches = listOf(
        PatchDefinition(
            id = "core.permissions",
            targetIds = setOf("*"),
            title = "Permission remover",
            description = "Remove permissions declared in the APK manifest. Choose only permissions you understand; removing a required permission can break the app.",
            category = PatchCategory.Privacy,
            status = PatchStatus.Available,
            compatibilityNote = "Works on binary Android manifests on API 26+ outputs. It does not change runtime permission behavior.",
            restartRequired = true,
        ),

        PatchDefinition(
            id = "core.asset_overlay",
            targetIds = setOf("*"),
            title = "Asset overlay",
            description = "Replace or add files under assets/ from a ZIP you choose. DEX code, AndroidManifest.xml, and resources are not touched.",
            category = PatchCategory.Gaming,
            status = PatchStatus.Available,
            compatibilityNote = "Overlay ZIP entries must use safe assets/... paths. Large or malformed overlays are rejected.",
            restartRequired = true,
        ),

        PatchDefinition(
            id = "instagram.feed_cleanup",
            targetIds = setOf("instagram"),
            title = "Feed cleanup",
            description = "Hide suggested posts, recommendation modules, and other feed interruptions.",
            category = PatchCategory.Interface,
            status = PatchStatus.Planned,
        ),
        PatchDefinition(
            id = "instagram.ad_controls",
            targetIds = setOf("instagram"),
            title = "Ad & sponsored content controls",
            description = "Filter sponsored and promoted items from supported surfaces.",
            category = PatchCategory.Social,
            status = PatchStatus.Planned,
        ),
        PatchDefinition(
            id = "instagram.media_tools",
            targetIds = setOf("instagram"),
            title = "Media saving tools",
            description = "Add save and download actions for media where the app exposes the required data.",
            category = PatchCategory.Media,
            status = PatchStatus.Planned,
        ),
        PatchDefinition(
            id = "instagram.appearance",
            targetIds = setOf("instagram"),
            title = "Appearance controls",
            description = "Theme, layout density, and navigation appearance options.",
            category = PatchCategory.Interface,
            status = PatchStatus.Planned,
        ),

        PatchDefinition(
            id = "facebook.feed_cleanup",
            targetIds = setOf("facebook"),
            title = "Feed & reel cleanup",
            description = "Reduce suggested, sponsored, and autoplay interruptions on supported screens.",
            category = PatchCategory.Interface,
            status = PatchStatus.Planned,
        ),
        PatchDefinition(
            id = "facebook.media_tools",
            targetIds = setOf("facebook"),
            title = "Media saving tools",
            description = "Save supported photos, videos, and reels from inside the patched app.",
            category = PatchCategory.Media,
            status = PatchStatus.Planned,
        ),
        PatchDefinition(
            id = "facebook.privacy_controls",
            targetIds = setOf("facebook"),
            title = "Privacy controls",
            description = "Version-specific privacy switches and tracking surface controls.",
            category = PatchCategory.Privacy,
            status = PatchStatus.Planned,
        ),
        PatchDefinition(
            id = "facebook.hide_ads",
            targetIds = setOf("facebook"),
            title = "Hide ads and sponsored posts",
            description = "Independently filter sponsored and promoted feed items on supported Facebook builds.",
            category = PatchCategory.Social,
            status = PatchStatus.Planned,
        ),
        PatchDefinition(
            id = "facebook.hide_reels",
            targetIds = setOf("facebook"),
            title = "Hide Reels",
            description = "Remove Reels entries from the feed and navigation where the version exposes stable hooks.",
            category = PatchCategory.Interface,
            status = PatchStatus.Planned,
        ),
        PatchDefinition(
            id = "facebook.hide_stories",
            targetIds = setOf("facebook"),
            title = "Hide Stories",
            description = "Hide the Stories tray and story shortcuts without changing messaging or account data.",
            category = PatchCategory.Interface,
            status = PatchStatus.Planned,
        ),
        PatchDefinition(
            id = "facebook.hide_suggested",
            targetIds = setOf("facebook"),
            title = "Hide suggested content",
            description = "Filter suggested posts, recommended videos, and other algorithmic feed interruptions.",
            category = PatchCategory.Interface,
            status = PatchStatus.Planned,
        ),
        PatchDefinition(
            id = "facebook.menu_cleanup",
            targetIds = setOf("facebook"),
            title = "Menu and section cleanup",
            description = "Choose which navigation destinations and sections such as Marketplace, Groups, or Watch are hidden.",
            category = PatchCategory.Interface,
            status = PatchStatus.Planned,
        ),
        PatchDefinition(
            id = "facebook.appearance",
            targetIds = setOf("facebook"),
            title = "Appearance controls",
            description = "Version-specific theme, accent, layout density, and interface customization.",
            category = PatchCategory.Interface,
            status = PatchStatus.Planned,
        ),

        PatchDefinition(
            id = "threads.feed_cleanup",
            targetIds = setOf("threads"),
            title = "Timeline cleanup",
            description = "Hide recommended posts and unwanted timeline modules.",
            category = PatchCategory.Interface,
            status = PatchStatus.Planned,
        ),
        PatchDefinition(
            id = "threads.media_tools",
            targetIds = setOf("threads"),
            title = "Media saving tools",
            description = "Add save actions for supported Threads media.",
            category = PatchCategory.Media,
            status = PatchStatus.Planned,
        ),

        PatchDefinition(
            id = "x.timeline_controls",
            targetIds = setOf("x"),
            title = "Timeline controls",
            description = "Filter recommended posts, topics, and trend modules on supported screens.",
            category = PatchCategory.Social,
            status = PatchStatus.Planned,
        ),
        PatchDefinition(
            id = "x.media_tools",
            targetIds = setOf("x"),
            title = "Media saving tools",
            description = "Save supported images and videos from the timeline and post menus.",
            category = PatchCategory.Media,
            status = PatchStatus.Planned,
        ),
        PatchDefinition(
            id = "x.appearance",
            targetIds = setOf("x"),
            title = "Appearance controls",
            description = "Layout density, navigation, and theme options.",
            category = PatchCategory.Interface,
            status = PatchStatus.Planned,
        ),

        PatchDefinition(
            id = "games.engine_asset_adapter",
            targetIds = setOf("games"),
            title = "Engine-aware asset adapter",
            description = "Per-engine validation and mapping for game-specific asset packs, built on top of the universal assets/ overlay.",
            category = PatchCategory.Gaming,
            status = PatchStatus.Planned,
        ),
        PatchDefinition(
            id = "games.localization",
            targetIds = setOf("games"),
            title = "Localization override",
            description = "Version-specific text and localization packs for supported games.",
            category = PatchCategory.Gaming,
            status = PatchStatus.Planned,
        ),
        PatchDefinition(
            id = "games.graphics_preset",
            targetIds = setOf("games"),
            title = "Graphics preset adapter",
            description = "Per-game graphics configuration for supported engines and versions.",
            category = PatchCategory.Gaming,
            status = PatchStatus.Planned,
        ),
        PatchDefinition(
            id = "games.controller_hints",
            targetIds = setOf("games"),
            title = "Controller hints",
            description = "Add controller guidance to games that expose supported UI hooks.",
            category = PatchCategory.Gaming,
            status = PatchStatus.Planned,
        ),
    )

    fun target(id: String): AppTarget? = targets.firstOrNull { it.id == id }

    fun patchesFor(targetId: String): List<PatchDefinition> =
        patches.filter { it.supports(targetId) }

    fun availablePatchesFor(targetId: String): List<PatchDefinition> =
        patchesFor(targetId).filter { it.status == PatchStatus.Available }
}
