# VANTA — Dark Liquid Glass client for Minecraft 1.12.2

Premium **client-side visual** mod for Forge 1.12.2 (Java 8, LWJGL2). No automation, no aim assist, no packet manipulation, no anticheat bypass — only visual, HUD, PvP-information and utility modules.

## Build (GitHub Actions)
Push to GitHub → Actions workflow `.github/workflows/build.yml` (Java 8 Temurin + Gradle 4.10.3) runs `./gradlew build` and uploads JARs from `build/libs/` as artifact `vanta-mod`.

Local: `./gradlew build` (needs Java 8; ForgeGradle 2.3 will download Minecraft 1.12.2 + mappings `stable_39`).

## Open the client
Right Shift in-game. Left navigation: VISUAL / PVP / HUD / UTILITIES / INTERFACE / SETTINGS. Click a module card → live preview + settings on the right. Click ON/OFF toggles, drag sliders, click modes/colours to cycle, Bind key → press a key.

## What is real vs limited (honest)
- **Real data**: FPS (`getDebugFPS`), coordinates/biome/light/world time, memory (JVM heap), GL renderer/vendor/version, ping (player-list entry), connection (singleplayer vs server data), active effects, armor/weapon durability, CPS (mouse transitions), held item/enchants, block under crosshair, session/deaths, crash log tail (`logs/latest.log`).
- **Fullbright** = client gamma only. **Zoom** = smooth FOV. **Quick Settings** writes `GameSettings` (render distance/FOV/clouds/particles).
- **Blur**: cached downscaled FBO + single-pass 9-tap GLSL glass shader (Balanced/Quality only). On any compile/FBO failure the client falls back to a dark translucent tint — never crashes. Performance mode disables blur.
- **Swing Studio**: hooks Forge 1.12.2 `RenderSpecificHandEvent`, applies rotation/offset/scale before vanilla first-person hand rendering. Presets Classic/Smooth/Spin/Reverse/Dynamic/Custom + curves. No server mechanics changed.
- **Chat/Tablist/Nameplate Designers** adjust VANTA's own preview styling; vanilla chat/tab rendering is not fully replaced in 1.12.2 without mixins — their sliders are stored and used in HUD previews, with opacity hints where vanilla allows. This is a known 1.12.2 limitation, not hidden.
- **Screenshot Studio / Replay Marker** are one-shot actions: enabling takes a screenshot (vanilla folder) / saves a position+time marker, then auto-disables.

## Performance / mobile (PojavLauncher, Galaxy A32 target)
Three quality modes (Performance/Balanced/Quality) + Auto Quality (drops a tier if FPS stays below threshold). Particles are pooled (no per-frame allocation), capped by quality. FPS/memory sampled at low Hz. No textures created in render loop; blur FBO reused and only recreated on resize.

## Config
Profiles in `config/vanta/*.vanta.cfg` (stable key=value text, atomic save, `.bad.bak` backup on parse errors). Autosave on change (debounced). Import/export in Config Manager; invalid files are rejected safely.

## Structure
`com.vanta` — mod entry · `core` — modules/settings · `config` — profiles · `gui` — VANTA window · `render` — glass/shaders/HUD/swing/particles · `events` — Forge hooks · `util` — diagnostics/presets/notifications.

## Changelog
- 1.0.0 — initial full module set (Visual 20+, PvP 14, HUD 5, Utilities 26, Interface 6, Settings 3), liquid-glass GUI, Swing Studio, shader engine with fallback, GitHub Actions.
