#!/usr/bin/env python3
"""Collect exact release artifacts, verify metadata and write checksums."""
import hashlib
import json
from pathlib import Path
import shutil
from zipfile import ZipFile, ZIP_DEFLATED

root = Path(__file__).resolve().parents[1]
out = root.parent / 'dist'
out.mkdir(exist_ok=True)
versions = ('1.21.11', *(f'1.21.{patch}' for patch in range(1, 11)), '26.1', '26.1.1', '26.1.2', '26.2', '26.3')
files = []
for version in versions:
    project = root if version == '1.21.11' else root / 'versions' / version
    release = '1.3.1' if version == '1.21.11' else '1.3.0'
    name = f'online-patpat-{release}+{version}.jar'
    source = project / 'build' / 'libs' / name
    with ZipFile(source) as jar:
        metadata = json.loads(jar.read('fabric.mod.json'))
        assert metadata['depends']['minecraft'] == version
        assert metadata['version'] == f'{release}+{version}'
        if version == '1.21.11':
            assert metadata['depends']['patpat'] == '>=1.3.1 <1.3.2'
        assert not any(n.startswith('net/minecraft/') or n.startswith('net/lopymine/') for n in jar.namelist())
        assert 'zov/flashturbo2021/client/network/ProximityPacketBudget.class' in jar.namelist()
    shutil.copy2(source, out / name)
    files.append(out / name)
for name in ('README.md', 'VERIFICATION.md'):
    shutil.copy2(root / name, out / name)
    files.append(out / name)
checksums = '\n'.join(f'{hashlib.sha256(p.read_bytes()).hexdigest()}  {p.name}' for p in files) + '\n'
(out / 'SHA256SUMS').write_text(checksums)
files.append(out / 'SHA256SUMS')
with ZipFile(out / 'online-patpat-1.3.0-all-versions.zip', 'w', ZIP_DEFLATED) as archive:
    for path in files:
        archive.write(path, path.name)
print(out)

# Rebuildable source bundle: generated files, downloaded dependencies and game files are excluded.
with ZipFile(out / 'online-patpat-1.3.0-sources.zip', 'w', ZIP_DEFLATED) as archive:
    candidates = list((root / 'src').rglob('*')) + list((root / 'scripts').rglob('*'))
    candidates += list((root / 'gradle').rglob('*'))
    candidates += [root / n for n in ('gradlew', 'gradlew.bat', 'build.gradle', 'settings.gradle', 'common.gradle', 'gradle.properties', 'dependencies.lock.json', 'LICENSE', 'README.md', 'VERIFICATION.md', 'CHANGELOG.md')]
    candidates += list((root / 'docs').rglob('*')) + [root / 'HANDOFF.md']
    candidates += [root / 'versions' / 'gradlew']
    candidates += list((root / 'versions' / 'gradle').rglob('*'))
    for version in versions[1:]:
        candidates += [root / 'versions' / version / n for n in ('build.gradle', 'settings.gradle', 'gradle.properties')]
    for path in candidates:
        if path.is_file() and "__pycache__" not in path.parts:
            archive.write(path, Path('online-patpat') / path.relative_to(root))
