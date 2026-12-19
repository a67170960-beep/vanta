package com.vanta.core;
import java.util.*;
public class ModuleRegistry {
    private final List<Module> list = new ArrayList<Module>();
    private final Map<String, Module> byId = new HashMap<String, Module>();
    public ModuleRegistry(){ registerAll(); }
    public List<Module> all(){ return list; }
    public Module byId(String id){ return byId.get(id); }
    public List<Module> byCategory(Category c){ List<Module> r=new ArrayList<Module>(); for(Module m:list) if(m.category==c) r.add(m); return r; }
    private Module add(Module m){ list.add(m); byId.put(m.id,m); return m; }
    private Module m(String id,String n,String d,Category c,String i,String p){ return add(new Module(id,n,d,c,i,p)); }

    private void commonVisual(Module x){
        x.color("Tint", 0x38BDF8); x.num("Opacity",0.85,0.1,1,0.05); x.num("Scale",1,0.6,1.6,0.1);
    }

    private void registerAll(){
        // ===== VISUAL =====
        Module fps=m("fps_display","FPS Display","Live frames-per-second counter with history sparkline.",Category.VISUAL,"FPS","Counter with sparkline");
        fps.num("Update Hz",4,1,20,1); fps.bool("Graph",true); fps.bool("Background",true); commonVisual(fps);
        Module keys=m("keystrokes","Keystrokes","Shows WASD, mouse buttons and space currently pressed.",Category.VISUAL,"KEY","WASD tile grid");
        keys.bool("Mouse buttons",true); keys.bool("CPS",true); keys.num("Tile opacity",0.75,0.1,1,0.05); commonVisual(keys);
        Module coords=m("coordinates","Coordinates","Position, biome, facing and chunk information.",Category.VISUAL,"XYZ","XYZ read-out");
        coords.bool("Biome",true); coords.bool("Direction",true); coords.bool("Chunk",false); commonVisual(coords);
        Module cross=m("custom_crosshair","Custom Crosshair","Adjustable crosshair with gap, length, thickness and dot.",Category.VISUAL,"+","Crosshair");
        cross.num("Gap",3,0,12,1); cross.num("Length",6,2,20,1); cross.num("Thickness",2,1,6,1); cross.bool("Center dot",true); cross.color("Color",0xFFFFFF); cross.bool("Outline",true);
        Module fb=m("fullbright","Fullbright","Client gamma boost for dark areas. Visual only, server-encoded brightness unchanged.",Category.VISUAL,"SUN","Gamma slider");
        fb.num("Gamma",10,1,20,1); fb.enabled=false;
        Module esp=m("esp_boxes","ESP Boxes","3D boxes around nearby players (visual only, through walls off).",Category.VISUAL,"ESP","Player boxes");
        esp.color("Player color",0xFF6B6B); esp.color("Mob color",0xFACC15); esp.bool("Mobs",true); esp.bool("Through walls",false); esp.num("Max distance",64,16,256,8);
        Module tr=m("tracers","Tracers","Lines from screen centre to nearby players.",Category.VISUAL,"TR","Lines to players");
        tr.color("Color",0x38BDF8); tr.bool("Mobs",false); tr.num("Max distance",64,16,256,8);
        Module nt=m("nametags","Nametags","Floating marker above nearby players' heads.",Category.VISUAL,"TAG","Head markers");
        nt.color("Color",0xFFFFFF); nt.bool("Mobs",false);

        Module zoom=m("smooth_zoom","Smooth Zoom","Hold-to-zoom with smooth FOV easing. Key is configurable in controls.",Category.VISUAL,"ZOOM","Zoom lens");
        zoom.num("Zoom factor",4,1.5,12,0.5); zoom.num("Smoothness",0.18,0.02,0.6,0.02); zoom.num("Hold threshold",0.12,0.02,0.5,0.02);
        Module amb=m("world_ambience","World Ambience","Time-of-day tint and fog colour easing for mood.",Category.VISUAL,"AMB","Ambience swatches");
        amb.mode("Mood","Dawn","Dawn","Day","Dusk","Night","Custom"); amb.num("Fog density",0.6,0,1.5,0.05); amb.bool("Animate slowly",true); amb.color("Fog tint",0x8FB8FF);
        Module part=m("particles","Ambient Particles","Lightweight floating motes around the player. Capped for mobile GPUs.",Category.VISUAL,"DUST","Particle field");
        part.num("Count",48,0,160,8); part.num("Speed",0.4,0.05,2,0.05); part.num("Size",2,1,6,0.5); part.color("Color",0xA5F3FC); part.bool("Glow blend",false);
        Module armor=m("armor_hud","Armor HUD","Worn armor durability bars beside the hotbar.",Category.VISUAL,"ARM","Armor slots");
        armor.bool("Show %",true); armor.num("Scale",1,0.6,1.6,0.1); armor.color("Bar color",0x38BDF8);
        Module hot=m("custom_hotbar","Custom Hotbar","Glass hotbar with selected-slot glow and item counts.",Category.VISUAL,"BAR","Hotbar strip");
        hot.bool("Glass",true); hot.num("Opacity",0.7,0.1,1,0.05); hot.color("Glow",0xA78BFA); hot.bool("Count labels",true);
        // extra visual
        Module aur=m("aurora_sky","Aurora Sky","Animated gradient sky tint. Rendered with cached gradient quads; no per-frame allocation.",Category.VISUAL,"AUR","Aurora waves");
        aur.num("Intensity",0.6,0,1,0.05); aur.num("Speed",0.3,0.05,2,0.05); aur.color("Color A",0x38BDF8); aur.color("Color B",0xA78BFA); aur.mode("Quality","Balanced","Performance","Balanced","Quality");
        Module mat=m("material_studio","Material Studio","Adjust selected item/armor material tint in HUD previews and showcase.",Category.VISUAL,"MAT","Material swatches");
        mat.color("Tint",0xE0F2FE); mat.num("Roughness feel",0.5,0,1,0.05); mat.mode("Finish","Matte","Gloss","Metal"); mat.num("Preview size",1,0.6,1.6,0.1);
        Module trail=m("light_trails","Light Trails","Short fading trails behind swinging hand / sprinting. Strict particle cap.",Category.VISUAL,"TRAIL","Trail ribbon");
        trail.num("Length",16,4,60,2); trail.num("Width",2,1,6,0.5); trail.color("Color",0x38BDF8); trail.bool("Only while sprinting",false);
        Module bio=m("biome_color_dna","Biome Color DNA","Reads current biome and derives a matching accent palette.",Category.VISUAL,"DNA","Biome palette");
        bio.bool("Apply to UI accent",false); bio.num("Saturation",0.7,0,1,0.05); bio.mode("Palette","Auto","Cool","Warm","Verdant","Barren");
        Module sig=m("block_signature","Block Signature","Shows the block/item you are looking at with registry name.",Category.VISUAL,"SIG","Block card");
        sig.bool("Show hardness note",true); sig.bool("Show unlocalized name",true); commonVisual(sig);
        Module inv=m("inventory_atelier","Inventory Atelier","Styling presets for the inventory screen accent and panels (GUI overlay).",Category.VISUAL,"INV","Inventory frame");
        inv.mode("Frame","Obsidian","Frost","Violet"); inv.num("Panel opacity",0.72,0.1,1,0.05); inv.bool("Rounded glow",true);
        Module show=m("item_showcase","Item Showcase","Large preview of held item with name, lore and enchantments.",Category.VISUAL,"SHOW","Item card");
        show.num("Scale",1.4,0.8,2.4,0.1); show.bool("Lore",true); show.bool("Enchants",true);
        Module cine=m("cinematic_edges","Cinematic Edges","Subtle vignette + letterbox option. Cheap quad overlay, off in Performance mode.",Category.VISUAL,"FILM","Vignette");
        cine.num("Vignette",0.35,0,1,0.05); cine.num("Letterbox",0,0,0.18,0.01); cine.bool("Only in F5",false);
        Module chrono=m("chrono_design","Chrono Design","Live clock + session day counter styled as a glass chip.",Category.VISUAL,"CLK","Clock chip");
        chrono.bool("24h",true); chrono.bool("Show date",false); commonVisual(chrono);
        Module arch=m("hud_architect","HUD Architect","Draggable HUD element positions stored per profile. Open Workspace Editor in Utilities.",Category.VISUAL,"GRID","Layout grid");
        arch.num("Grid snap",8,0,32,2); arch.bool("Show guides",true); arch.bool("Compact mode",false);
        // merged extras
        Module chat=m("chat_designer","Chat Designer","Chat background opacity, width and accent for mentions.",Category.VISUAL,"CHAT","Chat bubble");
        chat.num("Background opacity",0.55,0,1,0.05); chat.num("Width scale",1,0.6,1.4,0.05); chat.color("Mention color",0xFACC15); chat.bool("Compact lines",true);
        Module tabl=m("tablist_designer","Tablist Designer","Tab list panel opacity and ping-bar style.",Category.VISUAL,"TAB","Player list");
        tabl.num("Opacity",0.75,0.1,1,0.05); tabl.bool("Ping bars",true); tabl.color("Header tint",0x38BDF8);
        Module ench=m("enchant_glow","Enchant Glow","Extra glint intensity hint in Item Showcase / hotbar previews.",Category.VISUAL,"GLINT","Glint");
        ench.num("Intensity",0.7,0,1,0.05); ench.num("Speed",1,0.1,3,0.1);
        Module namep=m("nameplate_designer","Nameplate Designer","Nameplate background and distance fade for nearby players.",Category.VISUAL,"NAME","Nameplate");
        namep.num("Opacity",0.65,0.1,1,0.05); namep.num("Max distance",32,8,96,4); namep.bool("Health bar",true); namep.color("Bar color",0x4ADE80);

        // ===== PVP (information/motion only) =====
        Module blade=m("blade_motion","Blade Motion","Swing arc ghost showing your current swing amplitude. Visual only.",Category.PVP,"BLADE","Arc ghost");
        blade.num("Arc opacity",0.5,0,1,0.05); blade.num("Trail length",12,2,40,2); blade.color("Color",0xE0F2FE);
        Module rhythm=m("click_rhythm","Click Rhythm","Clicks-per-second meter and rhythm sparkline for mouse buttons.",Category.PVP,"CPS","Rhythm graph");
        rhythm.mode("Button","Left","Right","Both"); rhythm.num("Window sec",2,0.5,6,0.5); rhythm.bool("Graph",true);
        Module echo=m("motion_echo","Motion Echo","Fading ghost positions of your recent path while moving.",Category.PVP,"ECHO","Ghost dots");
        echo.num("Ghosts",8,2,24,1); echo.num("Fade sec",1.2,0.3,3,0.1); echo.color("Color",0xA78BFA);
        Module mstate=m("movement_state","Movement State","Sprint / sneak / jump / on-ground state chips.",Category.PVP,"MOVE","State chips");
        mstate.bool("Velocity",true); mstate.bool("Direction",true); commonVisual(mstate);
        Module impact=m("impact_cinema","Impact Cinema","Brief screen-edge pulse + vignette flash when you take damage. No gameplay change.",Category.PVP,"HIT","Impact flash");
        impact.num("Intensity",0.6,0,1,0.05); impact.num("Duration",0.35,0.1,1,0.05); impact.color("Color",0xF87171);
        Module duel=m("duel_clock","Duel Clock","Manual start/stop duel timer with round counter.",Category.PVP,"DUEL","Duel timer");
        duel.num("Round length",120,10,600,10); duel.bool("Count up",false); duel.bool("Sound ping at end",true);
        Module etl=m("effect_timeline","Effect Timeline","Active potion effect bars with remaining time.",Category.PVP,"FX","Effect bars");
        etl.bool("Icons",true); etl.num("Scale",1,0.6,1.5,0.1); etl.bool("Hide when none",true);
        Module hand=m("hand_atelier","Hand Atelier","First-person hand/item transform. Opens Swing Studio settings.",Category.PVP,"HAND","Hand preview");
        hand.num("Hand X",0, -0.4,0.4,0.02); hand.num("Hand Y",0,-0.4,0.4,0.02); hand.num("Hand Z",0,-0.4,0.4,0.02); hand.num("Scale",1,0.5,1.8,0.05);
        Module strafe=m("strafe_compass","Strafe Compass","Compass strip showing yaw and cardinal direction while strafing.",Category.PVP,"COMPASS","Compass strip");
        strafe.num("Width",220,120,420,10); strafe.bool("Show degrees",true);
        Module journal=m("combat_journal","Combat Journal","Local log of damage dealt/taken, entries and session stats. Stored only on client.",Category.PVP,"LOG","Journal list");
        journal.bool("Log healing",true); journal.bool("Log deaths",true); journal.num("Max entries",200,50,1000,50);
        Module combo=m("combo_counter","Combo Counter","Counts consecutive hits you land within a window (client-side observation only).",Category.PVP,"COMBO","Combo big number");
        combo.num("Window sec",3,1,8,0.5); combo.num("Scale",1.4,0.8,2.4,0.1); combo.color("Color",0xFACC15);
        Module practice=m("practice_timer","Practice Timer","Countdown for practice routines with presets.",Category.PVP,"TIMER","Practice timer");
        practice.num("Minutes",5,1,30,1); practice.bool("Auto-loop",false);
        Module weapon=m("weapon_condition","Weapon Condition","Durability of held weapon/armor with warning thresholds.",Category.PVP,"COND","Durability bar");
        weapon.num("Warn below %",25,5,80,5); weapon.bool("Break warning flash",true);
        Module consum=m("consumable_tracker","Consumable Tracker","Counts food/potions used this session and remaining in inventory.",Category.PVP,"EAT","Consumable chips");
        consum.bool("Food",true); consum.bool("Potions",true); consum.num("Scale",1,0.7,1.5,0.1);

        // ===== HUD category (layout mirrors) =====
        Module fpsH=m("hud_fps","HUD · FPS","Dedicated HUD-layout version of FPS Display (position saved separately).",Category.HUD,"FPS","HUD chip");
        fpsH.num("Scale",1,0.6,1.6,0.1); fpsH.bool("Graph",true);
        Module pingH=m("hud_ping","HUD · Ping","Current connection ping.",Category.HUD,"PING","Ping chip");
        pingH.num("Update sec",1,0.3,3,0.1); pingH.color("Good color",0x4ADE80);
        Module posH=m("hud_position","HUD · Position","Compact XYZ + direction.",Category.HUD,"POS","Position chip");
        posH.bool("Biome",true); posH.bool("Light level",false);
        Module effH=m("hud_effects","HUD · Effects","Compact active effects.",Category.HUD,"FX","Effect chips");
        effH.num("Scale",1,0.6,1.5,0.1);
        Module keyH=m("hud_keystrokes","HUD · Keystrokes","Compact keystroke tiles.",Category.HUD,"KEY","Key tiles");
        keyH.bool("CPS",true);

        // ===== UTILITIES 1-8 GAME CONTROL =====
        Module qs=m("quick_settings","Quick Settings","Render distance, FOV, clouds, particles and music sliders. Applies via Minecraft options.",Category.UTILITIES,"QS","Sliders");
        qs.num("Render distance",12,2,32,1); qs.num("FOV",90,60,130,5); qs.mode("Clouds","Fancy","Off","Fast"); qs.mode("Particles","All","Decreased","Minimal");
        Module prof=m("profile_switcher","Profile Switcher","Switch, create and delete VANTA profiles.",Category.UTILITIES,"PROF","Profile cards");
        prof.bool("Autosave on switch",true); prof.bool("Confirm delete",true);
        Module cfgm=m("config_manager","Config Manager","Import/export profile text to clipboard/file. Invalid files are rejected safely.",Category.UTILITIES,"CFG","Config card");
        cfgm.bool("Backup before import",true); cfgm.mode("Format","VANTA cfg","JSON");
        Module shot=m("screenshot_studio","Screenshot Studio","Take a screenshot to the Minecraft screenshots folder with a chosen size hint.",Category.UTILITIES,"SHOT","Camera card");
        shot.mode("Naming","Timestamp","Counter","Custom"); shot.bool("Hide HUD",false); shot.num("Delay sec",0,0,3,0.5);
        Module replay=m("replay_marker","Replay Marker","Bookmark moments (time + position) to review later in this session.",Category.UTILITIES,"MARK","Bookmark");
        replay.num("Max markers",32,4,128,4); replay.bool("Auto-mark on damage",false); replay.color("Color",0xFACC15);
        Module sess=m("session_timer","Session Timer","Elapsed play time, world changes and deaths this session.",Category.UTILITIES,"SESS","Session chip");
        sess.bool("Show deaths",true); sess.bool("Show world time",true);
        Module world=m("world_information","World Information","Dimension, biome, seed (if exposed), time, difficulty, light at player.",Category.UTILITIES,"WORLD","World card");
        world.bool("Light at player",true); world.bool("Chunk coords",true); world.bool("Moon phase",true);
        Module insp=m("game_inspector","Game Inspector","Java version, Forge/Minecraft version, display mode, loaded mods count.",Category.UTILITIES,"INFO","Inspector");
        insp.bool("List mods",true); insp.num("List limit",40,5,200,5);

        // 9-16 interface tools
        Module qmenu=m("quick_menu","Quick Menu","Radial quick-access panel (open with its keybind).",Category.UTILITIES,"QM","Radial menu");
        qmenu.num("Radius",110,60,200,5); qmenu.bool("Animations",true); qmenu.mode("Layout","Radial","Bar");
        Module search=m("module_search","Module Search","Search every VANTA module by name, category and description.",Category.UTILITIES,"SEARCH","Search");
        search.bool("Search settings too",true); search.bool("Highlight matches",true);
        Module kb=m("keybind_manager","Keybind Manager","Click a module then press a key to bind it. Esc clears.",Category.UTILITIES,"KEYS","Keybind list");
        kb.bool("Show conflicts",true); kb.bool("Global toggle hotkey",true);
        Module notif=m("notification_center","Notification Center","Stacked glass notifications + history.",Category.UTILITIES,"BELL","Toasts");
        notif.num("Duration sec",5,2,12,1); notif.num("Max stacked",4,1,8,1); notif.mode("Position","Top Right","Bottom Right","Top Left");
        Module clip=m("clipboard_panel","Clipboard Panel","Remembers texts you copy inside VANTA (export/import strings). Session-only.",Category.UTILITIES,"CLIP","Clipboard");
        clip.num("History",20,5,100,5); clip.bool("Mask long text",true);
        Module scaleU=m("ui_scale_studio","UI Scale Studio","Global VANTA UI scale 0.75–1.5.",Category.UTILITIES,"SCALE","Scale slider");
        scaleU.num("Scale",1,0.75,1.5,0.05);
        Module theme=m("theme_library","Theme Library","Built-in VANTA themes. Accent colours apply to glass edges.",Category.UTILITIES,"THEME","Theme cards");
        theme.mode("Theme","Cyan Violet","Aurora","Ember","Verdant","Mono");
        Module iconS=m("icon_studio","Icon Studio","Icon style: line / filled / minimal glyphs. Size and stroke options.",Category.UTILITIES,"ICON","Icon grid");
        iconS.mode("Style","Line","Filled","Minimal"); iconS.num("Size",1,0.7,1.5,0.05); iconS.num("Stroke",1,0.5,2,0.25);

        // 17-24 diagnostics
        Module fpsm=m("fps_monitor","FPS Monitor","Rolling FPS average, 1% low estimate and frame-time sparkline.",Category.UTILITIES,"FPSM","FPS monitor");
        fpsm.num("History sec",10,3,30,1); fpsm.num("Warn below",30,10,120,5);
        Module mem=m("memory_monitor","Memory Monitor","JVM heap used/free/max and GC-friendly sampling (5 Hz).",Category.UTILITIES,"MEM","Memory bar");
        mem.num("Sample Hz",2,1,10,1); mem.bool("Show %",true);
        Module rend=m("render_inspector","Render Inspector","Renderer, GL version string, display size, FOV, render distance.",Category.UTILITIES,"GPU","Render info");
        rend.bool("Show GL vendor",true); rend.bool("Show display",true);
        Module pingm=m("ping_monitor","Ping Monitor","Server ping from player list entry; history graph.",Category.UTILITIES,"PINGM","Ping graph");
        pingm.num("History",60,20,300,20); pingm.num("Warn above ms",150,50,500,10);
        Module conn=m("connection_info","Connection Info","Server address, brand and latency if connected; singleplayer otherwise.",Category.UTILITIES,"NET","Connection");
        conn.bool("Show address",true); conn.bool("Show world folder",false);
        Module perf=m("performance_advisor","Performance Advisor","Watches FPS and suggests VANTA quality / particle / render-distance changes. Never changes settings silently.",Category.UTILITIES,"ADVICE","Advisor");
        perf.num("Check every sec",5,2,20,1); perf.bool("Auto-suggest quality",true); perf.bool("Toast tips",true);
        Module crash=m("crash_log_viewer","Crash Log Viewer","Tails latest.log / crash-reports in your Minecraft folder (read-only, capped).",Category.UTILITIES,"LOGV","Log viewer");
        crash.num("Lines",120,20,500,20); crash.bool("Errors only",false); crash.bool("Refresh manual",true);
        Module resm=m("resource_monitor","Resource Monitor","VANTA resource use: particles alive, cached textures, config size.",Category.UTILITIES,"RES","Resources");
        resm.num("Sample sec",2,1,10,1); resm.bool("Show config size",true);

        // 25-26 personalization
        Module work=m("workspace_editor","Workspace Editor","Drag HUD chips on the preview canvas; positions persist per profile.",Category.UTILITIES,"WS","Canvas");
        work.num("Snap px",8,0,32,2); work.bool("Guides",true); work.bool("Compact preview",false);
        Module preset=m("preset_gallery","Preset Gallery","Ready-made VANTA profiles: Clean PvP, Cinematic, Performance, Creator.",Category.UTILITIES,"GAL","Preset cards");
        preset.bool("Confirm apply",true); preset.num("Particles in Performance",12,0,60,4);

        // ===== INTERFACE =====
        Module glass=m("liquid_glass","Liquid Glass Interface","Master switch for the dark liquid-glass panels, blur backdrop and edge glow.",Category.INTERFACE,"GLASS","Glass window");
        glass.num("Blur strength",0.7,0,1,0.05); glass.num("Panel opacity",0.72,0.3,1,0.02); glass.num("Edge glow",0.8,0,1,0.05); glass.num("Corner radius",12,4,28,1); glass.mode("Quality","Balanced","Performance","Balanced","Quality");
        Module anim=m("ui_animation","UI Animation","Open/close easing and hover transitions.",Category.INTERFACE,"ANIM","Easing curves");
        anim.num("Duration ms",220,60,600,20); anim.mode("Curve","Smooth","Spring","Linear"); anim.bool("Reduce motion (mobile)",false);
        Module swing=m("swing_studio","Swing Studio","First-person hand/item swing editor: presets, curves, offset, scale and live preview.",Category.INTERFACE,"SWING","Swing preview");
        swing.mode("Preset","Classic","Classic","Smooth","Spin","Reverse","Dynamic","Custom");
        swing.num("Swing Speed",1,0.2,3,0.05); swing.num("Swing Angle",1,0.2,2.5,0.05); swing.num("Swing Rotation",0,-180,180,5);
        swing.num("Swing Offset X",0,-0.3,0.3,0.01); swing.num("Swing Offset Y",0,-0.3,0.3,0.01); swing.num("Swing Offset Z",0,-0.3,0.3,0.01);
        swing.num("Hand Scale",1,0.5,1.8,0.05); swing.mode("Animation Curve","Ease Out","Ease In Out","Linear","Back");
        swing.num("Return Speed",1,0.2,3,0.05); swing.num("First Person FOV",90,60,130,5);
        swing.bool("Left Hand",false); swing.bool("Right Hand",true); swing.num("Trail",0.5,0,1,0.05);
        Module compact=m("compact_mode","Compact Mode","Smaller panels and denser module cards for small screens.",Category.INTERFACE,"COMP","Compact");
        compact.bool("Enabled",false); compact.num("Density",0.85,0.6,1,0.05);
        Module blur=m("backdrop_blur","Backdrop Blur","Downscaled Gaussian blur of the game behind VANTA panels (Quality/Balanced only; falls back to dark tint).",Category.INTERFACE,"BLUR","Blur preview");
        blur.num("Radius",6,1,16,1); blur.num("Resolution scale",0.5,0.25,1,0.25); blur.bool("Fallback tint",true);
        Module ty=m("typography","Typography","Text size and weight hints for VANTA labels.",Category.INTERFACE,"TYPE","Aa preview");
        ty.num("Text scale",1,0.8,1.3,0.05); ty.bool("All caps headers",true);

        // ===== SETTINGS (pseudo-modules with UI) =====
        Module qual=m("quality_engine","Quality Engine","PERFORMANCE / BALANCED / QUALITY. Auto-degrades heavy effects when FPS drops.",Category.SETTINGS,"Q","Quality modes");
        qual.mode("Mode","Balanced","Performance","Balanced","Quality"); qual.bool("Auto quality",true); qual.num("Auto trigger FPS",28,10,90,2);
        Module data=m("data_profiles","Data & Profiles","Profile files live in config/vanta/*.vanta.cfg. Export/import via Config Manager.",Category.SETTINGS,"DATA","Profile files");
        data.bool("Autosave",true); data.num("Autosave delay sec",1,0.5,5,0.5);
        Module about=m("about_vanta","About VANTA","VANTA 1.0.0 · Forge 1.12.2 · Java 8 · Visual client. No automation, no packet manipulation.",Category.SETTINGS,"i","About");
        about.bool("Show changelog",true);
    }
}
