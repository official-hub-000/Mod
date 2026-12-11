#!/usr/bin/env python3
"""Patch Facebook's compiled AndroidManifest.xml without rebuilding resources."""

from __future__ import annotations

import argparse
import dataclasses
import json
import pathlib
import struct
import sys
from typing import Iterable


ANDROID_NS = "http://schemas.android.com/apk/res/android"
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
CONTACT_CALENDAR_PERMISSIONS = {
    "android.permission.READ_CONTACTS",
    "android.permission.WRITE_CONTACTS",
    "android.permission.READ_CALENDAR",
    "android.permission.WRITE_CALENDAR",
}
COMPONENT_TAGS = {"activity", "activity-alias", "service", "receiver", "provider"}
TYPE_STRING = 0x03
TYPE_BOOLEAN = 0x12
NO_INDEX = 0xFFFFFFFF


def u16(data: bytes | bytearray, offset: int) -> int:
    return struct.unpack_from("<H", data, offset)[0]


def u32(data: bytes | bytearray, offset: int) -> int:
    return struct.unpack_from("<I", data, offset)[0]


def put_u16(data: bytearray, offset: int, value: int) -> None:
    struct.pack_into("<H", data, offset, value)


def put_u32(data: bytearray, offset: int, value: int) -> None:
    struct.pack_into("<I", data, offset, value)


def align4(value: int) -> int:
    return (value + 3) & ~3


@dataclasses.dataclass
class Attribute:
    namespace: int
    name: int
    raw_value: int
    size: int
    reserved: int
    data_type: int
    data: int

    @classmethod
    def parse(cls, data: bytes, offset: int) -> "Attribute":
        namespace, name, raw_value, size, reserved, data_type, value_data = struct.unpack_from(
            "<IIIHBBI", data, offset
        )
        return cls(namespace, name, raw_value, size, reserved, data_type, value_data)

    def encode(self) -> bytes:
        return struct.pack(
            "<IIIHBBI",
            self.namespace,
            self.name,
            self.raw_value,
            self.size,
            self.reserved,
            self.data_type,
            self.data,
        )


@dataclasses.dataclass
class Node:
    tag: str
    namespace: int
    name_index: int
    start_chunk: int
    attributes: list[Attribute]
    children: list["Node"] = dataclasses.field(default_factory=list)
    end_chunk: int = -1
    skip: bool = False

    def attribute(self, name_index: int, android_namespace: int) -> Attribute | None:
        return next(
            (
                attribute
                for attribute in self.attributes
                if attribute.name == name_index and attribute.namespace == android_namespace
            ),
            None,
        )


class StringPool:
    def __init__(self, chunk: bytes):
        if len(chunk) < 28 or u16(chunk, 0) != 0x0001:
            raise ValueError("Manifest does not start with a valid string pool")
        self.original = chunk
        self.string_count = u32(chunk, 8)
        self.style_count = u32(chunk, 12)
        self.flags = u32(chunk, 16)
        self.strings_start = u32(chunk, 20)
        self.styles_start = u32(chunk, 24)
        self.chunk_size = u32(chunk, 4)
        self.utf8 = bool(self.flags & 0x00000100)
        self.strings: list[str] = []
        self._indices: dict[str, int] = {}
        for index in range(self.string_count):
            offset = self.strings_start + u32(chunk, 28 + index * 4)
            value = self._read_string(chunk, offset)
            self.strings.append(value)
            self._indices.setdefault(value, index)
        data_end = self.styles_start if self.styles_start else self.chunk_size
        self.original_string_data = chunk[self.strings_start : data_end]
        self.original_style_data = chunk[self.styles_start : self.chunk_size] if self.style_count else b""
        self.extra_strings: list[str] = []
        self._extra_indices: dict[str, int] = {}

    def _read_string(self, data: bytes, offset: int) -> str:
        if self.utf8:
            length = data[offset]
            offset += 1
            if length & 0x80:
                length = ((length & 0x7F) << 8) | data[offset]
                offset += 1
            byte_length = data[offset]
            offset += 1
            if byte_length & 0x80:
                byte_length = ((byte_length & 0x7F) << 8) | data[offset]
                offset += 1
            return data[offset : offset + byte_length].decode("utf-8", errors="replace")
        length = u16(data, offset)
        offset += 2
        if length & 0x8000:
            length = ((length & 0x7FFF) << 16) | u16(data, offset)
            offset += 2
        return data[offset : offset + length * 2].decode("utf-16le", errors="replace")

    def index(self, value: str) -> int:
        if value in self._indices:
            return self._indices[value]
        if value in self._extra_indices:
            return self._extra_indices[value]
        index = self.string_count + len(self.extra_strings)
        self.extra_strings.append(value)
        self._extra_indices[value] = index
        return index

    def _encode_string(self, value: str) -> bytes:
        if self.utf8:
            encoded = value.encode("utf-8")
            character_count = len(value.encode("utf-16le")) // 2
            if character_count > 0x7F:
                length_bytes = bytes((0x80 | (character_count >> 8), character_count & 0xFF))
            else:
                length_bytes = bytes((character_count,))
            if len(encoded) > 0x7F:
                byte_length_bytes = bytes((0x80 | (len(encoded) >> 8), len(encoded) & 0xFF))
            else:
                byte_length_bytes = bytes((len(encoded),))
            return length_bytes + byte_length_bytes + encoded + b"\x00"
        encoded = value.encode("utf-16le")
        length = len(encoded) // 2
        if length > 0x7FFF:
            return struct.pack("<HH", 0x8000 | (length >> 16), length & 0xFFFF) + encoded + b"\x00\x00"
        return struct.pack("<H", length) + encoded + b"\x00\x00"

    def rebuild(self) -> bytes:
        if not self.extra_strings:
            return self.original
        new_count = self.string_count + len(self.extra_strings)
        strings_start = 28 + new_count * 4
        extra_data = b"".join(self._encode_string(value) for value in self.extra_strings)
        string_data = self.original_string_data + extra_data
        styles_start = align4(strings_start + len(string_data)) if self.style_count else 0
        chunk_size = align4(styles_start + len(self.original_style_data)) if self.style_count else align4(
            strings_start + len(string_data)
        )
        result = bytearray(chunk_size)
        struct.pack_into("<HHIIIIII", result, 0, 0x0001, 28, chunk_size, new_count, self.style_count, self.flags, strings_start, styles_start)
        for index in range(self.string_count):
            struct.pack_into("<I", result, 28 + index * 4, u32(self.original, 28 + index * 4))
        extra_offset = len(self.original_string_data)
        for extra_index, value in enumerate(self.extra_strings):
            struct.pack_into("<I", result, 28 + (self.string_count + extra_index) * 4, extra_offset)
            extra_offset += len(self._encode_string(value))
        result[strings_start : strings_start + len(string_data)] = string_data
        if self.style_count:
            result[styles_start : styles_start + len(self.original_style_data)] = self.original_style_data
        return bytes(result)


class BinaryManifest:
    def __init__(self, data: bytes):
        self.original = data
        if len(data) < 8 or u16(data, 0) != 0x0003:
            raise ValueError("Not a compiled Android binary manifest")
        self.declared_size = u32(data, 4)
        if self.declared_size != len(data):
            raise ValueError(f"Manifest size mismatch: header {self.declared_size}, actual {len(data)}")
        self.chunks: list[bytes] = []
        self.chunk_offsets: list[int] = []
        offset = 8
        while offset < len(data):
            if offset + 8 > len(data):
                raise ValueError("Truncated manifest chunk header")
            chunk_type = u16(data, offset)
            header_size = u16(data, offset + 2)
            chunk_size = u32(data, offset + 4)
            if chunk_size < 8 or offset + chunk_size > len(data):
                raise ValueError(f"Invalid manifest chunk at {offset:#x}")
            self.chunks.append(data[offset : offset + chunk_size])
            self.chunk_offsets.append(offset)
            offset += chunk_size
        if not self.chunks or u16(self.chunks[0], 0) != 0x0001:
            raise ValueError("Manifest string pool is missing")
        self.pool = StringPool(self.chunks[0])
        self.android_namespace = self.pool.index(ANDROID_NS)
        self.nodes: list[Node] = []
        self.root: Node | None = None
        self._parse_nodes()

    def _attribute_value(self, attribute: Attribute) -> str | int | None:
        if attribute.data_type == TYPE_STRING:
            index = attribute.raw_value if attribute.raw_value != NO_INDEX else attribute.data
            if 0 <= index < len(self.pool.strings):
                return self.pool.strings[index]
            return None
        if attribute.data_type in {0x01, 0x02, 0x04, 0x10, 0x11, TYPE_BOOLEAN}:
            return attribute.data
        return None

    def _parse_nodes(self) -> None:
        stack: list[Node] = []
        for chunk_index, chunk in enumerate(self.chunks):
            chunk_type = u16(chunk, 0)
            if chunk_type == 0x0102:
                namespace = u32(chunk, 16)
                name_index = u32(chunk, 20)
                attribute_count = u16(chunk, 28)
                if 36 + attribute_count * 20 > len(chunk):
                    raise ValueError("Invalid start-tag attribute count")
                attributes = [Attribute.parse(chunk, 36 + index * 20) for index in range(attribute_count)]
                tag = self.pool.strings[name_index] if name_index < len(self.pool.strings) else ""
                node = Node(tag, namespace, name_index, chunk_index, attributes)
                if stack:
                    stack[-1].children.append(node)
                else:
                    self.root = node
                self.nodes.append(node)
                stack.append(node)
            elif chunk_type == 0x0103:
                if not stack:
                    raise ValueError("Unbalanced manifest end tag")
                stack.pop().end_chunk = chunk_index
        if stack:
            raise ValueError("Manifest has unclosed elements")

    def _set_string_attribute(self, node: Node, name: str, value: str) -> None:
        name_index = self.pool.index(name)
        attribute = node.attribute(name_index, self.android_namespace)
        new_index = self.pool.index(value)
        if attribute is None:
            node.attributes.append(
                Attribute(self.android_namespace, name_index, new_index, 8, 0, TYPE_STRING, new_index)
            )
            return
        attribute.raw_value = new_index
        attribute.data_type = TYPE_STRING
        attribute.data = new_index

    def _set_package(self, package: str) -> None:
        if self.root is None or self.root.tag != "manifest":
            raise ValueError("Manifest root is not <manifest>")
        attribute = next(
            (
                item
                for item in self.root.attributes
                if item.namespace == NO_INDEX and self.pool.strings[item.name] == "package"
            ),
            None,
        )
        if attribute is None:
            raise ValueError("Manifest root is missing package")
        new_index = self.pool.index(package)
        attribute.raw_value = new_index
        attribute.data_type = TYPE_STRING
        attribute.data = new_index

    @staticmethod
    def _is_launcher(node: Node) -> bool:
        has_main = False
        has_launcher = False
        for child in node.children:
            if child.tag != "intent-filter":
                continue
            for action in child.children:
                if action.tag != "action":
                    continue
                attribute = next(
                    (
                        item
                        for item in action.attributes
                        if item.namespace != NO_INDEX
                        and BinaryManifest._pool_string_name(item.name) == "name"
                    ),
                    None,
                )
                if attribute is not None and attribute.data_type == TYPE_STRING:
                    index = attribute.raw_value if attribute.raw_value != NO_INDEX else attribute.data
                    if index < len(BinaryManifest._active_pool.strings):
                        if BinaryManifest._active_pool.strings[index] == "android.intent.action.MAIN":
                            has_main = True
            for category in child.children:
                if category.tag != "category":
                    continue
                attribute = next(
                    (
                        item
                        for item in category.attributes
                        if item.namespace != NO_INDEX
                        and BinaryManifest._pool_string_name(item.name) == "name"
                    ),
                    None,
                )
                if attribute is not None and attribute.data_type == TYPE_STRING:
                    index = attribute.raw_value if attribute.raw_value != NO_INDEX else attribute.data
                    if index < len(BinaryManifest._active_pool.strings):
                        if BinaryManifest._active_pool.strings[index] == "android.intent.category.LAUNCHER":
                            has_launcher = True
        return has_main and has_launcher

    @staticmethod
    def _pool_string_name(index: int) -> str:
        if 0 <= index < len(BinaryManifest._active_pool.strings):
            return BinaryManifest._active_pool.strings[index]
        return ""

    def patch(self, package: str, label: str, full: bool = True) -> dict:
        if self.root is None or self.root.tag != "manifest":
            raise ValueError("Manifest root is not <manifest>")
        package_attribute = next(
            (
                item
                for item in self.root.attributes
                if item.namespace == NO_INDEX and self.pool.strings[item.name] == "package"
            ),
            None,
        )
        if package_attribute is None:
            raise ValueError("Manifest root is missing package")
        original_package = self.pool.strings[package_attribute.data]
        original_authorities = set()
        original_permissions = set()
        for node in self.nodes:
            if node.tag == "provider":
                attribute = node.attribute(self.pool.index("authorities"), self.android_namespace)
                value = self._attribute_value(attribute) if attribute else None
                if isinstance(value, str):
                    original_authorities.update(item.strip() for item in value.split(";") if item.strip())
            elif node.tag == "permission":
                attribute = node.attribute(self.pool.index("name"), self.android_namespace)
                value = self._attribute_value(attribute) if attribute else None
                if isinstance(value, str):
                    original_permissions.add(value)
        self._set_package(package)
        result = {
            "targetPackage": package,
            "targetLabel": label,
            "standalone": bool(full),
            "removedPermissions": [],
            "renamedPermissions": [],
            "preservedContactCalendarPermissions": [],
            "disabledComponents": [],
            "renamedAuthorities": [],
            "preservedPushComponents": [],
            "launcherComponents": [],
        }
        if not full:
            return result
        # Allow the signed base APK to install without the optional xxhdpi split.
        self._set_string_attribute(self.root, "requiredSplitTypes", "")
        for node in self.nodes:
            if node.tag == "uses-permission":
                attribute = node.attribute(self.pool.index("name"), self.android_namespace)
                permission = self._attribute_value(attribute) if attribute else None
                if permission in REMOVE_PERMISSIONS:
                    node.skip = True
                    result["removedPermissions"].append(permission)
                elif permission in CONTACT_CALENDAR_PERMISSIONS:
                    result["preservedContactCalendarPermissions"].append(permission)
                continue
            if node.tag == "application":
                self._set_string_attribute(node, "label", label)
                continue
            if node.tag in {"activity", "activity-alias"} and self._is_launcher(node):
                self._set_string_attribute(node, "label", label)
                name_attribute = node.attribute(self.pool.index("name"), self.android_namespace)
                component = self._attribute_value(name_attribute) if name_attribute else None
                if isinstance(component, str):
                    result["launcherComponents"].append(component)
            if node.tag not in COMPONENT_TAGS:
                continue
            name_attribute = node.attribute(self.pool.index("name"), self.android_namespace)
            component = self._attribute_value(name_attribute) if name_attribute else None
            if not isinstance(component, str):
                continue
            if node.tag == "provider":
                authorities_attribute = node.attribute(self.pool.index("authorities"), self.android_namespace)
                authorities = self._attribute_value(authorities_attribute) if authorities_attribute else None
                if isinstance(authorities, str) and original_package in authorities:
                    new_authorities = authorities.replace(original_package, package)
                    self._set_string_attribute(node, "authorities", new_authorities)
                    result["renamedAuthorities"].append({"from": authorities, "to": new_authorities})
            if any(token in component.lower() for token in ("fcm", "firebase.messaging", "mqtt", "com.facebook.push.")) and not component.startswith(
                "com.facebook.push.adm."
            ):
                result["preservedPushComponents"].append(component)
            if any(component.startswith(prefix) for prefix in DISABLE_COMPONENT_PATTERNS):
                self._disable(node)
                result["disabledComponents"].append(component)
        def clone_permission(value: str) -> str | None:
            # Only rename declarations owned by this APK and their references.
            # Other Facebook apps' permissions must retain their original names.
            if value not in original_permissions:
                return None
            if value.startswith(original_package + "."):
                return package + value[len(original_package) :]
            if value.startswith("com.facebook."):
                return package + value[len("com.facebook") :]
            return None

        permission_tags = {
            "permission",
            "uses-permission",
            "uses-permission-sdk-23",
            "uses-permission-sdk-m",
        }
        for node in self.nodes:
            if node.skip:
                continue
            if node.tag in permission_tags:
                attribute = node.attribute(self.pool.index("name"), self.android_namespace)
                permission = self._attribute_value(attribute) if attribute else None
                if isinstance(permission, str):
                    new_permission = clone_permission(permission)
                    if new_permission is not None:
                        self._set_string_attribute(node, "name", new_permission)
                        result["renamedPermissions"].append({"from": permission, "to": new_permission})
            permission_attribute = node.attribute(self.pool.index("permission"), self.android_namespace)
            permission = self._attribute_value(permission_attribute) if permission_attribute else None
            if isinstance(permission, str):
                new_permission = clone_permission(permission)
                if new_permission is not None:
                    self._set_string_attribute(node, "permission", new_permission)
                    result["renamedPermissions"].append({"from": permission, "to": new_permission})
            if node.tag == "provider":
                authorities_attribute = node.attribute(self.pool.index("authorities"), self.android_namespace)
                authorities = self._attribute_value(authorities_attribute) if authorities_attribute else None
                if isinstance(authorities, str) and original_package in authorities:
                    raise ValueError(f"Provider authority still references the stock package: {authorities}")
        cloned_authorities = set()
        cloned_permissions = set()
        for node in self.nodes:
            if node.tag == "provider":
                attribute = node.attribute(self.pool.index("authorities"), self.android_namespace)
                value = self._attribute_value(attribute) if attribute else None
                if isinstance(value, str):
                    cloned_authorities.update(item.strip() for item in value.split(";") if item.strip())
            elif node.tag == "permission":
                attribute = node.attribute(self.pool.index("name"), self.android_namespace)
                value = self._attribute_value(attribute) if attribute else None
                if isinstance(value, str):
                    cloned_permissions.add(value)
        authority_conflicts = sorted(original_authorities & cloned_authorities)
        permission_conflicts = sorted(original_permissions & cloned_permissions)
        if authority_conflicts or permission_conflicts:
            raise ValueError(
                f"Clone conflicts with stock Facebook: authorities={authority_conflicts}, permissions={permission_conflicts}"
            )
        for key in (
            "removedPermissions",
            "preservedContactCalendarPermissions",
            "disabledComponents",
            "preservedPushComponents",
            "launcherComponents",
        ):
            result[key] = sorted(set(result[key]))
        result["renamedPermissions"] = [
            {"from": old, "to": new}
            for old, new in sorted({(item["from"], item["to"]) for item in result["renamedPermissions"]})
        ]
        return result

    def _disable(self, node: Node) -> None:
        attribute = node.attribute(self.pool.index("enabled"), self.android_namespace)
        if attribute is None:
            node.attributes.append(
                Attribute(
                    self.android_namespace,
                    self.pool.index("enabled"),
                    self.pool.index("false"),
                    8,
                    0,
                    TYPE_BOOLEAN,
                    0,
                )
            )
            return
        if attribute.data_type == TYPE_STRING:
            false_index = self.pool.index("false")
            attribute.raw_value = false_index
            attribute.data = false_index
            attribute.data_type = TYPE_STRING
        else:
            attribute.raw_value = NO_INDEX
            attribute.data = 0
            attribute.data_type = TYPE_BOOLEAN

    def serialize(self) -> bytes:
        rebuilt_chunks: list[bytes] = []
        for index, original_chunk in enumerate(self.chunks):
            if index == 0:
                rebuilt_chunks.append(self.pool.rebuild())
                continue
            node = next((item for item in self.nodes if item.start_chunk == index), None)
            if node is not None and node.skip:
                continue
            end_node = next((item for item in self.nodes if item.end_chunk == index and item.skip), None)
            if end_node is not None:
                continue
            if node is None:
                rebuilt_chunks.append(original_chunk)
                continue
            chunk = bytearray(original_chunk)
            if len(node.attributes) != u16(chunk, 28):
                old_size = len(chunk)
                new_size = old_size + (len(node.attributes) - u16(chunk, 28)) * 20
                if new_size < old_size:
                    raise ValueError("Cannot remove manifest attributes")
                if new_size > old_size:
                    chunk.extend(b"\x00" * (new_size - old_size))
                put_u32(chunk, 4, new_size)
                put_u16(chunk, 28, len(node.attributes))
            for attribute_index, attribute in enumerate(node.attributes):
                offset = 36 + attribute_index * 20
                if offset + 20 > len(chunk):
                    raise ValueError("Serialized manifest attribute is out of bounds")
                chunk[offset : offset + 20] = attribute.encode()
            rebuilt_chunks.append(bytes(chunk))
        body = b"".join(rebuilt_chunks)
        header = struct.pack("<HHI", 0x0003, 8, 8 + len(body))
        return header + body


def patch_manifest(data: bytes, package: str, label: str, full: bool = True) -> tuple[bytes, dict]:
    manifest = BinaryManifest(data)
    # _is_launcher needs read-only access to the active string pool.
    BinaryManifest._active_pool = manifest.pool
    try:
        result = manifest.patch(package, label, full=full)
        return manifest.serialize(), result
    finally:
        del BinaryManifest._active_pool


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("input", type=pathlib.Path)
    parser.add_argument("output", type=pathlib.Path)
    parser.add_argument("package")
    parser.add_argument("label")
    parser.add_argument("--split-only", action="store_true")
    args = parser.parse_args()
    patched, result = patch_manifest(args.input.read_bytes(), args.package, args.label, full=not args.split_only)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_bytes(patched)
    print(json.dumps(result, indent=2))


if __name__ == "__main__":
    main()
