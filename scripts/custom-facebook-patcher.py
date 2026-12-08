#!/usr/bin/env python3
"""Apply direct custom modifications to an Apktool-decoded Facebook APK."""

from __future__ import annotations

import json
import pathlib
import re
import sys
import xml.etree.ElementTree as ET


ANDROID_NS = "http://schemas.android.com/apk/res/android"
ET.register_namespace("android", ANDROID_NS)

REMOVE_PERMISSIONS = {
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "com.google.android.gms.permission.AD_ID",
}

DISABLE_COMPONENT_PATTERNS = (
    "com.facebook.ads.",
    "com.facebook.audiencenetwork.",
    "com.facebook.analytics2.",
    "com.facebook.profilo.upload.",
    "com.facebook.googleplay.GooglePlayInstallReferer",
    "com.facebook.feed.platformads.AppInstall",
    "com.facebook.katana.provider.InstallReferrerProvider",
    "com.facebook.directinstall.",
    "com.facebook.push.adm.",
    "com.amazon.device.messaging",
    "com.facebook.battery.monitor.",
    "com.facebook.glc.",
    "com.facebook.startup.appwarmer.KeepWarmReceiver",
    "com.facebook.katana.crossapp.warmup.ReelWarmupBroadcastReceiver",
    "com.facebook.katana.urimap.warmstart.WarmStartBroadcastReceiver",
    "com.facebook.fbshorts.appwidget.",
    "com.facebook.notifications.appwidget.",
    "com.google.android.datatransport.runtime.",
)

BOOLEAN_FALSE_METHODS = (
    ("Lcom/facebook/ads/AdsScreenshotDetector;", "A00", "(LX/0Awl;)Z"),
    ("Lcom/facebook/ads/screenshot/AdsScreenshotController;", "A00", "(LX/0Awl;)Z"),
    ("LX/0XZn;", "A1F", "()Z"),
    ("LX/0ZTO;", "A1F", "()Z"),
)

NULL_OBJECT_METHODS = (
    ("LX/0XZl;", "render", "(LX/02Jt;)LX/01Hf;"),
    ("LX/0XZn;", "A16", "(LX/01QY;)LX/01Hf;"),
    ("LX/0Z7A;", "render", "(LX/02Jt;)LX/01Hf;"),
    ("LX/0ZT3;", "A16", "(LX/01QY;)LX/01Hf;"),
    ("LX/0ZTO;", "A16", "(LX/01QY;)LX/01Hf;"),
    ("LX/0ZV8;", "A16", "(LX/01QY;)LX/01Hf;"),
    ("LX/0Z7O;", "render", "(LX/02Jt;)LX/01Hf;"),
    ("LX/0Z7P;", "render", "(LX/02Jt;)LX/01Hf;"),
)

MODULES = [
    (1, "Strip advertising permissions", "applied"),
    (2, "Disable Audience Network", "applied"),
    (3, "Hide sponsored feed posts", "unsupported"),
    (4, "Block ad screenshot telemetry", "applied"),
    (5, "Block ad prefetch and background downloads", "partial"),
    (6, "Disable app-install tracking and referrer collection", "applied"),
    (7, "Disable analytics upload services", "applied"),
    (8, "Disable crash and error-report uploads", "partial"),
    (9, "Disable Profilo, MQTT, and Pando telemetry", "partial"),
    (10, "Remove Google/Firebase analytics components", "partial"),
    (11, "Hide Suggested for you posts", "unsupported"),
    (12, "Hide People you may know", "unsupported"),
    (13, "Hide suggested groups", "unsupported"),
    (14, "Hide suggested Pages", "unsupported"),
    (15, "Hide Reels cards in the feed", "unsupported"),
    (16, "Hide the Stories tray", "unsupported"),
    (17, "Hide the Create story card", "unsupported"),
    (18, "Keep feed scroll position", "unsupported"),
    (19, "Disable automatic feed refresh", "unsupported"),
    (20, "Prefer chronological feed", "unsupported"),
    (21, "Remove the Reels tab", "unsupported"),
    (22, "Remove the Watch tab", "unsupported"),
    (23, "Disable feed video autoplay", "unsupported"),
    (24, "Disable Reels autoplay", "unsupported"),
    (25, "Force HD video playback", "unsupported"),
    (26, "Disable Data Saver", "unsupported"),
    (27, "Enable background audio", "unsupported"),
    (28, "Enable picture-in-picture for all videos", "unsupported"),
    (29, "Force full-screen Reels and video", "unsupported"),
    (30, "Disable video prefetch and caching", "unsupported"),
    (31, "Enable a video download button", "unsupported"),
    (32, "Enable photo download on long press", "unsupported"),
    (33, "Download profile photos in full resolution", "unsupported"),
    (34, "Copy post text", "unsupported"),
    (35, "Copy comment text", "unsupported"),
    (36, "Open media in an external player", "unsupported"),
    (37, "Extract or copy the media URL", "unsupported"),
    (38, "Preserve original Reels audio and block AI dubs", "unsupported"),
    (39, "Disable photo compression", "unsupported"),
    (40, "Disable video compression", "unsupported"),
    (41, "Force highest upload quality", "unsupported"),
    (42, "Preserve original audio on upload", "unsupported"),
    (43, "Allow screenshots everywhere", "applied"),
    (44, "Disable screenshot detection", "applied"),
    (45, "Hide typing indicators", "unsupported"),
    (46, "Hide active status", "unsupported"),
    (47, "Suppress read receipts", "unsupported"),
    (48, "Suppress story seen receipts", "unsupported"),
    (49, "Remove contacts permission and sync", "skipped_by_user"),
    (50, "Remove calendar permission", "skipped_by_user"),
    (51, "Block birthday notifications", "unsupported"),
    (52, "Block memories notifications", "unsupported"),
    (53, "Block trending notifications", "unsupported"),
    (54, "Block promotional notifications", "unsupported"),
    (55, "Disable notification badges", "unsupported"),
    (56, "Force dark mode", "unsupported"),
    (57, "AMOLED black theme", "unsupported"),
    (58, "Custom accent colour", "unsupported"),
    (59, "Custom font", "unsupported"),
    (60, "Compact feed spacing", "unsupported"),
    (61, "Hide bottom-navigation labels", "unsupported"),
    (62, "Hide the top search bar", "unsupported"),
    (63, "Disable Play Store updates", "unsupported"),
    (64, "Clone install under a custom package and name", "applied"),
    (65, "Remove Amazon ADM integration", "applied"),
    (66, "Disable Facebook login/SSO services", "unsupported"),
    (67, "Disable app widgets and shortcuts", "applied"),
    (68, "Disable battery and Wi-Fi monitoring", "applied"),
    (69, "Disable keep-warm and background receivers", "applied"),
    (70, "Disable direct-install services", "applied"),
]


def local_name(tag: str) -> str:
    return tag.rsplit("}", 1)[-1]


def patch_manifest(path: pathlib.Path, package: str, label: str) -> dict:
    tree = ET.parse(path)
    root = tree.getroot()
    original_package = root.get("package", "")
    root.set("package", package)
    removed = []
    disabled = []
    renamed_authorities = []
    preserved_permissions = []
    preserved_push_components = []
    for parent in root.iter():
        for child in list(parent):
            name = local_name(child.tag)
            if name == "uses-permission":
                permission = child.get(f"{{{ANDROID_NS}}}name") or child.get("name")
                if permission in REMOVE_PERMISSIONS:
                    removed.append(permission)
                    parent.remove(child)
                elif permission in {
                    "android.permission.READ_CONTACTS",
                    "android.permission.WRITE_CONTACTS",
                    "android.permission.READ_CALENDAR",
                    "android.permission.WRITE_CALENDAR",
                }:
                    preserved_permissions.append(permission)
            elif name == "provider":
                authorities = child.get(f"{{{ANDROID_NS}}}authorities")
                if authorities and original_package and authorities.startswith(original_package):
                    new_authorities = package + authorities[len(original_package) :]
                    child.set(f"{{{ANDROID_NS}}}authorities", new_authorities)
                    renamed_authorities.append({"from": authorities, "to": new_authorities})
            elif name in {"activity", "activity-alias", "service", "receiver", "provider"}:
                component = child.get(f"{{{ANDROID_NS}}}name") or child.get("name")
                if component and any(
                    token in component.lower()
                    for token in ("fcm", "firebase.messaging", "mqtt", "com.facebook.push.")
                ) and not component.startswith("com.facebook.push.adm."):
                    preserved_push_components.append(component)
                if component and any(component.startswith(prefix) for prefix in DISABLE_COMPONENT_PATTERNS):
                    child.set(f"{{{ANDROID_NS}}}enabled", "false")
                    disabled.append(component)
                if name in {"activity", "activity-alias"} and child.find("intent-filter") is not None:
                    for intent_filter in child.findall("intent-filter"):
                        has_launcher = any(
                            local_name(action.tag) == "action"
                            and action.get(f"{{{ANDROID_NS}}}name") == "android.intent.action.MAIN"
                            for action in intent_filter
                        ) and any(
                            local_name(category.tag) == "category"
                            and category.get(f"{{{ANDROID_NS}}}name") == "android.intent.category.LAUNCHER"
                            for category in intent_filter
                        )
                        if has_launcher:
                            child.set(f"{{{ANDROID_NS}}}label", label)
            elif name == "application":
                child.set(f"{{{ANDROID_NS}}}label", label)
    tree.write(path, encoding="utf-8", xml_declaration=True)
    return {
        "removedPermissions": sorted(set(removed)),
        "preservedContactCalendarPermissions": sorted(set(preserved_permissions)),
        "disabledComponents": sorted(set(disabled)),
        "renamedAuthorities": renamed_authorities,
        "preservedPushComponents": sorted(set(preserved_push_components)),
    }


def patch_method(path: pathlib.Path, class_desc: str, method_name: str, signature: str, kind: str) -> bool:
    text = path.read_text(encoding="utf-8", errors="replace")
    if class_desc not in text.splitlines()[0]:
        return False
    pattern = re.compile(
        rf"(\.method[^\n]*\b{re.escape(method_name)}{re.escape(signature)}[^\n]*\n)(.*?)(\n\.end method)",
        re.DOTALL,
    )
    match = pattern.search(text)
    if not match:
        return False
    if kind == "false":
        body = "\n    .locals 1\n    const/4 v0, 0x0\n    return v0"
    elif kind == "null":
        body = "\n    .locals 1\n    const/4 v0, 0x0\n    return-object v0"
    else:
        raise ValueError(kind)
    new_text = text[: match.start(2)] + body + text[match.end(2) :]
    path.write_text(new_text, encoding="utf-8")
    return True


def patch_smali(apktool_dir: pathlib.Path) -> dict:
    patched_methods = []
    for path in sorted(apktool_dir.glob("smali*/**/*.smali")):
        for class_desc, method_name, signature in BOOLEAN_FALSE_METHODS:
            if patch_method(path, class_desc, method_name, signature, "false"):
                patched_methods.append(f"{class_desc}->{method_name}{signature}")
        for class_desc, method_name, signature in NULL_OBJECT_METHODS:
            if patch_method(path, class_desc, method_name, signature, "null"):
                patched_methods.append(f"{class_desc}->{method_name}{signature}")

    flag_secure_files = []
    flag_secure_pattern = re.compile(r"const(?:/4|/16)?\s+(v\d+),\s+0x2000\b")
    for path in sorted(apktool_dir.glob("smali*/**/*.smali")):
        text = path.read_text(encoding="utf-8", errors="replace")
        lines = text.splitlines()
        changed = False
        for index, line in enumerate(lines):
            match = flag_secure_pattern.search(line)
            if not match:
                continue
            register = match.group(1)
            window = "\n".join(lines[index : index + 12])
            if re.search(rf"Landroid/view/Window;->(?:addFlags|setFlags)\(I\)V", window) and register in window:
                lines[index] = line.replace("0x2000", "0x0")
                changed = True
        if changed:
            path.write_text("\n".join(lines) + "\n", encoding="utf-8")
            flag_secure_files.append(str(path.relative_to(apktool_dir)))
    return {"patchedMethods": patched_methods, "flagSecureFiles": flag_secure_files}


def write_reports(
    output_dir: pathlib.Path,
    package: str,
    label: str,
    manifest_result: dict,
    smali_result: dict,
) -> None:
    disabled = manifest_result["disabledComponents"]
    patched = smali_result["patchedMethods"]
    has_disabled = lambda prefix: any(component.startswith(prefix) for component in disabled)
    evidence = {
        1: bool(manifest_result["removedPermissions"]),
        2: has_disabled("com.facebook.audiencenetwork."),
        4: any("AdsScreenshot" in method for method in patched),
        5: has_disabled("com.facebook.directinstall."),
        6: any(
            has_disabled(prefix)
            for prefix in (
                "com.facebook.googleplay.GooglePlayInstallReferer",
                "com.facebook.feed.platformads.AppInstall",
                "com.facebook.katana.provider.InstallReferrerProvider",
            )
        ),
        7: has_disabled("com.facebook.analytics2."),
        8: has_disabled("com.facebook.analytics2."),
        9: has_disabled("com.facebook.profilo.upload."),
        10: has_disabled("com.google.android.datatransport.runtime."),
        43: bool(smali_result["flagSecureFiles"]),
        44: bool(patched),
        64: True,
        65: has_disabled("com.amazon.device.messaging") or has_disabled("com.facebook.push.adm."),
        67: has_disabled("com.facebook.fbshorts.appwidget.") or has_disabled("com.facebook.notifications.appwidget."),
        68: has_disabled("com.facebook.battery.monitor.") or has_disabled("com.facebook.glc."),
        69: any(
            has_disabled(prefix)
            for prefix in (
                "com.facebook.startup.appwarmer.KeepWarmReceiver",
                "com.facebook.katana.crossapp.warmup.ReelWarmupBroadcastReceiver",
                "com.facebook.katana.urimap.warmstart.WarmStartBroadcastReceiver",
            )
        ),
        70: has_disabled("com.facebook.directinstall."),
    }
    modules = []
    for number, title, status in MODULES:
        actual_status = status
        if status in {"applied", "partial"} and not evidence.get(number, False):
            actual_status = "unsupported"
        modules.append({"number": number, "title": title, "status": actual_status})
    counts = {}
    for module in modules:
        counts[module["status"]] = counts.get(module["status"], 0) + 1
    report = {
        "targetPackage": package,
        "targetLabel": label,
        "baseFacebook": {"version": "589.0.0.103.55", "versionCode": "707827135"},
        "runtimeValidated": False,
        "statusCounts": counts,
        "modules": modules,
        "manifest": manifest_result,
        "smali": smali_result,
    }
    (output_dir / "custom-patch-report.json").write_text(
        json.dumps(report, indent=2, ensure_ascii=False) + "\n",
        encoding="utf-8",
    )
    lines = [
        "# HubBook custom patch report",
        "",
        f"- Package: `{package}`",
        f"- App name: `{label}`",
        "- Base Facebook: `589.0.0.103.55` (`707827135`)",
        "- HushFacebook patches used: **0**",
        "- Runtime/on-device validation: **not performed**",
        "",
        "`applied` means the source/APK modification is present; it does not claim on-device behavior was tested.",
        "",
        "## Status summary",
        "",
        f"- Applied: **{counts.get('applied', 0)}**",
        f"- Partial: **{counts.get('partial', 0)}**",
        f"- Unsupported: **{counts.get('unsupported', 0)}**",
        f"- Skipped by user: **{counts.get('skipped_by_user', 0)}**",
        "",
        "## Module status",
        "",
    ]
    for module in modules:
        lines.append(f"- **{module['number']}. {module['title']}:** `{module['status']}`")
    lines.extend(["", "## Manifest changes", ""])
    lines.append(f"- Removed advertising permissions: **{len(manifest_result['removedPermissions'])}**")
    lines.append(f"- Preserved contacts/calendar permissions: **{len(manifest_result['preservedContactCalendarPermissions'])}**")
    lines.append(f"- Disabled components: **{len(disabled)}**")
    lines.append(f"- Renamed provider authorities: **{len(manifest_result['renamedAuthorities'])}**")
    lines.append(f"- Preserved push components found: **{len(manifest_result['preservedPushComponents'])}**")
    lines.extend(["", "## Smali changes", ""])
    lines.append(f"- Patched methods: **{len(patched)}**")
    lines.append(f"- FLAG_SECURE files changed: **{len(smali_result['flagSecureFiles'])}**")
    (output_dir / "custom-patch-report.md").write_text("\n".join(lines) + "\n", encoding="utf-8")


def main() -> None:
    if len(sys.argv) not in {4, 5}:
        raise SystemExit("Usage: custom-facebook-patcher.py APKTOOL_DIR OUTPUT_DIR PACKAGE [LABEL]")
    apktool_dir = pathlib.Path(sys.argv[1]).resolve()
    output_dir = pathlib.Path(sys.argv[2]).resolve()
    package = sys.argv[3]
    label = sys.argv[4] if len(sys.argv) == 5 else "HubBook"
    output_dir.mkdir(parents=True, exist_ok=True)
    manifest_path = apktool_dir / "AndroidManifest.xml"
    if not manifest_path.is_file():
        raise SystemExit(f"Missing decoded manifest: {manifest_path}")
    manifest_result = patch_manifest(manifest_path, package, label)
    smali_result = patch_smali(apktool_dir)
    write_reports(output_dir, package, label, manifest_result, smali_result)


if __name__ == "__main__":
    main()
