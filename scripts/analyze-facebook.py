#!/usr/bin/env python3
"""Create a compact evidence report from an Apktool-decoded Facebook APK."""

from __future__ import annotations

import collections
import json
import pathlib
import re
import sys
import xml.etree.ElementTree as ET


GROUPS: dict[str, tuple[str, ...]] = {
    "ads": (
        r"sponsored",
        r"advertis",
        r"audiencenetwork",
        r"audience network",
        r"nativead",
        r"rewardedad",
        r"interstitial",
        r"adbreak",
        r"adunit",
        r"adplacement",
    ),
    "feed_suggestions": (
        r"suggested for you",
        r"suggested_for_you",
        r"suggested posts",
        r"suggested_posts",
        r"people you may know",
        r"peopleyoumayknow",
        r"\bpymk\b",
        r"outlier",
    ),
    "reels_watch": (
        r"\breels?\b",
        r"watch tab",
        r"watch_tab",
        r"shortform",
        r"short form",
        r"video tab",
        r"video_tab",
    ),
    "autoplay": (
        r"autoplay",
        r"auto_play",
        r"auto play",
        r"playvideo",
        r"videoautoplay",
    ),
    "video_quality": (
        r"playbackquality",
        r"playback quality",
        r"videoquality",
        r"video quality",
        r"data saver",
        r"data_saver",
        r"hdvideo",
        r"highdefinition",
        r"uploadquality",
        r"upload quality",
    ),
    "download_save": (
        r"downloadvideo",
        r"download video",
        r"savevideo",
        r"save video",
        r"mediadownload",
        r"downloadmedia",
        r"download button",
        r"save media",
    ),
    "screenshots": (
        r"flag_secure",
        r"screenshot",
        r"screen shot",
        r"screenrecord",
        r"screen record",
        r"capturedisplay",
    ),
    "analytics_tracking": (
        r"analytics",
        r"telemetry",
        r"advertisingid",
        r"advertising id",
        r"appevents",
        r"graphrequest",
        r"clienttoken",
        r"deviceid",
        r"tracking",
    ),
    "comments": (
        r"view replies",
        r"hidden comments",
        r"top fan",
        r"related groups",
        r"commentorder",
        r"comment order",
        r"comment count",
        r"comment_count",
    ),
    "messages_privacy": (
        r"read receipt",
        r"read_receipt",
        r"typing indicator",
        r"typing_indicator",
        r"active status",
        r"active_status",
        r"last active",
        r"last_active",
        r"message request",
        r"message_request",
    ),
    "notifications": (
        r"notificationchannel",
        r"notification channel",
        r"promotional",
        r"birthday",
        r"memories",
        r"trending",
        r"notification type",
        r"notification_type",
    ),
    "appearance": (
        r"dark mode",
        r"dark_mode",
        r"amoled",
        r"materialyou",
        r"material you",
        r"accentcolor",
        r"accent color",
        r"fontfamily",
        r"font family",
    ),
    "navigation": (
        r"bottomnavigation",
        r"bottom navigation",
        r"navigationbar",
        r"navigation bar",
        r"bookmark",
        r"menu",
        r"tabs",
    ),
    "media_upload": (
        r"photo quality",
        r"photo_quality",
        r"image quality",
        r"image_quality",
        r"high quality",
        r"high_quality",
        r"compression",
        r"hqphoto",
    ),
}


def local_name(tag: str) -> str:
    return tag.rsplit("}", 1)[-1]


def parse_manifest(path: pathlib.Path) -> dict:
    root = ET.parse(path).getroot()
    android_ns = "http://schemas.android.com/apk/res/android"

    def attr(node: ET.Element, name: str) -> str | None:
        return node.get(android_ns + name) or node.get(name)

    result: dict[str, object] = {
        "package": attr(root, "package"),
        "versionName": attr(root, "versionName"),
        "versionCode": attr(root, "versionCode"),
    }
    for tag in ("uses-permission", "uses-feature", "activity", "activity-alias", "service", "receiver", "provider"):
        entries = []
        for node in root.iter():
            if local_name(node.tag) != tag:
                continue
            name = attr(node, "name")
            if name:
                entries.append(name)
        result[tag] = sorted(set(entries))
    return result


def parse_strings(apktool_dir: pathlib.Path) -> list[dict[str, str]]:
    strings: list[dict[str, str]] = []
    values_dirs = sorted(apktool_dir.glob("res/values*"))
    for values_dir in values_dirs:
        if not values_dir.is_dir():
            continue
        for path in sorted(values_dir.glob("*.xml")):
            try:
                root = ET.parse(path).getroot()
            except ET.ParseError:
                continue
            for node in root:
                if local_name(node.tag) != "string":
                    continue
                name = node.get("name")
                if not name:
                    continue
                value = "".join(node.itertext()).strip()
                if value:
                    strings.append(
                        {
                            "name": name,
                            "value": value,
                            "file": str(path.relative_to(apktool_dir)),
                        }
                    )
    return strings


def scan_smali(apktool_dir: pathlib.Path) -> dict[str, dict[str, object]]:
    patterns = {
        name: re.compile("|".join(f"(?:{pattern})" for pattern in patterns), re.IGNORECASE)
        for name, patterns in GROUPS.items()
    }
    results: dict[str, dict[str, object]] = {
        name: {"matchingFiles": 0, "matchingLines": 0, "files": [], "samples": []}
        for name in GROUPS
    }
    file_counts: collections.Counter[str] = collections.Counter()
    for path in sorted(apktool_dir.glob("smali*/**/*.smali")):
        relative = str(path.relative_to(apktool_dir))
        file_counts[relative.split("/", 1)[0]] += 1
        try:
            text = path.read_text(encoding="utf-8", errors="replace")
        except OSError:
            continue
        matched_groups = []
        for name, pattern in patterns.items():
            if pattern.search(text):
                matched_groups.append(name)
        if not matched_groups:
            continue
        for name in matched_groups:
            result = results[name]
            result["matchingFiles"] += 1
            if len(result["files"]) < 40:
                result["files"].append(relative)
        for line_number, line in enumerate(text.splitlines(), 1):
            stripped = line.strip()
            if not stripped:
                continue
            for name in matched_groups:
                if not patterns[name].search(stripped):
                    continue
                result = results[name]
                result["matchingLines"] += 1
                if len(result["samples"]) < 50:
                    result["samples"].append(
                        {
                            "file": relative,
                            "line": line_number,
                            "text": stripped[:500],
                        }
                    )
    return {"groups": results, "smaliFileCounts": dict(sorted(file_counts.items()))}


def matching_strings(strings: list[dict[str, str]]) -> dict[str, list[dict[str, str]]]:
    patterns = {
        name: re.compile("|".join(f"(?:{pattern})" for pattern in patterns), re.IGNORECASE)
        for name, patterns in GROUPS.items()
    }
    matches: dict[str, list[dict[str, str]]] = {name: [] for name in GROUPS}
    for entry in strings:
        haystack = f"{entry['name']} {entry['value']}"
        for name, pattern in patterns.items():
            if pattern.search(haystack) and len(matches[name]) < 80:
                matches[name].append(entry)
    return matches


def write_report(
    output_path: pathlib.Path,
    manifest: dict,
    smali_scan: dict,
    string_matches: dict[str, list[dict[str, str]]],
) -> None:
    lines: list[str] = [
        "# Facebook source inspection report",
        "",
        "This report is generated from the exact Facebook APKM in Google Drive. It contains evidence for custom modules; it does not apply HushFacebook patches.",
        "",
        "## APK identity",
        "",
        f"- Package: `{manifest.get('package')}`",
        f"- Version: `{manifest.get('versionName')}`",
        f"- Version code: `{manifest.get('versionCode')}`",
        f"- Smali files: `{sum(smali_scan['smaliFileCounts'].values())}`",
        "",
        "## Declared permissions",
        "",
    ]
    permissions = manifest.get("uses-permission", [])
    lines.extend(f"- `{permission}`" for permission in permissions)
    if not permissions:
        lines.append("- None found")

    lines.extend(["", "## Evidence by modification area", ""])
    for name, result in smali_scan["groups"].items():
        lines.extend(
            [
                f"### {name.replace('_', ' ').title()}",
                "",
                f"- Matching smali files: **{result['matchingFiles']}**",
                f"- Matching smali lines: **{result['matchingLines']}**",
                f"- Matching string resources: **{len(string_matches[name])}**",
                "",
            ]
        )
        if result["files"]:
            lines.append("Example files:")
            lines.extend(f"- `{path}`" for path in result["files"][:20])
            lines.append("")
        if string_matches[name]:
            lines.append("Example string resources:")
            for entry in string_matches[name][:20]:
                value = entry["value"].replace("\n", " ")[:240]
                lines.append(f"- `{entry['name']}` = {value}")
            lines.append("")
        if result["samples"]:
            lines.append("Example code matches:")
            for sample in result["samples"][:12]:
                text = sample["text"].replace("\n", " ")[:300]
                lines.append(f"- `{sample['file']}:{sample['line']}` — `{text}`")
            lines.append("")

    lines.extend(
        [
            "## Component inventory",
            "",
            "### Activities",
            "",
        ]
    )
    lines.extend(f"- `{name}`" for name in manifest.get("activity", []))
    lines.extend(["", "### Services", ""])
    lines.extend(f"- `{name}`" for name in manifest.get("service", []))
    lines.extend(["", "### Receivers", ""])
    lines.extend(f"- `{name}`" for name in manifest.get("receiver", []))
    lines.extend(["", "### Providers", ""])
    lines.extend(f"- `{name}`" for name in manifest.get("provider", []))
    output_path.write_text("\n".join(lines) + "\n", encoding="utf-8")


def main() -> None:
    if len(sys.argv) != 3:
        raise SystemExit("Usage: analyze-facebook.py APKTOOL_DIR OUTPUT_DIR")
    apktool_dir = pathlib.Path(sys.argv[1]).resolve()
    output_dir = pathlib.Path(sys.argv[2]).resolve()
    output_dir.mkdir(parents=True, exist_ok=True)
    manifest_path = apktool_dir / "AndroidManifest.xml"
    if not manifest_path.is_file():
        raise SystemExit(f"Missing decoded manifest: {manifest_path}")

    manifest = parse_manifest(manifest_path)
    strings = parse_strings(apktool_dir)
    smali_scan = scan_smali(apktool_dir)
    string_matches = matching_strings(strings)

    evidence = {
        "manifest": manifest,
        "stringResourceCount": len(strings),
        "smaliFileCounts": smali_scan["smaliFileCounts"],
        "groups": smali_scan["groups"],
        "stringMatches": string_matches,
    }
    (output_dir / "facebook-evidence.json").write_text(
        json.dumps(evidence, indent=2, ensure_ascii=False) + "\n",
        encoding="utf-8",
    )
    write_report(
        output_dir / "facebook-inspection-report.md",
        manifest,
        smali_scan,
        string_matches,
    )
    (output_dir / "AndroidManifest.xml").write_bytes(manifest_path.read_bytes())


if __name__ == "__main__":
    main()
