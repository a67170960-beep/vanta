package com.vanta.core;
import java.util.Locale;
public abstract class Setting {
    public final String name;
    protected Setting(String n) { name = n; }
    public abstract String serialize();
    public abstract void deserialize(String v);
}
public final class BoolSetting extends Setting {
    public boolean value;
    public BoolSetting(String n, boolean d) { super(n); value = d; }
    public String serialize() { return Boolean.toString(value); }
    public void deserialize(String v) { value = Boolean.parseBoolean(v); }
}
public final class NumSetting extends Setting {
    public double value, min, max, step;
    public NumSetting(String n, double d, double mn, double mx, double st) { super(n); value = d; min = mn; max = mx; step = st; }
    public String serialize() { return Double.toString(value); }
    public void deserialize(String v) { try { value = clamp(Double.parseDouble(v)); } catch(Exception ignored){} }
    public double clamp(double v){ if(v<min)v=min; if(v>max)v=max; if(step>0){ v = Math.round(v/step)*step; } return v; }
    public void set(double v){ value = clamp(v); }
}
public final class ModeSetting extends Setting {
    public String value; public final String[] modes;
    public ModeSetting(String n, String d, String... m) { super(n); value=d; modes=m; }
    public String serialize(){ return value; }
    public void deserialize(String v){ for(String s:modes) if(s.equalsIgnoreCase(v)){value=s;break;} }
    public void cycle(){ int i=0; for(int k=0;k<modes.length;k++) if(modes[k].equals(value)) i=k; value=modes[(i+1)%modes.length]; }
}
public final class ColorSetting extends Setting {
    public int value;
    public ColorSetting(String n, int d){ super(n); value=d; }
    public String serialize(){ return Integer.toString(value); }
    public void deserialize(String v){ try{ value=Integer.parseInt(v); }catch(Exception ignored){} }
    public int r(){ return (value>>16)&255; } public int g(){ return (value>>8)&255; } public int b(){ return value&255; }
    public void setRGB(int r,int g,int b){ value=(clamp(r)<<16)|(clamp(g)<<8)|clamp(b); }
    static int clamp(int v){ return v<0?0:(v>255?255:v); }
    public String hex(){ return String.format(Locale.ROOT, "#%02X%02X%02X", r(), g(), b()); }
}
