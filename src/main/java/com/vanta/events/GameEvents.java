package com.vanta.events;
import com.vanta.Vanta;
import com.vanta.core.Module;
import com.vanta.gui.VantaGui;
import com.vanta.render.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.*;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import java.io.File;
import java.util.*;
public class GameEvents {
    private final Vanta mod;
    public static long sessionStart = System.currentTimeMillis();
    public static long lastHurtAt = 0;
    public static int combo = 0; private static long lastComboHit = 0;
    public static int cpsL = 0, cpsR = 0;
    public static int foodUsed = 0, potionsUsed = 0;
    public static int deaths = 0;
    public static final Deque<String> journal = new ArrayDeque<String>();
    public static final List<String> replayMarkers = new ArrayList<String>();
    public static final List<String> clipboardHistory = new ArrayList<String>();
    private static final float[] fpsHist = new float[48]; private static int fpsIdx;
    private static float savedFov = -1; private static float curFov = -1;
    private static float savedGamma = -1;
    private static long lastAutosave, lastFpsSample, lastParticle, lastAdvisor, lastAutoQDrop;
    private static final Particles particles = new Particles(160);
    private static final Deque<float[]> echoTrail = new ArrayDeque<float[]>();
    private static final Deque<float[]> swingTrail = new ArrayDeque<float[]>();
    private static boolean wasZoomKey;
    private static int lastMouseL, lastMouseR;
    private static boolean prevFullbright;

    public GameEvents(Vanta m){ mod=m; }
    public static float[] fpsHistory(){ return fpsHist; }
    public static int particlesAlive(){ return particles.alive(); }
    public static Deque<float[]> echoTrail(){ return echoTrail; }

    @SubscribeEvent public void onSpecificHand(RenderSpecificHandEvent e){
        // Forge 1.12.2 RenderSpecificHandEvent fires before a first-person hand is rendered.
        // Applying GL transforms here affects vanilla rendering that follows; vanilla will pop state.
        Module sw=mod.modules.byId("swing_studio");
        if(sw==null||!sw.enabled) return;
        boolean wantLeft = sw.boolVal("Left Hand",false);
        boolean isLeft = e.getHand()==net.minecraft.util.EnumHand.OFF_HAND;
        if(wantLeft && !isLeft) return;
        if(!wantLeft && isLeft && !sw.boolVal("Right Hand",true)) return;
        SwingRenderer.applySwingTransform(Minecraft.getMinecraft(), e.getSwingProgress());
    }

    @SubscribeEvent public void clientTick(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.END) return;
        Minecraft mc=Minecraft.getMinecraft();
        mod.config.maybeAutosave();
        mod.notifications.tickPrune();
        // GUI opens from KeyInputEvent below (Insert / ` / F6) — see keyInput().
        // A tick poll on KEY_RSHIFT is unreliable on touch/Android (Pojav): screen keyboards
        // often never report RSHIFT as down, so the menu 'never opens'.
        // module keybinds
        Module[] all = mod.modules.all().toArray(new Module[0]);
        for(Module m: all){
            if(m.keybind!=-1 && Keyboard.getEventKey()==m.keybind){} // event-driven below via KeyInput
        }
        // FPS history 4Hz
        long now=System.currentTimeMillis();
        if(now-lastFpsSample>250){ lastFpsSample=now; fpsHist[fpsIdx]=mc.getDebugFPS(); fpsIdx=(fpsIdx+1)%fpsHist.length; }
        // CPS decay handled in mouse poll
        pollMouse(mc,now);
        // combo expiry
        Module comboM=mod.modules.byId("combo_counter");
        if(combo>0 && comboM!=null && now-lastComboHit > comboM.numVal("Window sec",3)*1000){ combo=0; }
        if(mc.player==null) return;
        // Fullbright via gamma
        Module fb=mod.modules.byId("fullbright");
        if(fb!=null){
            if(fb.enabled){ if(savedGamma<0) savedGamma=(float)mc.gameSettings.gammaSetting; mc.gameSettings.gammaSetting=(float)fb.numVal("Gamma",10)/10f*0.9f+0.1f; }
            else if(savedGamma>=0){ mc.gameSettings.gammaSetting=savedGamma; savedGamma=-1; }
        }
        // Quick Settings apply when enabled
        Module qs=mod.modules.byId("quick_settings");
        if(qs!=null&&qs.enabled){
            mc.gameSettings.renderDistanceChunks=(int)qs.numVal("Render distance",12);
            if(savedFov<0 && !isZooming(mc)) mc.gameSettings.fovSetting=(float)qs.numVal("FOV",90);
            String clouds=qs.modeVal("Clouds","Fancy");
            mc.gameSettings.clouds = clouds.equalsIgnoreCase("Off")?0:(clouds.equalsIgnoreCase("Fast")?2:1);
            String part=qs.modeVal("Particles","All");
            mc.gameSettings.particleSetting = part.equalsIgnoreCase("Minimal")?2:(part.equalsIgnoreCase("Decreased")?1:0);
        }
        // Zoom smooth FOV
        handleZoom(mc);
        // Biomes accent
        Module bio=mod.modules.byId("biome_color_dna");
        if(bio!=null&&bio.enabled&&bio.boolVal("Apply to UI accent",false)){
            // derived accent every ~2 sec handled by low freq
            if(now-lastBiome>2000){ lastBiome=now; applyBiomeAccent(mc,bio); }
        }
        // Particles
        Module pm=mod.modules.byId("particles");
        if(pm!=null&&pm.enabled&&now-lastParticle>120){
            lastParticle=now;
            int cap=(int)pm.numVal("Count",48);
            float qscale = mod.quality==0?0.35f:(mod.quality==2?1f:0.7f);
            particles.setCap((int)(cap*qscale));
            for(int i=0;i<4;i++) particles.spawn((float)mc.player.posX,(float)mc.player.posY+1,(float)mc.player.posZ,3,pm.colorVal("Color",0xA5F3FC),2f);
        }
        particles.update(0.05f);
        // Motion echo
        Module echo=mod.modules.byId("motion_echo");
        if(echo!=null&&echo.enabled&&(mc.player.motionX!=0||mc.player.motionZ!=0)){
            if(now-lastEcho>150){ lastEcho=now; echoTrail.addLast(new float[]{(float)mc.player.posX,(float)mc.player.posY,(float)mc.player.posZ});
                while(echoTrail.size()>echo.numVal("Ghosts",8)) echoTrail.removeFirst(); }
        } else if(echoTrail.size()>60) echoTrail.removeFirst();
        // Swing trail points when swinging
        Module sw=mod.modules.byId("swing_studio");
        if(sw!=null&&sw.enabled&&mc.player.getSwingProgress(1f)>0&&mc.player.getSwingProgress(1f)<1){
            swingTrail.addLast(new float[]{(float)mc.player.posX,(float)(mc.player.posY+1.4),(float)mc.player.posZ});
            while(swingTrail.size()>24) swingTrail.removeFirst();
        } else if(!swingTrail.isEmpty()) swingTrail.removeFirst();
        // Performance advisor + auto quality
        Module perf=mod.modules.byId("performance_advisor");
        Module qe=mod.modules.byId("quality_engine");
        if(now-lastAdvisor> (perf!=null? perf.numVal("Check every sec",5)*1000:5000)){
            lastAdvisor=now;
            int fps=mc.getDebugFPS();
            if(perf!=null&&perf.enabled&&fps>0&&fps<perf.numVal("Warn below",30)&&perf.boolVal("Toast tips",true)){
                mod.notifications.push("Performance Advisor","FPS is "+fps+". Consider Performance quality or fewer particles.");
            }
            if(qe!=null&&qe.boolVal("Auto quality",true)&&fps>0&&fps<qe.numVal("Auto trigger FPS",28)&&now-lastAutoQDrop>30000){
                if(mod.quality>0){ mod.quality--; lastAutoQDrop=now; mod.notifications.push("Auto quality","Lowered to "+(mod.quality==0?"PERFORMANCE":"BALANCED")); }
            }
        }
        // Screenshot Studio: take on enable transition handled in toggle watcher
        handleToggleActions(mc,now);
    }
    private boolean openLatch;
    private long lastEcho,lastBiome;
    private final Map<String,Boolean> prevEnabled=new HashMap<String,Boolean>();
    private void handleToggleActions(Minecraft mc,long now){
        Module shot=mod.modules.byId("screenshot_studio");
        if(shot!=null){
            boolean cur=shot.enabled, prev=prevEnabled.getOrDefault("screenshot_studio",false);
            if(cur&&!prev){
                try{
                    File dir=new File(mc.gameDir,"screenshots");
                    String name="vanta-"+System.currentTimeMillis()+".png";
                    // 1.12.2 signature: saveScreenshot(File dir, String name, int w, int h, Framebuffer buffer)
                    net.minecraft.util.ScreenShotHelper.saveScreenshot(mc.gameDir, (String)null, mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
                    mod.notifications.push("Screenshot Studio","Saved to screenshots/");
                    shot.enabled=false; // one-shot action
                }catch(Exception ex){ mod.notifications.push("Screenshot failed", String.valueOf(ex.getMessage())); }
            }
            prevEnabled.put("screenshot_studio",cur);
        }
        Module replay=mod.modules.byId("replay_marker");
        if(replay!=null){
            boolean cur=replay.enabled, prev=prevEnabled.getOrDefault("replay_marker",false);
            if(cur&&!prev&&mc.player!=null){
                String mk="Marker "+mc.player.posX+","+mc.player.posY+","+mc.player.posZ+" @"+new java.util.Date();
                replayMarkers.add(mk); while(replayMarkers.size()>replay.numVal("Max markers",32)) replayMarkers.remove(0);
                mod.notifications.push("Replay Marker","Saved marker");
                replay.enabled=false;
            }
            prevEnabled.put("replay_marker",cur);
        }
    }
    private void applyBiomeAccent(Minecraft mc,Module bio){
        try{
            String bn = (mc.world.getWorldTime()%24000<12000)?"day":"night";
            int a,b;
            if(bn.contains("desert")||bn.contains("savanna")){ a=0xFFFB923C;b=0xFFFACC15; }
            else if(bn.contains("snow")||bn.contains("tundra")||bn.contains("ice")){ a=0xFFE0F2FE;b=0xFF38BDF8; }
            else if(bn.contains("mesa")||bn.contains("badland")){ a=0xFFF87171;b=0xFFFB923C; }
            else if(bn.contains("ocean")||bn.contains("river")){ a=0xFF22D3EE;b=0xFF0EA5E9; }
            else { a=0xFF4ADE80;b=0xFF38BDF8; }
            // only update every call cheaply; user toggle controls it
            mod.accentA=a; mod.accentB=b;
        }catch(Exception ignored){}
    }
    private boolean isZooming(Minecraft mc){ return curFov>0; }
    private void handleZoom(Minecraft mc){
        Module z=mod.modules.byId("smooth_zoom"); if(z==null) return;
        boolean key = z.enabled && ( (z.keybind!=-1&&Keyboard.isKeyDown(z.keybind)) || Keyboard.isKeyDown(Keyboard.KEY_LMENU) );
        if(key){
            if(savedFov<0) savedFov=(float)mc.gameSettings.fovSetting;
            float target=savedFov/(float)z.numVal("Zoom factor",4);
            if(curFov<0) curFov=(float)mc.gameSettings.fovSetting;
            float cur=curFov+(target-curFov)*(float)z.numVal("Smoothness",0.18);
            curFov=cur; mc.gameSettings.fovSetting=cur;
        } else if(savedFov>=0){
            float cur=curFov+(savedFov-curFov)*0.35f; curFov=cur; mc.gameSettings.fovSetting=cur;
            if(Math.abs(cur-savedFov)<0.5f){ mc.gameSettings.fovSetting=savedFov; savedFov=-1; curFov=-1; }
        }
    }
    private void pollMouse(Minecraft mc,long now){
        // CPS via Mouse.isButtonDown transitions (sampled each tick)
        boolean l=false,r=false;
        try{ l=Mouse.isButtonDown(0); r=Mouse.isButtonDown(1); }catch(Exception ignored){}
        if(l&&lastMouseLouches==0) clickTimesL.add(now);
        if(r&&lastMouseRouches==0) clickTimesR.add(now);
        lastMouseLouches=l?1:0; lastMouseRouches=r?1:0;
        while(!clickTimesL.isEmpty()&&now-clickTimesL.peekFirst()>1000) clickTimesL.removeFirst();
        while(!clickTimesR.isEmpty()&&now-clickTimesR.peekFirst()>1000) clickTimesR.removeFirst();
        cpsL=clickTimesL.size(); cpsR=clickTimesR.size();
    }
    private int lastMouseLouches,lastMouseRouches;
    private final Deque<Long> clickTimesL=new ArrayDeque<Long>(), clickTimesR=new ArrayDeque<Long>();

    @SubscribeEvent public void keyInput(net.minecraftforge.fml.common.gameevent.InputEvent.KeyInputEvent e){
        // KeyInputEvent fires AFTER Keyboard.next() has already been polled by Forge,
        // so getEventKey()/getEventKeyState() are valid here, but calling Keyboard.next() again would break input.
        if(!Keyboard.getEventKeyState()) return;
        int k = Keyboard.getEventKey();
        Minecraft mc = Minecraft.getMinecraft();
        if(mc.currentScreen != null) return;
        // Main GUI keys: Insert, GRAVE (` / ~) and F6 — all three work on Pojav screen keyboards.
        // (GRAVE is the `~ key present on almost every on-screen keyboard.)
        if(k==Keyboard.KEY_INSERT || k==Keyboard.KEY_GRAVE || k==Keyboard.KEY_F6){
            if(mc.player!=null) mc.displayGuiScreen(new VantaGui(mod));
            return;
        }
        for(Module m : mod.modules.all()){
            if(m.keybind == k){ m.toggle(); mod.config.markDirty(); mod.notifications.push(m.name, m.enabled ? "ON" : "OFF"); }
        }
    }
    @SubscribeEvent public void overlay(RenderGameOverlayEvent.Post e){
        if(e.getType()!=RenderGameOverlayEvent.ElementType.ALL) return;
        if(Minecraft.getMinecraft().player==null) return;
        // hide VANTA HUD in GUI screens (except chat)
        if(Minecraft.getMinecraft().currentScreen!=null && !(Minecraft.getMinecraft().currentScreen instanceof net.minecraft.client.gui.GuiChat)) return;
        HudRenderer.render(mod,e.getResolution(),e.getPartialTicks());
    }
    @SubscribeEvent public void hurt(LivingHurtEvent e){
        Minecraft mc=Minecraft.getMinecraft();
        if(e.getEntityLiving()==mc.player){ lastHurtAt=System.currentTimeMillis();
            addJournal("Took "+String.format(Locale.ROOT,"%.1f",e.getAmount())+" damage"); }
        if(mc.player!=null && e.getSource().getTrueSource()==mc.player && e.getEntityLiving()!=mc.player){
            combo++; lastComboHit=System.currentTimeMillis();
            addJournal("Dealt "+String.format(Locale.ROOT,"%.1f",e.getAmount())+" to "+e.getEntityLiving().getName());
        }
    }
    @SubscribeEvent public void death(LivingDeathEvent e){
        if(e.getEntityLiving()==Minecraft.getMinecraft().player){ deaths++; addJournal("Died"); }
    }
    private void addJournal(String s){
        Module j=mod.modules.byId("combat_journal"); if(j==null||!j.enabled) return;
        journal.addFirst(s); while(journal.size()>j.numVal("Max entries",200)) journal.removeLast();
    }
    @SubscribeEvent public void useItem(LivingEntityUseItemEvent.Finish e){
        if(e.getEntityLiving()!=Minecraft.getMinecraft().player) return;
        ItemStack st=e.getItem();
        if(st.getItem() instanceof ItemFood) foodUsed++;
        else if(st.getItem() instanceof ItemPotion) potionsUsed++;
    }
    // 1.12.2 API: fog COLOUR lives on EntityViewRenderEvent.FogColors (setRed/setGreen/setBlue),
    // while RenderFogEvent only describes fog shape/density. Using the wrong one does not compile.
    @SubscribeEvent public void fogColors(EntityViewRenderEvent.FogColors e){
        Module amb=mod.modules.byId("world_ambience");
        Module aur=mod.modules.byId("aurora_sky");
        if((amb==null||!amb.enabled)&&(aur==null||!aur.enabled)) return;
        if(mod.quality==0) return; // Performance mode: no fog tinting cost
        float dens = amb!=null? (float)amb.numVal("Fog density",0.6):0.4f;
        int col = (aur!=null&&aur.enabled)? aur.colorVal("Color A",0x38BDF8) : amb.colorVal("Fog tint",0x8FB8FF);
        float k = dens*0.15f*Vanta.autoQualityScale;
        e.setRed(  lerpF(e.getRed(),  (col>>16&255)/255f, k));
        e.setGreen(lerpF(e.getGreen(),(col>>8&255)/255f,  k));
        e.setBlue( lerpF(e.getBlue(), (col&255)/255f,     k));
    }
    private float lerpF(float a,float b,float t){ return a+(b-a)*t; }
    @SubscribeEvent public void worldLast(RenderWorldLastEvent e){
        Minecraft mc=Minecraft.getMinecraft(); if(mc.player==null) return;
        double px=mc.player.lastTickPosX+(mc.player.posX-mc.player.lastTickPosX)*e.getPartialTicks();
        double py=mc.player.lastTickPosY+(mc.player.posY-mc.player.lastTickPosY)*e.getPartialTicks();
        double pz=mc.player.lastTickPosZ+(mc.player.posZ-mc.player.lastTickPosZ)*e.getPartialTicks();
        lastPx=px; lastPy=py; lastPz=pz;
        GL11.glPushMatrix(); GL11.glTranslated(-px,-py,-pz);
        GL11.glEnable(GL11.GL_BLEND); GL11.glDisable(GL11.GL_TEXTURE_2D); GL11.glDepthMask(false);
        // particles
        Module pm=mod.modules.byId("particles");
        if(pm!=null&&pm.enabled){
            GL11.glColor4f(0.65f,0.96f,0.99f,0.8f); GL11.glPointSize((float)pm.numVal("Size",2));
            GL11.glBegin(GL11.GL_POINTS);
            Particles.P[] pool=particles.pool();
            for(int i=0;i<particles.cap();i++){ Particles.P p=pool[i]; if(p.life>0) GL11.glVertex3f(p.x,p.y,p.z); }
            GL11.glEnd();
        }
        // motion echo
        Module echo=mod.modules.byId("motion_echo");
        if(echo!=null&&echo.enabled&&!echoTrail.isEmpty()){
            int col=echo.colorVal("Color",0xA78BFA);
            GL11.glColor4f(((col>>16)&255)/255f,((col>>8)&255)/255f,(col&255)/255f,0.7f); GL11.glPointSize(5);
            GL11.glBegin(GL11.GL_POINTS); for(float[] f:echoTrail) GL11.glVertex3f(f[0],f[1]+0.5f,f[2]); GL11.glEnd();
        }
        // light / swing trails as line strips
        Module trail=mod.modules.byId("light_trails");
        Module sw=mod.modules.byId("swing_studio");
        if((trail!=null&&trail.enabled)||(sw!=null&&sw.enabled&&!swingTrail.isEmpty())){
            int col= trail!=null?trail.colorVal("Color",0x38BDF8):0x38BDF8;
            GL11.glColor4f(((col>>16)&255)/255f,((col>>8)&255)/255f,(col&255)/255f,0.8f);
            GL11.glBegin(GL11.GL_LINE_STRIP); for(float[] f:swingTrail) GL11.glVertex3f(f[0],f[1],f[2]); GL11.glEnd();
        }

        // ===== ESP / tracers / nametags (real 3D world rendering, GL_LINE boxes) =====
        Module espM = mod.modules.byId("esp_boxes");
        Module trM = mod.modules.byId("tracers");
        Module ntM = mod.modules.byId("nametags");
        if((espM!=null&&espM.enabled)||(trM!=null&&trM.enabled)||(ntM!=null&&ntM.enabled)){
            GL11.glEnable(GL11.GL_BLEND); GL11.glDisable(GL11.GL_TEXTURE_2D); GL11.glDepthMask(false);
            GL11.glDisable(GL11.GL_CULL_FACE);
            java.util.List<net.minecraft.entity.Entity> ents = mc.world.loadedEntityList;
            for(net.minecraft.entity.Entity ent : ents){
                if(ent==mc.player) continue;
                boolean isPlayer = ent instanceof net.minecraft.entity.player.EntityPlayer;
                boolean isMob = !isPlayer && (ent instanceof net.minecraft.entity.EntityLivingBase);
                if(!isPlayer && !isMob) continue;
                double dx=ent.posX-px, dy=ent.posY-py, dz=ent.posZ-pz;
                double dist=Math.sqrt(dx*dx+dy*dy+dz*dz);
                if(dist>256) continue;
                boolean wantBox = espM!=null&&espM.enabled&&(isPlayer || espM.boolVal("Mobs",true));
                boolean wantTracer = trM!=null&&trM.enabled&&(isPlayer || trM.boolVal("Mobs",false));
                boolean wantTag = ntM!=null&&ntM.enabled&&(isPlayer || ntM.boolVal("Mobs",false));
                if(!wantBox && !wantTracer && !wantTag) continue;
                if(wantBox){
                    int col = isPlayer ? espM.colorVal("Player color",0xFF6B6B) : espM.colorVal("Mob color",0xFACC15);
                    GL11.glColor4f(((col>>16)&255)/255f,((col>>8)&255)/255f,(col&255)/255f,0.95f);
                    drawBox(ent.posX-ent.width/2, ent.posY, ent.posZ-ent.width/2, ent.posX+ent.width/2, ent.posY+ent.height, ent.posZ+ent.width/2);
                }
                if(wantTracer){
                    int tc = trM.colorVal("Color",0x38BDF8);
                    if(!isPlayer && trM.settings!=null) tc = espM!=null ? espM.colorVal("Mob color",0xFACC15) : tc;
                    GL11.glColor4f(((tc>>16)&255)/255f,((tc>>8)&255)/255f,(tc&255)/255f,0.85f);
                    GL11.glBegin(GL11.GL_LINES);
                    GL11.glVertex3d(0,0,0);
                    GL11.glVertex3d(ent.posX-px, (ent.posY-py)+ent.height/2, ent.posZ-pz);
                    GL11.glEnd();
                }
                if(wantTag){
                    int nc = ntM.colorVal("Color",0xFFFFFF);
                    GL11.glColor4f(((nc>>16)&255)/255f,((nc>>8)&255)/255f,(nc&255)/255f,1f);
                    GL11.glPushMatrix();
                    GL11.glTranslated(ent.posX-px, ent.posY+ent.height+0.6, ent.posZ-pz);
                    GL11.glRotatef(-mc.player.rotationYaw,0,1,0);
                    GL11.glBegin(GL11.GL_QUADS);
                    GL11.glVertex3f(-0.5f,0,-0.01f); GL11.glVertex3f(0.5f,0,-0.01f); GL11.glVertex3f(0.5f,0.18f,-0.01f); GL11.glVertex3f(-0.5f,0.18f,-0.01f);
                    GL11.glEnd();
                    GL11.glPopMatrix();
                }
            }
            GL11.glEnable(GL11.GL_CULL_FACE);
            GL11.glDepthMask(true); GL11.glEnable(GL11.GL_TEXTURE_2D);
        }
        GL11.glDepthMask(true); GL11.glEnable(GL11.GL_TEXTURE_2D); GL11.glDisable(GL11.GL_BLEND);
        GL11.glPopMatrix(); GL11.glColor4f(1,1,1,1);
    }

    private void drawBox(double x0,double y0,double z0,double x1,double y1,double z1){
        GL11.glBegin(GL11.GL_LINES);
        // bottom + top rectangles and verticals
        double[][] v={{x0,y0,z0},{x1,y0,z0},{x1,y0,z1},{x0,y0,z1},{x0,y1,z0},{x1,y1,z0},{x1,y1,z1},{x0,y1,z1}};
        int[][] e={{0,1},{1,2},{2,3},{3,0},{4,5},{5,6},{6,7},{7,4},{0,4},{1,5},{2,6},{3,7}};
        for(int[] ed:e){ GL11.glVertex3d(v[ed[0]][0]-lastPx,v[ed[0]][1]-lastPy,v[ed[0]][2]-lastPz); GL11.glVertex3d(v[ed[1]][0]-lastPx,v[ed[1]][1]-lastPy,v[ed[1]][2]-lastPz); }
        GL11.glEnd();
    }
    private double lastPx,lastPy,lastPz;
}
