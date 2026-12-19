package com.vanta.core;
public final class ModeSetting extends Setting {
    public String value; public final String[] modes;
    public ModeSetting(String n, String d, String... m) { super(n); value=d; modes=m; }
    public String serialize(){ return value; }
    public void deserialize(String v){ for(String s:modes) if(s.equalsIgnoreCase(v)){value=s;break;} }
    public void cycle(){ int i=0; for(int k=0;k<modes.length;k++) if(modes[k].equals(value)) i=k; value=modes[(i+1)%modes.length]; }
}
