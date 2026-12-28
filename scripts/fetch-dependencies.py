#!/usr/bin/env python3
"""Fetch pinned upstream dependencies, checking SHA-512 before writing."""
import hashlib
import json
from pathlib import Path
from urllib.request import Request, urlopen
from zipfile import ZipFile

from patch_proxlib import patch_proxlib

root = Path(__file__).resolve().parents[1]
libs = root / 'libs'
libs.mkdir(exist_ok=True)
for name, spec in json.loads((root / 'dependencies.lock.json').read_text()).items():
    path = libs / name
    if path.exists() and hashlib.sha512(path.read_bytes()).hexdigest() == spec['sha512']:
        print(f'{name}: verified')
        continue
    if 'extract_from' in spec:
        with ZipFile(libs / spec['extract_from']) as archive:
            data = archive.read(spec['member'])
    else:
        request = Request(spec['url'], headers={'User-Agent': 'OnlinePatPat-build/1.3.0'})
        with urlopen(request, timeout=90) as response:
            data = response.read()
    if hashlib.sha512(data).hexdigest() != spec['sha512']:
        raise SystemExit(f'SHA-512 mismatch: {name}')
    path.write_bytes(data)
    print(f'{name}: fetched and verified')

upstream_proxlib = (libs / 'proxlib-26.1.jar').read_bytes()
for version, minecraft_versions in [('26.3', '26.3'), ('26.4', ['26.4', '26.4.1'])]:
    patched_path = libs / f'proxlib-{version}.jar'
    patched = patch_proxlib(upstream_proxlib, version, minecraft_versions)
    if not patched_path.exists() or patched_path.read_bytes() != patched:
        patched_path.write_bytes(patched)
    print(f'{patched_path.name}: patched from verified ProxLib 0.2.4')
