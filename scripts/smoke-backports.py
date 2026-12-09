#!/usr/bin/env python3
"""Run bounded client initialization checks in the caller's isolated display."""
import os,pathlib,subprocess,sys,time,signal
root=pathlib.Path(__file__).resolve().parents[1]
env=dict(os.environ,DISPLAY=':99',LIBGL_ALWAYS_SOFTWARE='1',JAVA_HOME='/usr/lib/jvm/java-21-openjdk',JAVA_TOOL_OPTIONS='-Djdk.lang.Process.launchMechanism=FORK')
for mc in sys.argv[1:]:
 p=root/'versions'/mc
 with (p/'client-smoke.log').open('w') as log:
  process=subprocess.Popen([str(root/'gradlew'),'-p',str(p),'--no-daemon','--max-workers=2','runClient'],stdout=log,stderr=subprocess.STDOUT,env=env,start_new_session=True)
  deadline=time.monotonic()+150
  while process.poll() is None and time.monotonic()<deadline:
   time.sleep(2)
   if 'Registering patpat resource pack' in (p/'client-smoke.log').read_text():
    time.sleep(6)
    break
  if process.poll() is None:
   os.killpg(process.pid,signal.SIGTERM)
   try:process.wait(timeout=10)
   except subprocess.TimeoutExpired:os.killpg(process.pid,signal.SIGKILL)
 s=(p/'client-smoke.log').read_text()
 ok='PatPat reflection initialized successfully' in s and 'Registering patpat resource pack' in s and not any(x in s for x in ('MixinApplyError','InvalidInjectionException','Critical injection failure','MixinTransformerError'))
 print(mc,'INITIALIZED' if ok else 'CHECK LOG',flush=True)
