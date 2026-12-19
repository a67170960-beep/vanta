package com.vanta;
import com.vanta.core.ModuleRegistry;
import com.vanta.config.ConfigManager;
import com.vanta.events.GameEvents;
import com.vanta.util.Notifications;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import java.io.File;
@Mod(modid = Vanta.MODID, name = Vanta.NAME, version = Vanta.VERSION, clientSideOnly = true)
public final class Vanta {
    public static final String MODID = "vanta";
    public static final String NAME = "VANTA";
    public static final String VERSION = "1.0.0";
    public static Vanta INSTANCE;
    public File configDir;
    public ConfigManager config;
    public ModuleRegistry modules;
    public Notifications notifications = new Notifications();
    public String accentName = "Cyan Violet";
    public int accentA = 0xFF38BDF8, accentB = 0xFFA78BFA;
    public int quality = 1; // 0 PERFORMANCE 1 BALANCED 2 QUALITY
    public float uiScale = 1.0f;
    public static float autoQualityScale = 1.0f;

    @Mod.EventHandler public void preInit(FMLPreInitializationEvent e) {
        INSTANCE = this;
        configDir = new File(e.getModConfigurationDirectory(), MODID);
        if (!configDir.exists()) configDir.mkdirs();
        modules = new ModuleRegistry();
        config = new ConfigManager(this);
        config.loadProfileList();
        config.loadCurrent();
    }
    @Mod.EventHandler public void init(FMLInitializationEvent e) {
        MinecraftForge.EVENT_BUS.register(new GameEvents(this));
        notifications.push("VANTA ready", "Press Right Shift to open the client.");
    }
    public static Vanta get() { return INSTANCE; }
}
