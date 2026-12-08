#!/usr/bin/env python3
"""Extract compact smali targets for custom Facebook patches."""

from __future__ import annotations

import json
import pathlib
import re
import sys


TARGETS: dict[str, tuple[str, ...]] = {
    "ads_screenshot": ("AdsScreenshotDetector", "fbacpscreenshot"),
    "audience_network": ("AudienceNetwork",),
    "analytics_upload": ("Analytics2UploadService", "AlarmBasedUploadService", "GooglePlayUploadService", "OneFabricUploadAlarmReceiver"),
    "install_tracking": ("GooglePlayInstallReferer", "AppInstallTracker", "AppInstallService", "InstallReferrerProvider"),
    "pymk": ("PeopleYouMayKnow", "pymk"),
    "suggested": ("SuggestedForYou", "suggested_for_you", "suggested_section"),
    "reels_tab": ("ReelsTab", "REELS_TAB", "reels-keyword"),
    "watch_tab": ("WatchTabFragment", "WatchNavigationBar", "WatchEntryPoint"),
    "autoplay": ("autoplay", "AUTO_PLAY", "AutoPlay"),
    "video_quality": ("videoUploadQuality", "playbackQuality", "DATA_SAVER", "data_saver"),
    "download": ("MediaFileDownloader", "DownloadVideoUtils", "FbShortsMenuDownloadUtil", "MediaDownloadManager"),
    "read_receipts": ("read_receipts_settings_params", "ReadReceiptsSettings", "read_receipt"),
    "typing": ("typing_indicator_list_by_thread", "TypingIndicator"),
    "active_status": ("active_status",),
    "notifications": ("BirthdayComposerAttachmentComponent", "CELEBRANT_BIRTHDAY_STORY", "trending_topics", "memories"),
    "theme": ("force_theme_mode", "DarkModeDebugReceiver", "MaterialYou", "AMOLED"),
    "navigation": ("bookmarks_menu", "TabShortcutCreator", "FbMainActivity"),
    "compression": ("use_compression", "MediaUploadVideoTranscodeHandler", "lowRamBundleLowerUploadQuality"),
    "direct_install": ("DirectInstallAppDetails", "InstallNotificationService", "ProgressService"),
    "telemetry": ("Profilo", "MqttAnalytics", "Pando", "Telemetry"),
}


def class_and_methods(lines: list[str]) -> list[str]:
    result = []
    for line in lines:
        stripped = line.strip()
        if stripped.startswith((".class ", ".super ", ".method ", ".field ")):
            result.append(stripped)
    return result


def main() -> None:
    if len(sys.argv) != 3:
        raise SystemExit("Usage: extract-facebook-targets.py APKTOOL_DIR OUTPUT_DIR")
    apktool_dir = pathlib.Path(sys.argv[1]).resolve()
    output_dir = pathlib.Path(sys.argv[2]).resolve()
    output_dir.mkdir(parents=True, exist_ok=True)
    patterns = {
        name: re.compile("|".join(re.escape(term) for term in terms), re.IGNORECASE)
        for name, terms in TARGETS.items()
    }
    results: dict[str, object] = {}
    report: list[str] = [
        "# Facebook custom patch targets",
        "",
        "Compact class/method/string evidence extracted from the decoded Facebook APK for direct custom patching.",
        "",
    ]
    for group, pattern in patterns.items():
        matches = []
        for path in sorted(apktool_dir.glob("smali*/**/*.smali")):
            try:
                lines = path.read_text(encoding="utf-8", errors="replace").splitlines()
            except OSError:
                continue
            hit_lines = [(i, line.strip()) for i, line in enumerate(lines, 1) if pattern.search(line)]
            if not hit_lines:
                continue
            matches.append(
                {
                    "file": str(path.relative_to(apktool_dir)),
                    "classAndMethods": class_and_methods(lines),
                    "hits": [{"line": i, "text": text[:600]} for i, text in hit_lines[:120]],
                }
            )
            if len(matches) >= 120:
                break
        results[group] = matches
        report.extend([f"## {group}", "", f"- Matching files captured: **{len(matches)}**", ""])
        for match in matches:
            report.append(f"### `{match['file']}`")
            report.append("")
            for declaration in match["classAndMethods"][:80]:
                report.append(f"- `{declaration}`")
            if match["classAndMethods"]:
                report.append("")
            report.append("Matches:")
            for hit in match["hits"][:40]:
                report.append(f"- Line {hit['line']}: `{hit['text']}`")
            report.append("")
    (output_dir / "facebook-patch-targets.json").write_text(
        json.dumps(results, indent=2, ensure_ascii=False) + "\n",
        encoding="utf-8",
    )
    (output_dir / "facebook-patch-targets.md").write_text("\n".join(report) + "\n", encoding="utf-8")


if __name__ == "__main__":
    main()
