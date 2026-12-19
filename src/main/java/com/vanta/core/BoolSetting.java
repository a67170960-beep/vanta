package com.vanta.core;
public final class BoolSetting extends Setting {
    public boolean value;
    public BoolSetting(String n, boolean d) { super(n); value = d; }
    public String serialize() { return Boolean.toString(value); }
    public void deserialize(String v) { value = Boolean.parseBoolean(v); }
}
