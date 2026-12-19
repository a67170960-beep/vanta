package com.vanta.core;
import java.util.Locale;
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
