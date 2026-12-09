import json,urllib.request,hashlib,pathlib,time
root=pathlib.Path(__file__).resolve().parents[2]
vs=json.load(urllib.request.urlopen('https://api.modrinth.com/v2/project/FMsQviGj/version?check='+str(time.time_ns()),timeout=30))
vs=[v for v in vs if v['version_number'].startswith('1.3.2+')]
for v in vs:
 mc=v['version_number'].split('+')[1]; p=root/'dist'/f'online-patpat-{v["version_number"]}.jar'
 assert v['game_versions']==[mc],v
 assert v['loaders']==['fabric'],v
 f=next(f for f in v['files'] if f['primary'])
 assert hashlib.sha512(p.read_bytes()).hexdigest()==f['hashes']['sha512'],mc
 deps={d['project_id']:d for d in v['dependencies']}
 assert set(deps)=={'P7dR8mSH','dw7LChq9','hOMvyVn6'},(mc,deps)
 assert all(d['dependency_type']=='required' for d in deps.values())
 assert deps['hOMvyVn6']['version_id']==('LqEKJKVP' if mc.startswith('26') else 'BAAQMXWP'),mc
 lock=json.loads((root/'online-patpat/dependencies.lock.json').read_text())
 key='patpat-'+('26.1' if mc.startswith('26.1') else mc)+'.jar'
 expected=lock[key]['url'].split('/versions/')[1].split('/')[0]
 assert deps['dw7LChq9']['version_id']==expected,(mc,deps['dw7LChq9'],expected)
 print(mc,v['id'],'hash and metadata OK')
(root/'dist/modrinth-releases-1.3.2.json').write_text(json.dumps(vs,indent=2)+'\n')
print('Published:',len(vs))
