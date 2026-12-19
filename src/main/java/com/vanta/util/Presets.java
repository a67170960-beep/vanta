package com.vanta.util;
import com.vanta.Vanta;
import com.vanta.core.Module;
public class Presets {
    public static void apply(String name){
        Vanta mod=Vanta.get(); if(mod==null) return;
        // turn everything off first for a clean profile
        for(Module m: mod.modules.all()) m.enabled=false;
        if(name.equalsIgnoreCase("Clean PvP")){
            enable(mod,"fps_display","keystrokes","coordinates","custom_crosshair","armor_hud","custom_hotbar","combo_counter","effect_timeline","weapon_condition","movement_state");
            setNum(mod,"fps_display","Update Hz",4);
            setMode(mod,"quality_engine","Mode","Performance");
            mod.quality=0;
        } else if(name.equalsIgnoreCase("Cinematic")){
            enable(mod,"aurora_sky","cinematic_edges","particles","light_trails","smooth_zoom","item_showcase","impact_cinema");
            setMode(mod,"quality_engine","Mode","Quality"); mod.quality=2;
            setMode(mod,"aurora_sky","Quality","Quality");
        } else if(name.equalsIgnoreCase("Performance")){
            enable(mod,"fps_display","coordinates","custom_crosshair");
            setMode(mod,"quality_engine","Mode","Performance"); mod.quality=0;
            setNum(mod,"particles","Count",12);
        } else if(name.equalsIgnoreCase("Creator")){
            enable(mod,"screenshot_studio","item_showcase","material_studio","inventory_atelier","chrono_design","session_timer","world_information","game_inspector","fps_display","coordinates");
            setMode(mod,"quality_engine","Mode","Balanced"); mod.quality=1;
        }
        mod.config.saveCurrent();
        mod.notifications.push("Preset Gallery", name+" applied");
    }
    private static void enable(Vanta mod,String... ids){ for(String id:ids){ Module m=mod.modules.byId(id); if(m!=null) m.enabled=true; } }
    private static void setNum(Vanta mod,String id,String name,double v){ Module m=mod.modules.byId(id); if(m==null)return; com.vanta.core.Setting s=m.find(name); if(s instanceof com.vanta.core.NumSetting) ((com.vanta.core.NumSetting)s).set(v); }
    private static void setMode(Vanta mod,String id,String name,String v){ Module m=mod.modules.byId(id); if(m==null)return; com.vanta.core.Setting s=m.find(name); if(s instanceof com.vanta.core.ModeSetting) ((com.vanta.core.ModeSetting)s).deserialize(v); }
}
