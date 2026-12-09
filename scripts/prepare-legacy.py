#!/usr/bin/env python3
"""Generate explicit Minecraft 1.21 adapters without changing shared modern sources."""
import pathlib,sys,shutil,re
root=pathlib.Path(__file__).resolve().parents[1]; mc=sys.argv[1]; out=pathlib.Path(sys.argv[2]); patch=int(mc.split('.')[-1])
if out.exists():shutil.rmtree(out)
for src in (root/'src/client/java').rglob('*.java'):
 s=src.read_text()
 if patch<=10:s=re.sub(r'\bIdentifier\b', 'ResourceLocation', s)
 if patch<=10:s=s.replace('net.minecraft.util.Util','net.minecraft.Util')
 if patch not in (2,3):
  s=s.replace('PatPatClientRenderer$PatPacket','PatPatClientRenderer$PacketPat')
  if src.name=='PatPatClientProxLibPacketManagerMixin.java':
   s=s[:s.index('    @Inject(method = "encodeProxyPatPacket"')]+ '}\n'
   s=s.replace('minecraft.startsWith("26.1")','true')
 if src.name=='NoPatPatConfigScreen.java':
  if patch in (2,3,4,5):
   s=s.replace('net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED', 'net.minecraft.client.renderer.RenderType::guiTextured')
  elif patch==1:
   s=s.replace('graphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, animation.getTexture(),\n                x + (size - drawWidth) / 2, y + (size - drawHeight) / 2,\n                (float) (frame * frameWidth), 0.0F, drawWidth, drawHeight,', 'graphics.blit(animation.getTexture(),\n                x + (size - drawWidth) / 2, y + (size - drawHeight) / 2, drawWidth, drawHeight,\n                (float) (frame * frameWidth), 0.0F,')
 dest=out/src.relative_to(root/'src/client/java');dest.parent.mkdir(parents=True,exist_ok=True);dest.write_text(s)
