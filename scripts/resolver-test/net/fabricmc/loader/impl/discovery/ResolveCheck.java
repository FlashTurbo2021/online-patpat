package net.fabricmc.loader.impl.discovery;
import java.nio.file.*;
import java.io.*;
import java.util.*;
import java.util.zip.*;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.impl.metadata.*;
public class ResolveCheck {
 static VersionOverrides vo = new VersionOverrides();
 static DependencyOverrides dep = new DependencyOverrides(Paths.get("/tmp/patpat-resolver"));
 static LoaderModMetadata parse(byte[] b) throws Exception { return ModMetadataParser.parseMetadata(new ByteArrayInputStream(b),"fixture",List.of(),vo,dep,false); }
 static ModCandidateImpl plain(String id,String version) throws Exception {return ModCandidateImpl.createPlain(List.of(Paths.get("/tmp/"+id+version+".jar")),parse(("{\"schemaVersion\":1,\"id\":\""+id+"\",\"version\":\""+version+"\"}").getBytes()),false,List.of());}
 public static void main(String[] args) throws Exception {
  byte[] main,nested;
  try(ZipFile z = new ZipFile(args[0])) { main=z.getInputStream(z.getEntry("fabric.mod.json")).readAllBytes(); var e=z.stream().filter(x->x.getName().matches("META-INF/jars/.*proxlib.*\\.jar")).findFirst().orElseThrow(); nested=z.getInputStream(e).readAllBytes(); }
  byte[] lm=null; try(ZipInputStream z = new ZipInputStream(new ByteArrayInputStream(nested))) { for(ZipEntry e; (e=z.getNextEntry())!=null;) if(e.getName().equals("fabric.mod.json")) { lm=z.readAllBytes(); break; }}
  for(boolean external : new boolean[]{false,true}) {
   var lib=ModCandidateImpl.createNested("META-INF/jars/proxlib.jar",1,parse(lm),false,List.of());
   var addon=ModCandidateImpl.createPlain(List.of(Paths.get(args[0])),parse(main),false,new ArrayList<>(List.of(lib))); lib.addParent(addon); lib.updateMinNestLevel(addon);
   var all=new ArrayList<ModCandidateImpl>(); Collections.addAll(all,addon,lib,plain("minecraft",args[1]),plain("java",args[2]),plain("fabricloader","0.19.3"),plain("fabric-api","1.0.0"),plain("patpat",args[3]));
   if(external) all.add(ModCandidateImpl.createPlain(List.of(Paths.get("/tmp/external-proxlib.jar")),parse(lm),false,List.of()));
   var result=ModResolver.resolve(all,EnvType.CLIENT,new HashMap<>()); long n=result.stream().filter(c->c.getId().equals("proxlib")).count(); if(n!=1) throw new AssertionError("selected "+n); System.out.println(args[1]+" external="+external+" selected "+n+" ProxLib");
  }
 }
}
