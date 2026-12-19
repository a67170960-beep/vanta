package com.vanta.config;
import com.vanta.Vanta;
import com.vanta.core.Module;
import com.vanta.core.Setting;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
public class ConfigManager {
    private final Vanta mod;
    public String currentProfile = "default";
    public final List<String> profiles = new ArrayList<String>();
    private boolean dirty; private long lastSave;
    public ConfigManager(Vanta m){ mod=m; }
    private File fileFor(String p){
        String safe = p.replaceAll("[^a-zA-Z0-9_\\-]", "_");
        if(safe.isEmpty()) safe="default";
        return new File(mod.configDir, safe + ".vanta.cfg");
    }
    public void loadProfileList(){
        profiles.clear();
        File[] f = mod.configDir.listFiles();
        if(f!=null) for(File x:f) if(x.getName().endsWith(".vanta.cfg")) profiles.add(x.getName().replace(".vanta.cfg",""));
        if(profiles.isEmpty()) profiles.add("default");
        if(!profiles.contains("default")) profiles.add("default");
    }
    public boolean exists(String p){ return fileFor(p).exists(); }
    public void loadCurrent(){ loadProfile(currentProfile); }
    public void loadProfile(String p){
        File f = fileFor(p); if(!f.exists()){ currentProfile=p; return; }
        try{
            List<String> lines = Files.readAllLines(f.toPath(), StandardCharsets.UTF_8);
            for(String line: lines){
                line=line.trim(); if(line.isEmpty()||line.startsWith("#")) continue;
                int eq=line.indexOf('='); if(eq<=0) continue;
                String key=line.substring(0,eq), val=line.substring(eq+1);
                if(key.startsWith("module:")){
                    String rest=key.substring(7); int dot=rest.indexOf('.');
                    if(dot>0){
                        String mid=rest.substring(0,dot), sname=rest.substring(dot+1);
                        Module m=mod.modules.byId(mid); if(m!=null){ Setting s=m.find(sname); if(s!=null) s.deserialize(val); }
                    }
                } else if(key.startsWith("enabled:")){
                    Module m=mod.modules.byId(key.substring(8)); if(m!=null) m.enabled=Boolean.parseBoolean(val);
                } else if(key.startsWith("keybind:")){
                    Module m=mod.modules.byId(key.substring(8)); if(m!=null){ try{m.keybind=Integer.parseInt(val);}catch(Exception ignored){} }
                } else if(key.equals("quality")){ try{mod.quality=Integer.parseInt(val);}catch(Exception ignored){} }
                else if(key.equals("uiScale")){ try{mod.uiScale=Float.parseFloat(val);}catch(Exception ignored){} }
                else if(key.equals("accent")){ try{mod.accentA=Integer.parseInt(val);}catch(Exception ignored){} }
            }
            currentProfile=p;
        }catch(Exception e){
            // Never destroy user config on read error: keep a .bak copy.
            try{ Files.copy(f.toPath(), new File(mod.configDir, p+".bad.bak").toPath(), StandardCopyOption.REPLACE_EXISTING); }catch(Exception ignored){}
            try{ mod.notifications.push("Config error", "Profile kept safe as .bad.bak"); }catch(Exception ignored){}
        }
    }
    public void saveCurrent(){ saveProfile(currentProfile); }
    public void markDirty(){ dirty=true; }
    public void maybeAutosave(){
        if(!dirty) return;
        long now=System.currentTimeMillis();
        if(now-lastSave>800){ saveCurrent(); dirty=false; lastSave=now; }
    }
    public void saveProfile(String p){
        File f=fileFor(p);
        try{
            StringBuilder sb=new StringBuilder();
            sb.append("# VANTA profile ").append(p).append(" v1\n");
            sb.append("quality=").append(mod.quality).append("\n");
            sb.append("uiScale=").append(mod.uiScale).append("\n");
            sb.append("accent=").append(mod.accentA).append("\n");
            for(Module m: mod.modules.all()){
                sb.append("enabled:").append(m.id).append("=").append(m.enabled).append("\n");
                sb.append("keybind:").append(m.id).append("=").append(m.keybind).append("\n");
                for(Setting s:m.settings) sb.append("module:").append(m.id).append(".").append(s.name).append("=").append(s.serialize()).append("\n");
            }
            File tmp=new File(mod.configDir, p+".tmp");
            Files.write(tmp.toPath(), sb.toString().getBytes(StandardCharsets.UTF_8));
            try{ Files.move(tmp.toPath(), f.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
            catch(Exception e){ Files.move(tmp.toPath(), f.toPath(), StandardCopyOption.REPLACE_EXISTING); }
            if(!profiles.contains(p)) profiles.add(p);
            currentProfile=p;
        }catch(Exception e){
            try{ mod.notifications.push("Save failed", e.getMessage()); }catch(Exception ignored){}
        }
    }
    public String exportCurrent(){
        StringBuilder sb=new StringBuilder();
        sb.append("# VANTA export\nquality=").append(mod.quality).append("\nuiScale=").append(mod.uiScale).append("\naccent=").append(mod.accentA).append("\n");
        for(Module m: mod.modules.all()){
            sb.append("enabled:").append(m.id).append("=").append(m.enabled).append("\n");
            sb.append("keybind:").append(m.id).append("=").append(m.keybind).append("\n");
            for(Setting s:m.settings) sb.append("module:").append(m.id).append(".").append(s.name).append("=").append(s.serialize()).append("\n");
        }
        return sb.toString();
    }
    public boolean importText(String text, String profile){
        if(text==null||text.isEmpty()) return false;
        try{
            File f=fileFor(profile);
            Files.write(f.toPath(), text.getBytes(StandardCharsets.UTF_8));
            loadProfile(profile); saveCurrent(); return true;
        }catch(Exception e){ return false; }
    }
    public boolean deleteProfile(String p){
        if(p.equals("default")) return false;
        boolean ok=fileFor(p).delete();
        if(ok){ profiles.remove(p); if(currentProfile.equals(p)){ currentProfile="default"; loadCurrent(); } }
        return ok;
    }
}
