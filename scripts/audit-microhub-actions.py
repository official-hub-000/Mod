#!/usr/bin/env python3
"""Compare HubBook's rewritten action literals with MicroHub's compiled manifest.

Only literal strings in decoded smali and declared manifest actions are checked.
The result does not establish that an intent has the right target, permission,
component visibility, implementation, or runtime behavior.
"""
from __future__ import annotations

import argparse
from collections import Counter
import json
from pathlib import Path
import re

UNCHANGED = frozenset({
    'com.google.android.c2dm.intent.RECEIVE',
    'com.google.android.c2dm.intent.REGISTER',
    'com.google.android.c2dm.intent.UNREGISTER',
    'com.google.android.gcm.intent.SEND',
    'com.google.iid.TOKEN_REQUEST',
})
ELEMENT = re.compile(r'^(\s*)E: ([\w-]+)\b')
NAME = re.compile(r'\bA: android:name(?:\([^)]*\))?="([^"]+)"')
LITERAL = re.compile(r'"([^"\\]*)"')


def hush_actions(source: str) -> list[str]:
    match = re.search(r'internal val GMS_ACTIONS = setOf\((.*?)\n\)', source, re.S)
    if not match:
        raise ValueError('Cannot locate pinned Hush GMS_ACTIONS')
    actions = re.findall(r'"([^"]+)"', match.group(1))
    if not actions or len(actions) != len(set(actions)) or any(not a.startswith('com.google') for a in actions):
        raise ValueError('Unexpected Hush action inventory')
    if not UNCHANGED.issubset(actions):
        raise ValueError('Expected original messaging action is absent')
    return actions


def service_actions(xmltree: str, component_types: frozenset[str] = frozenset({'service', 'receiver', 'activity', 'activity-alias'})) -> set[str]:
    stack: list[tuple[int, str]] = []
    result: set[str] = set()
    for line in xmltree.splitlines():
        element = ELEMENT.match(line)
        if element:
            indent = len(element.group(1))
            while stack and stack[-1][0] >= indent:
                stack.pop()
            stack.append((indent, element.group(2)))
            continue
        if not stack or stack[-1][1] != 'action':
            continue
        if not any(tag in component_types for _, tag in stack[:-1]):
            continue  # Exclude package-visibility query intent filters.
        match = NAME.search(line)
        if match:
            result.add(match.group(1))
    if not result:
        raise ValueError('No component actions found in compiled manifest')
    return result


def candidate_literals(root: Path, names: set[str]) -> Counter:
    if not root.is_dir():
        raise ValueError('Decoded APK directory is missing')
    counts: Counter = Counter()
    files = 0
    for path in root.glob('smali*/**/*.smali'):
        files += 1
        text = path.read_text(encoding='utf-8', errors='strict')
        # The GmsCore patch skips its own extension classes.
        if '/app/morphe/' in path.as_posix():
            continue
        if 'com.google' not in text and 'app.microhub' not in text:
            continue
        for value in LITERAL.findall(text):
            if value in names:
                counts[value] += 1
    if not files:
        raise ValueError('No decoded smali files found')
    return counts


def audit(actions: list[str], manifest_actions: set[str], counts: Counter) -> dict:
    records = []
    for original in actions:
        routed = original if original in UNCHANGED else 'app.microhub' + original.removeprefix('com.google')
        count = counts[routed]
        if not count:
            continue
        records.append({'original': original, 'hubbookLiteral': routed, 'literalOccurrences': count,
                        'targetDeclared': routed in manifest_actions,
                        'originalDeclared': original in manifest_actions})
    return {'runtimeVerified': False,
            'scope': 'Exact smali literals only. Does not check intent target, exported status, authorization or runtime.',
            'referencedActionCount': len(records),
            'referencedActionsNotDeclared': sum(not r['targetDeclared'] for r in records),
            'actions': records}


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('hush_patch', type=Path)
    parser.add_argument('microhub_xmltree', type=Path)
    parser.add_argument('decoded_hubbook', type=Path)
    parser.add_argument('report', type=Path)
    args = parser.parse_args()
    actions = hush_actions(args.hush_patch.read_text(encoding='utf-8'))
    declared = service_actions(args.microhub_xmltree.read_text(encoding='utf-8'))
    targets = {a if a in UNCHANGED else 'app.microhub' + a.removeprefix('com.google') for a in actions}
    report = audit(actions, declared, candidate_literals(args.decoded_hubbook, targets))
    args.report.write_text(json.dumps(report, indent=2) + '\n', encoding='utf-8')
    print(f"Inspected {report['referencedActionCount']} referenced actions; {report['referencedActionsNotDeclared']} not declared by MicroHub")
    return 1 if report['referencedActionsNotDeclared'] else 0


if __name__ == '__main__':
    raise SystemExit(main())
