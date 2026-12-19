package com.vanta.core;
public final class NumSetting extends Setting {
    public double value, min, max, step;
    public NumSetting(String n, double d, double mn, double mx, double st) { super(n); value = d; min = mn; max = mx; step = st; }
    public String serialize() { return Double.toString(value); }
    public void deserialize(String v) { try { value = clamp(Double.parseDouble(v)); } catch(Exception ignored){} }
    public double clamp(double v){ if(v<min)v=min; if(v>max)v=max; if(step>0){ v = Math.round(v/step)*step; } return v; }
    public void set(double v){ value = clamp(v); }
}
