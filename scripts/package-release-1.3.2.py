#!/usr/bin/env python3
"""Package completed 1.3.2 builds; verify metadata, regression logs and jar contents."""
import hashlib,json,pathlib,shutil,zipfile
root=pathlib.Path(__file__).resolve().parents[1];out=root.parent/'dist';entries=[]
for mc in [f'1.21.{i}' for i in range(1,12)]+['26.1','26.1.1','26.1.2','26.2','26.3']:
 p=root if mc=='1.21.11' else root/'versions'/mc
 log=p/('style-fix-build.log' if mc=='1.21.11' else 'release-1.3.2-build.log')
 if not log.exists() or 'BUILD SUCCESSFUL' not in log.read_text() or 'Packet regression checks passed: 643' not in log.read_text():continue
 name=f'online-patpat-1.3.2+{mc}.jar';src=p/'build/libs'/name
 with zipfile.ZipFile(src) as z:
  assert z.testzip() is None
  meta=json.loads(z.read('fabric.mod.json'))
  assert meta['version']==f'1.3.2+{mc}' and meta['depends']['minecraft']==mc
  assert 'zov/flashturbo2021/client/style/PatAuthor.class' in z.namelist()
  assert not any(n.startswith(('net/minecraft/','net/lopymine/','me/enderkill98/')) or n.endswith('.env') for n in z.namelist())
 shutil.copy2(src,out/name)
 entries.append({'minecraft':mc,'filename':name,'sha256':hashlib.sha256(src.read_bytes()).hexdigest(),'checks':643})
(out/'release-1.3.2-builds.json').write_text(json.dumps(entries,indent=2))
(out/'SHA256SUMS-1.3.2').write_text(''.join(f"{e['sha256']}  {e['filename']}\n" for e in entries))
print('Verified:',', '.join(e['minecraft'] for e in entries))
