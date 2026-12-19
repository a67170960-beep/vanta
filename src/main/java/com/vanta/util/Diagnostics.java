package com.vanta.util;
import com.vanta.Vanta;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;
import java.io.File;
import java.lang.management.ManagementFactory;
import java.util.*;
public class Diagnostics {
    public static long modStart = System.currentTimeMillis();
    public static String fpsText(){ return Minecraft.getMinecraft().getDebugFPS()+" FPS"; }
    public static String memoryText(){
        Runtime r=Runtime.getRuntime(); long used=(r.totalMemory()-r.freeMemory())/1048576, tot=r.totalMemory()/1048576, mx=r.maxMemory()/1048576;
        return String.format(Locale.ROOT,"Heap %d / %d MB (max %d)",used,tot,mx);
    }
    public static String renderText(){
        String ren="—", ven="—", gl="—";
        try{ ren=GL11.glGetString(GL11.GL_RENDERER); ven=GL11.glGetString(GL11.GL_VENDOR); gl=GL11.glGetString(GL11.GL_VERSION); }catch(Exception ignored){}
        Minecraft mc=Minecraft.getMinecraft();
        return "GL "+gl+" · "+ren+" · "+ven+" · display "+mc.displayWidth+"x"+mc.displayHeight+" · RD "+mc.gameSettings.renderDistanceChunks+" · FOV "+(int)mc.gameSettings.fovSetting;
    }
    public static String pingText(){
        try{
            Minecraft mc=Minecraft.getMinecraft();
            if(mc.player!=null&&mc.getConnection()!=null){
                net.minecraft.client.network.NetworkPlayerInfo info=mc.getConnection().getPlayerInfo(mc.player.getUniqueID());
                if(info!=null) return info.getResponseTime()+" ms";
            }
        }catch(Exception ignored){}
        return "— (singleplayer or unknown)";
    }
    public static String connectionText(){
        Minecraft mc=Minecraft.getMinecraft();
        if(mc.player==null) return "No world";
        try{
            if(mc.isSingleplayer()) return "Singleplayer · "+mc.getIntegratedServer().getWorldName();
            String addr="—";
            try{ Object srv=mc.getCurrentServerData(); if(srv!=null) addr=String.valueOf(srv.getClass().getMethod("getServerIP").invoke(srv)); }catch(Exception ignored){}
            return "Multiplayer · "+addr+" · "+pingText();
        }catch(Exception e){ return "—"; }
    }
    public static String gameInfo(){
        Minecraft mc=Minecraft.getMinecraft();
        StringBuilder sb=new StringBuilder();
        sb.append("Java ").append(System.getProperty("java.version")).append(" · MC ").append("1.12.2").append(" · VANTA 1.0.0");
        try{ sb.append(" · mods: ").append(net.minecraftforge.fml.common.Loader.instance().getModList().size()); }catch(Exception ignored){}
        sb.append(" · uptime ").append((System.currentTimeMillis()-modStart)/1000).append("s");
        return sb.toString();
    }
    public static List<String> crashTail(int lines, boolean errorsOnly){
        List<String> out=new ArrayList<String>();
        try{
            Minecraft mc=Minecraft.getMinecraft();
            File[] candidates={ new File(mc.gameDir,"logs/latest.log"), new File(mc.gameDir,"crash-reports") };
            File log=candidates[0];
            if(log.exists()){
                List<String> all=java.nio.file.Files.readAllLines(log.toPath(), java.nio.charset.StandardCharsets.UTF_8);
                for(String s: all){ if(errorsOnly && !(s.toLowerCase(Locale.ROOT).contains("error")||s.toLowerCase(Locale.ROOT).contains("exception")||s.toLowerCase(Locale.ROOT).contains("warn"))) continue; out.add(s); }
                while(out.size()>lines) out.remove(0);
                return out;
            }
            File cr=candidates[1]; if(cr.exists()&&cr.isDirectory()){ File[] f=cr.listFiles(); if(f!=null&&f.length>0) out.add(cr.list()[0]+" (open crash-reports folder)"); }
        }catch(Exception e){ out.add("Cannot read logs: "+e.getMessage()); }
        return out;
    }
    public static String resourceText(Vanta mod){
        long cfg=0; try{ File[] f=mod.configDir.listFiles(); if(f!=null) for(File x:f) cfg+=x.length(); }catch(Exception ignored){}
        return "Particles alive "+com.vanta.events.GameEvents.particlesAlive()+" · profiles "+mod.config.profiles.size()+" · config files "+(cfg/1024)+" KB · quality "+(mod.quality==0?"PERFORMANCE":mod.quality==1?"BALANCED":"QUALITY");
    }
    public static String worldInfo(){
        Minecraft mc=Minecraft.getMinecraft();
        if(mc.player==null||mc.world==null) return "No world";
        String biome="—"; try{ biome=String.valueOf(mc.world.getBiomeForCoords(mc.player.getPosition()).getRegistryName()); }catch(Exception ignored){}
        int light=mc.world.getLight(mc.player.getPosition());
        long time=mc.world.getWorldTime()%24000;
        String phase= time<12000?"Day":(time<13800?"Sunset":"Night");
        return "Dim "+mc.player.dimension+" · "+biome+" · time "+time+" ("+phase+") · light@player "+light+" · chunk "+(mc.player.getPosition().getX()>>4)+","+(mc.player.getPosition().getZ()>>4);
    }
    public static String sessionText(){
        long sec=(System.currentTimeMillis()-com.vanta.events.GameEvents.sessionStart)/1000;
        return String.format(Locale.ROOT,"Session %d:%02d:%02d · deaths %d · markers %d · journal %d",sec/3600,(sec/60)%60,sec%60,com.vanta.events.GameEvents.deaths,com.vanta.events.GameEvents.replayMarkers.size(),com.vanta.events.GameEvents.journal.size());
    }
}
