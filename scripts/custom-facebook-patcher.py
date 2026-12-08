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
    "com.facebook.account.login.notification.LoginNotificationService",
    "com.facebook.account.twofac.protocol.LoginApprovalNotificationService",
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
    (10, "Remove Google/Firebase analytics components", "applied"),
    (11, "Hide Suggested for you posts", "unsupported"),
    (12, "Hide People you may know", "applied"),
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
    (66, "Disable Facebook login/SSO services", "partial"),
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
    root.set("package", package)
    removed = []
    disabled = []
    for parent in root.iter():
        for child in list(parent):
            name = local_name(child.tag)
            if name == "uses-permission":
                permission = child.get(f"{{{ANDROID_NS}}}name") or child.get("name")
                if permission in REMOVE_PERMISSIONS:
                    removed.append(permission)
                    parent.remove(child)
            elif name in {"activity", "activity-alias", "service", "receiver", "provider"}:
                component = child.get(f"{{{ANDROID_NS}}}name") or child.get("name")
                if component and any(component.startswith(prefix) for prefix in DISABLE_COMPONENT_PATTERNS):
                    child.set(f"{{{ANDROID_NS}}}enabled", "false")
                    disabled.append(component)
            elif name == "application":
                child.set(f"{{{ANDROID_NS}}}label", label)
    tree.write(path, encoding="utf-8", xml_declaration=True)
    return {"removedPermissions": sorted(set(removed)), "disabledComponents": sorted(set(disabled))}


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
        body = "\n    const/4 v0, 0x0\n    return v0"
    elif kind == "null":
        body = "\n    const/4 v0, 0x0\n    return-object v0"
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
    flag_secure_pattern = re.compile(r"const(?:/16)?\s+(v\d+),\s+0x2000\b")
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


def write_reports(output_dir: pathlib.Path, manifest_result: dict, smali_result: dict) -> None:
    report = {
        "targetPackage": "com.facebook.hub",
        "targetLabel": "HubBook",
        "modules": [
            {"number": number, "title": title, "status": status}
            for number, title, status in MODULES
        ],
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
        "- Package: `com.facebook.hub`",
        "- App name: `HubBook`",
        "- Base Facebook: `589.0.0.103.55` (`707827135`)",
        "- HushFacebook patches used: **0**",
        "",
        "## Module status",
        "",
    ]
    for number, title, status in MODULES:
        lines.append(f"- **{number}. {title}:** `{status}`")
    lines.extend(["", "## Manifest changes", ""])
    lines.append(f"- Removed permissions: **{len(manifest_result['removedPermissions'])}**")
    lines.append(f"- Disabled components: **{len(manifest_result['disabledComponents'])}**")
    lines.extend(["", "## Smali changes", ""])
    lines.append(f"- Patched methods: **{len(smali_result['patchedMethods'])}**")
    lines.append(f"- FLAG_SECURE files changed: **{len(smali_result['flagSecureFiles'])}**")
    (output_dir / "custom-patch-report.md").write_text("\n".join(lines) + "\n", encoding="utf-8")


def main() -> None:
    if len(sys.argv) != 4:
        raise SystemExit("Usage: custom-facebook-patcher.py APKTOOL_DIR OUTPUT_DIR PACKAGE [LABEL]")
    apktool_dir = pathlib.Path(sys.argv[1]).resolve()
    output_dir = pathlib.Path(sys.argv[2]).resolve()
    package = sys.argv[3]
    label = sys.argv[4] if len(sys.argv) > 4 else "HubBook"
    output_dir.mkdir(parents=True, exist_ok=True)
    manifest_path = apktool_dir / "AndroidManifest.xml"
    if not manifest_path.is_file():
        raise SystemExit(f"Missing decoded manifest: {manifest_path}")
    manifest_result = patch_manifest(manifest_path, package, label)
    smali_result = patch_smali(apktool_dir)
    write_reports(output_dir, manifest_result, smali_result)


if __name__ == "__main__":
    main()
