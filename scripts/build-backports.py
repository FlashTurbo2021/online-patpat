#!/usr/bin/env python3
"""Build requested Fabric backports and retain separate diagnostic logs."""
import concurrent.futures,os,pathlib,subprocess,sys
root=pathlib.Path(__file__).resolve().parents[1]
versions=sys.argv[1:] or [f'1.21.{i}' for i in range(1,11)]
env=dict(os.environ,JAVA_HOME='/usr/lib/jvm/java-21-openjdk',JAVA_TOOL_OPTIONS='-Djdk.lang.Process.launchMechanism=FORK')
def build(mc):
 p=root/'versions'/mc
 with (p/'build.log').open('w') as log:
  result=subprocess.run([str(root/'gradlew'),'-p',str(p),'--no-daemon','--max-workers=2','build'],stdout=log,stderr=subprocess.STDOUT,env=env)
 print(mc,'PASS' if result.returncode==0 else 'FAIL',flush=True)
 return result.returncode
with concurrent.futures.ThreadPoolExecutor(2) as pool: results=list(pool.map(build,versions))
sys.exit(any(results))
