#!/usr/bin/env python3
"""Verify the experimental adaptation's preserved actions against aapt xmltree.

Only declarations are checked; exported state, caller routing, behavior and
security still require review and device tests.
"""
import importlib.util
from pathlib import Path
import sys

here = Path(__file__).resolve().parent

def load(name, filename):
    spec = importlib.util.spec_from_file_location(name, here / filename)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module

if len(sys.argv) != 2:
    raise SystemExit('Usage: check-microhub-preserved-service-actions.py AAPT_XMLTREE')
prepare = load('prepare', 'prepare-hush-microhub-source.py')
audit = load('audit', 'audit-microhub-actions.py')
actions = audit.service_actions(Path(sys.argv[1]).read_text(encoding='utf-8'), frozenset({'service'}))
missing = sorted(set(prepare.ORIGINAL_SERVICE_ACTIONS) - actions)
if missing:
    raise SystemExit('MicroHub manifest lacks expected service action(s): ' + ', '.join(missing))
print(f'All {len(prepare.ORIGINAL_SERVICE_ACTIONS)} preserved service actions are declared; behavior and security unverified')
