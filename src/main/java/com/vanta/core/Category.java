package com.vanta.core;
public enum Category {
    VISUAL("VISUAL", "World, HUD visuals and atmosphere"),
    PVP("PVP", "Combat information and motion tools"),
    HUD("HUD", "On-screen information panels"),
    UTILITIES("UTILITIES", "Client tools and diagnostics"),
    INTERFACE("INTERFACE", "Client interface and personalization"),
    SETTINGS("SETTINGS", "Profiles, quality and client options");
    public final String title, desc;
    Category(String t, String d) { title = t; desc = d; }
}
