package com.vanta.core;
import java.util.ArrayList;
import java.util.List;
public class Module {
    public final String id, name, desc, icon, preview;
    public final Category category;
    public boolean enabled;
    public int keybind = -1; // LWJGL key code, -1 none
    public final List<Setting> settings = new ArrayList<Setting>();
    public float hudX = 0.06f, hudY = 0.08f; // relative for HUD modules
    public Module(String id, String name, String desc, Category cat, String icon, String preview) {
        this.id=id; this.name=name; this.desc=desc; category=cat; this.icon=icon; this.preview=preview;
    }
    public BoolSetting bool(String n, boolean d){ BoolSetting s=new BoolSetting(n,d); settings.add(s); return s; }
    public NumSetting num(String n, double d, double mn, double mx, double st){ NumSetting s=new NumSetting(n,d,mn,mx,st); settings.add(s); return s; }
    public ModeSetting mode(String n, String d, String... m){ ModeSetting s=new ModeSetting(n,d,m); settings.add(s); return s; }
    public ColorSetting color(String n, int d){ ColorSetting s=new ColorSetting(n,d); settings.add(s); return s; }
    public void toggle(){ enabled=!enabled; }
    public Setting find(String n){ for(Setting s:settings) if(s.name.equals(n)) return s; return null; }
    public boolean boolVal(String n, boolean d){ Setting s=find(n); return s instanceof BoolSetting ? ((BoolSetting)s).value : d; }
    public double numVal(String n, double d){ Setting s=find(n); return s instanceof NumSetting ? ((NumSetting)s).value : d; }
    public String modeVal(String n, String d){ Setting s=find(n); return s instanceof ModeSetting ? ((ModeSetting)s).value : d; }
    public int colorVal(String n, int d){ Setting s=find(n); return s instanceof ColorSetting ? ((ColorSetting)s).value : d; }
    public void resetSettings(){ for(Setting s:settings){ /* defaults restored by re-registration not available; keep values */ } }
}
