#!/usr/bin/env python3
"""Package only backports with completed build, network regression and client initialization."""
import hashlib,json,pathlib,shutil,sys,zipfile
root=pathlib.Path(__file__).resolve().parents[1];out=root.parent/'dist'/'backports';out.mkdir(parents=True,exist_ok=True)
versions=sys.argv[1:]
assert versions,'Pass verified Minecraft versions explicitly'
files=[]
for mc in versions:
 project=root/'versions'/mc
 assert 'Packet regression checks passed: 638' in (project/'build.log').read_text()
 assert 'BUILD SUCCESSFUL' in (project/'build.log').read_text()
 smoke=(project/'client-smoke.log').read_text()
 assert 'PatPat reflection initialized successfully' in smoke
 assert 'Registering patpat resource pack' in smoke
 assert not any(s in smoke for s in ['MixinApplyError','InvalidInjectionException','Critical injection failure','MixinTransformerError'])
 name=f'online-patpat-1.3.0+{mc}.jar';src=project/'build/libs'/name
 with zipfile.ZipFile(src) as jar:
  meta=json.loads(jar.read('fabric.mod.json'));assert meta['version']==f'1.3.0+{mc}'; assert meta['depends']['minecraft']==mc
  assert not any(p.startswith(('net/minecraft/','net/lopymine/','me/enderkill98/')) for p in jar.namelist())
  assert 'zov/flashturbo2021/client/network/ProximityPacketBudget.class' in jar.namelist()
 shutil.copy2(src,out/name);files.append(out/name)
(out/'SHA256SUMS').write_text(''.join(f'{hashlib.sha256(p.read_bytes()).hexdigest()}  {p.name}\n' for p in files))
with zipfile.ZipFile(out/'online-patpat-1.3.0-backports.zip','w',zipfile.ZIP_DEFLATED) as z:
 for p in files+[out/'SHA256SUMS']:z.write(p,p.name)
print('Verified and packaged:',', '.join(versions))
