#!/usr/bin/env python3
"""Verify and package release JARs that passed their build."""
import hashlib, io, json, pathlib, shutil, zipfile
root = pathlib.Path(__file__).resolve().parents[1]
out = root.parent / 'dist' / 'release-1.3.3'
out.mkdir(parents=True, exist_ok=True)
versions = [f'1.21.{n}' for n in range(1, 12)] + ['26.1', '26.1.1', '26.1.2', '26.2', '26.3']
entries = []
for mc in versions:
    project = root if mc == '1.21.11' else root / 'versions' / mc
    log = project / 'release-1.3.3-build.log'
    jar = project / 'build' / 'libs' / f'online-patpat-1.3.3+{mc}.jar'
    if not log.exists() or 'BUILD SUCCESSFUL' not in log.read_text() or not jar.exists():
        print(f'{mc}: missing successful build')
        continue
    with zipfile.ZipFile(jar) as z:
        assert z.testzip() is None
        meta = json.loads(z.read('fabric.mod.json'))
        assert meta['version'] == f'1.3.3+{mc}' and meta['depends']['minecraft'] == mc
        assert 'ProxLib-MIT.txt' in z.namelist()
        assert not any(n.startswith(('net/minecraft/', 'net/lopymine/', 'me/enderkill98/')) or n.endswith('.env') for n in z.namelist())
        nested = [j['file'] for j in meta.get('jars', [])]
        assert len(nested) == 1
        expected = root / 'libs' / ('proxlib-26.1.jar' if mc.startswith('26') else 'proxlib.jar')
        raw = z.read(nested[0])
        assert hashlib.sha256(raw).digest() == hashlib.sha256(expected.read_bytes()).digest()
        with zipfile.ZipFile(io.BytesIO(raw)) as lib:
            assert lib.testzip() is None and json.loads(lib.read('fabric.mod.json'))['id'] == 'proxlib'
    shutil.copy2(jar, out / jar.name)
    entries.append({'minecraft': mc, 'file': jar.name, 'sha256': hashlib.sha256(jar.read_bytes()).hexdigest()})
(out / 'builds.json').write_text(json.dumps(entries, indent=2) + '\n')
print(f'Packaged {len(entries)} of {len(versions)} builds')
if len(entries) != len(versions):
    raise SystemExit(1)
