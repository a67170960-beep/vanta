package com.vanta.core;
public abstract class Setting {
    public final String name;
    protected Setting(String n) { name = n; }
    public abstract String serialize();
    public abstract void deserialize(String v);
}
