#!/usr/bin/env python3
"""Check compiled resource values and file bytes survive a Facebook split merge.

Requires androguard 4.1.4. This is a static check, not an Android runtime test.
"""
import json
import sys
import zipfile

from loguru import logger
logger.disable("androguard")
from androguard.core.apk import APK
from androguard.core.axml import ARSCResTableConfig

# Androguard 4.1.4 omits locale script/variant from config equality, which
# collapses distinct resources such as sr and sr-Latn. Include those fields
# before parsing so comparisons cannot mistake one locale for another.
_original_config_tuple = ARSCResTableConfig._get_tuple

def _complete_config_tuple(config):
    return _original_config_tuple(config) + (
        getattr(config, "localeScript", b"\0" * 4),
        getattr(config, "localeVariant", b"\0" * 8),
    )

ARSCResTableConfig._get_tuple = _complete_config_tuple


def load(path):
    apk = APK(path)
    table = apk.get_android_resources()
    if table is None:
        raise ValueError(f"No resource table in {path}")
    for package in table.get_packages_names():
        table.get_types(package)  # Populate resource_values lazily.
    return table


def signature(entry, archive):
    if entry.is_complex():
        # Presence of complex entries is checked, but not their map contents.
        return None
    value = entry.key
    if value.data_type == 3:
        text = value.get_data_value()
        if text.startswith("res/"):
            try:
                return ("file", archive.read(text))
            except KeyError as exc:
                raise ValueError(f"Resource file missing from APK: {text}") from exc
        return ("string", text)
    return (value.data_type, value.data)


def main():
    if len(sys.argv) != 5:
        raise SystemExit("Usage: verify-facebook-resources.py BASE SPLIT MERGED REPORT")
    base_path, split_path, merged_path, report_path = sys.argv[1:]
    merged = load(merged_path)
    errors = []
    checked = {"base": 0, "split": 0}
    complex_count = 0
    with zipfile.ZipFile(merged_path) as merged_zip:
        for name, path in (("base", base_path), ("split", split_path)):
            table = load(path)
            with zipfile.ZipFile(path) as source_zip:
                for resource_id, configs in table.resource_values.items():
                    for config, entry in configs.items():
                        checked[name] += 1
                        other = merged.resource_values.get(resource_id, {}).get(config)
                        if other is None:
                            # APKEditor intentionally removes the Play split-install metadata
                            # XML from the base when producing a standalone package.
                            if name == "base" and resource_id == 0x7f17002b:
                                continue
                            errors.append(f"{name}: missing 0x{resource_id:08x} config {config.get_qualifier()}")
                            continue
                        source_sig = signature(entry, source_zip)
                        if source_sig is None:
                            complex_count += 1
                            if not other.is_complex():
                                errors.append(f"{name}: complex entry changed 0x{resource_id:08x}")
                        elif source_sig != signature(other, merged_zip):
                            actual_sig = signature(other, merged_zip)
                            detail = ""
                            if source_sig[0] == "string" and actual_sig and actual_sig[0] == "string":
                                detail = f" source={source_sig[1]!r} merged={actual_sig[1]!r}"
                            errors.append(f"{name}: value changed 0x{resource_id:08x} config {config.get_qualifier()}{detail}")
    # This reference caused the reported crash: alias 0x7f1a03a0 -> 0x7f080080.
    resolved = merged.get_resolved_res_configs(0x7f1a03a0)
    if not resolved or not any(isinstance(value, str) and value.startswith("res/") for _, value in resolved):
        errors.append("Startup logo 0x7f1a03a0 does not resolve to a drawable file")
    result = {"checkedConfigurations": checked, "complexEntriesPresenceOnly": complex_count,
              "startupLogoResolved": bool(resolved), "errors": errors[:100], "errorCount": len(errors),
              "runtimeValidated": False}
    with open(report_path, "w", encoding="utf-8") as out:
        json.dump(result, out, indent=2)
        out.write("\n")
    if errors:
        raise SystemExit(f"Merged resource verification failed: {errors[:10]} ({len(errors)} errors)")
    print(f"Verified resource configurations: {checked}; startup logo resolves")


if __name__ == "__main__":
    main()
