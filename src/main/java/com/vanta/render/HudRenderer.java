package com.vanta.render;
import com.vanta.Vanta;
import com.vanta.core.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import java.util.Locale;
public class HudRenderer {
    public static void render(Vanta mod, ScaledResolution sr, float partial){
        Minecraft mc=Minecraft.getMinecraft();
        if(mc.player==null||mc.world==null) return;
        FontRenderer fr=mc.fontRenderer;
        int W=sr.getScaledWidth(), H=sr.getScaledHeight();
        GlStateManager.enableBlend(); GlStateManager.tryBlendFuncSeparate(770,771,1,0);
        if(en(mod.modules.byId("fps_display"))) drawChip(mod,fr,W*0.02f,H*0.04f, enabledGraph(mod,mod.modules.byId("fps_display")));
        if(en(mod.modules.byId("coordinates"))) drawCoords(mod,fr,W,H);
        if(en(mod.modules.byId("keystrokes"))) drawKeys(mod,fr,W,H);
        if(en(mod.modules.byId("custom_crosshair"))) drawCrosshair(mod,sr);
        if(en(mod.modules.byId("armor_hud"))) drawArmor(mod,fr,W,H);
        if(en(mod.modules.byId("custom_hotbar"))) drawHotbarHint(mod,fr,W,H);
        if(en(mod.modules.byId("chrono_design"))) drawClock(mod,fr,W,H);
        if(en(mod.modules.byId("movement_state"))) drawMovement(mod,fr,W,H);
        if(en(mod.modules.byId("effect_timeline"))) drawEffects(mod,fr,W,H);
        if(en(mod.modules.byId("combo_counter"))) drawCombo(mod,fr,W,H);
        if(en(mod.modules.byId("weapon_condition"))) drawWeapon(mod,fr,W,H);
        if(en(mod.modules.byId("consumable_tracker"))) drawConsumables(mod,fr,W,H);
        if(en(mod.modules.byId("item_showcase"))) drawShowcase(mod,fr,W,H,mc);
        if(en(mod.modules.byId("block_signature"))) drawBlockSig(mod,fr,W,H,mc);
        if(en(mod.modules.byId("session_timer"))) drawSession(mod,fr,W,H);
        if(en(mod.modules.byId("strafe_compass"))) drawCompass(mod,fr,W,H,mc);
        if(en(mod.modules.byId("cinematic_edges"))) drawCinematic(mod,sr,W,H);
        if(en(mod.modules.byId("impact_cinema"))) drawImpact(mod,sr,W,H);
        if(en(mod.modules.byId("nameplate_designer"))) { /* nameplates handled by vanilla; setting affects only HUD hint */ }
        GlStateManager.disableBlend(); GlStateManager.color(1,1,1,1);
    }
    private static boolean en(Module m){ return m!=null&&m.enabled; }
    private void unused(){}
    private static boolean enabledGraph(Vanta mod,Module m){ return m!=null&&m.boolVal("Graph",true); }
    private static void chip(float x,float y,float w,float h,int argb){ GlassRenderer.rounded(x,y,w,h,8,argb); GlassRenderer.border(x,y,w,h,1,0x334155); }
    private static void drawChip(Vanta mod,FontRenderer fr,float x,float y,boolean graph){
        Minecraft mc=Minecraft.getMinecraft();
        String t=mc.getDebugFPS()+" FPS";
        chip(x,y,86,20,0xAA0B1226);
        fr.drawString(t, (int)(x+8), (int)(y+6), 0xFFFFFF);
        if(graph){
            float[] hist=com.vanta.events.GameEvents.fpsHistory();
            if(hist!=null&&hist.length>1){
                GL11.glColor4f(0.22f,0.74f,0.97f,1); GL11.glBegin(GL11.GL_LINE_STRIP);
                for(int i=0;i<hist.length;i++){ float px=x+8+ (70f*i/(hist.length-1)); float py=y+30-(hist[i]/120f)*14; GL11.glVertex2f(px,py); }
                GL11.glEnd(); GL11.glColor4f(1,1,1,1);
            }
        }
    }
    private static void drawCoords(Vanta mod,FontRenderer fr,int W,int H){
        Module m=mod.modules.byId("coordinates");
        Minecraft mc=Minecraft.getMinecraft();
        String s=String.format(Locale.ROOT,"XYZ %.0f / %.0f / %.0f",mc.player.posX,mc.player.posY,mc.player.posZ);
        chip(10,54,180,20,0xAA0B1226); fr.drawString(s, (int)(18), (int)(60), 0xE2E8F0);
        if(m.boolVal("Biome",true)){
            String b="—"; try{ b=String.valueOf(mc.world.getBiomeForCoords(mc.player.getPosition()).getRegistryName()); }catch(Exception ignored){}
            fr.drawString(b, (int)(18), (int)(78), 0x94A3B8);
        }
        if(m.boolVal("Direction",true)) fr.drawString(dirName(mc.player.rotationYaw), (int)(18), (int)(90), 0x94A3B8);
    }
    private static String dirName(float yaw){
        yaw=((yaw%360)+360)%360;
        if(yaw<22.5||yaw>=337.5) return "South"; if(yaw<67.5) return "Southwest"; if(yaw<112.5) return "West";
        if(yaw<157.5) return "Northwest"; if(yaw<202.5) return "North"; if(yaw<247.5) return "Northeast";
        if(yaw<292.5) return "East"; return "Southeast";
    }
    private static void drawKeys(Vanta mod,FontRenderer fr,int W,int H){
        float x=W-86, y=H-108;
        tile(fr,x,y,"W",Keyboard.isKeyDown(Keyboard.KEY_W),mod);
        tile(fr,x-36,y+34,"A",Keyboard.isKeyDown(Keyboard.KEY_A),mod);
        tile(fr,x,y+34,"S",Keyboard.isKeyDown(Keyboard.KEY_S),mod);
        tile(fr,x+36,y+34,"D",Keyboard.isKeyDown(Keyboard.KEY_D),mod);
        Module m=mod.modules.byId("keystrokes");
        if(m.boolVal("CPS",true)){
            fr.drawString("LMB "+com.vanta.events.GameEvents.cpsL+"  RMB "+com.vanta.events.GameEvents.cpsR, (int)(x-6), (int)(y-12), 0xA5F3FC);
        }
    }
    private static void tile(FontRenderer fr,float x,float y,String s,boolean down,Vanta mod){
        GlassRenderer.rounded(x,y,32,32,7,down?mod.accentA:0xAA1E293B);
        fr.drawString(s, (int)(x+11), (int)(y+11), 0xFFFFFF);
    }
    private static void drawCrosshair(Vanta mod,ScaledResolution sr){
        Module m=mod.modules.byId("custom_crosshair");
        float cx=sr.getScaledWidth()/2f, cy=sr.getScaledHeight()/2f;
        float gap=(float)m.numVal("Gap",3), len=(float)m.numVal("Length",6), th=(float)m.numVal("Thickness",2);
        int col=0xFF000000|m.colorVal("Color",0xFFFFFF);
        int out=0xFF000000;
        if(m.boolVal("Outline",true)){
            GlassRenderer.rect(cx-gap-len-1,cy-th/2-1,len+2,th+2,out); GlassRenderer.rect(cx+gap-1,cy-th/2-1,len+2,th+2,out);
            GlassRenderer.rect(cx-th/2-1,cy-gap-len-1,th+2,len+2,out); GlassRenderer.rect(cx-th/2-1,cy+gap-1,th+2,len+2,out);
        }
        GlassRenderer.rect(cx-gap-len,cy-th/2,len,th,col); GlassRenderer.rect(cx+gap,cy-th/2,len,th,col);
        GlassRenderer.rect(cx-th/2,cy-gap-len,th,len,col); GlassRenderer.rect(cx-th/2,cy+gap,th,len,col);
        if(m.boolVal("Center dot",true)) GlassRenderer.rect(cx-1,cy-1,2,2,col);
    }
    private static void drawArmor(Vanta mod,FontRenderer fr,int W,int H){
        Minecraft mc=Minecraft.getMinecraft();
        float x=W/2f+120, y=H-92;
        ItemStack[] armor=mc.player.inventory.armorInventory.toArray(new ItemStack[4]);
        String[] labels={"HELM","CHEST","LEGS","BOOTS"};
        for(int i=3;i>=0;i--){
            ItemStack st=armor[i]; float yy=y+(3-i)*18;
            chip(x,yy,110,16,0x9910202E);
            if(st!=null&&!st.isEmpty()){
                float pct=st.getMaxDamage()>0? (1f-(float)st.getItemDamage()/st.getMaxDamage()):1f;
                GlassRenderer.rounded(x+4,yy+4,102*pct,8,4,mod.modules.byId("armor_hud").colorVal("Bar color",0x38BDF8)|0xFF000000);
                fr.drawString(labels[i]+" "+(int)(pct*100)+"%", (int)(x+6), (int)(yy+4), 0xFFFFFF);
            } else fr.drawString(labels[i]+" —", (int)(x+6), (int)(yy+4), 0x64748B);
        }
    }
    private static void drawHotbarHint(Vanta mod,FontRenderer fr,int W,int H){
        // Vanilla hotbar still draws items; VANTA adds glow around selected slot area approximation.
        Module m=mod.modules.byId("custom_hotbar");
        if(!m.boolVal("Glass",true)) return;
        float w=182,h=22, x=W/2f-w/2, y=H-24;
        // NOTE: drawn on top would cover items; draw only underlay border (items drawn by vanilla before? order: HUD event after vanilla, so border only)
        GlassRenderer.border(x-4,y-4,w+8,h+8,1,GlassRenderer.withAlpha(m.colorVal("Glow",0xA78BFA),0.7f));
    }
    private static void drawClock(Vanta mod,FontRenderer fr,int W,int H){
        java.text.SimpleDateFormat fmt=new java.text.SimpleDateFormat("HH:mm:ss");
        String s=fmt.format(new java.util.Date());
        chip(W-96,10,86,20,0xAA0B1226); fr.drawString(s, (int)(W-84), (int)(16), 0xFFFFFF);
    }
    private static void drawMovement(Vanta mod,FontRenderer fr,int W,int H){
        Minecraft mc=Minecraft.getMinecraft();
        String s=(mc.player.isSprinting()?"SPRINT ":mc.player.isSneaking()?"SNEAK ":"WALK ")+(mc.player.onGround?"· ground":"· air");
        chip(10,H-64,150,20,0xAA0B1226); fr.drawString(s, (int)(18), (int)(H-58), 0xE2E8F0);
    }
    private static void drawEffects(Vanta mod,FontRenderer fr,int W,int H){
        Minecraft mc=Minecraft.getMinecraft();
        float y=110; int shown=0;
        for(net.minecraft.potion.PotionEffect e: mc.player.getActivePotionEffects()){
            String name=e.getPotion().getName()+" "+(e.getDuration()/20)+"s";
            chip(W-170,y,160,16,0x9910202E); fr.drawString(name, (int)(W-162), (int)(y+4), 0xE2E8F0);
            y+=20; shown++;
            if(shown>6) break;
        }
    }
    private static void drawCombo(Vanta mod,FontRenderer fr,int W,int H){
        int c=com.vanta.events.GameEvents.combo;
        if(c<2) return;
        String s=c+" COMBO";
        fr.drawString(s, (int)(W/2f-30), (int)(H/2f+40), mod.modules.byId("combo_counter").colorVal("Color",0xFACC15)|0xFF000000);
    }
    private static void drawWeapon(Vanta mod,FontRenderer fr,int W,int H){
        ItemStack st=Minecraft.getMinecraft().player.getHeldItemMainhand();
        if(st==null||st.isEmpty()||st.getMaxDamage()==0) return;
        float pct=1f-(float)st.getItemDamage()/st.getMaxDamage();
        float warn=(float)mod.modules.byId("weapon_condition").numVal("Warn below %",25)/100f;
        int col=pct<warn?0xFFF87171:0xFF4ADE80;
        chip(W/2f-60,H-52,120,16,0x9910202E);
        GlassRenderer.rounded(W/2f-56,H-48,112*pct,8,4,col);
        fr.drawString(st.getDisplayName()+" "+(int)(pct*100)+"%", (int)(W/2f-56), (int)(H-62), 0xFFFFFF);
    }
    private static void drawConsumables(Vanta mod,FontRenderer fr,int W,int H){
        fr.drawString("Food used: "+com.vanta.events.GameEvents.foodUsed+" · Potions: "+com.vanta.events.GameEvents.potionsUsed, (int)(10), (int)(H-44), 0xCBD5E1);
    }
    private static void drawShowcase(Vanta mod,FontRenderer fr,int W,int H,Minecraft mc){
        ItemStack st=mc.player.getHeldItemMainhand();
        if(st==null||st.isEmpty()) return;
        String name=st.getDisplayName();
        chip(W-220,120,210,34,0xCC0B1226);
        fr.drawString(name, (int)(W-210), (int)(128), 0xFFFFFF);
        if(mod.modules.byId("item_showcase").boolVal("Enchants",true)){
            int n=net.minecraft.enchantment.EnchantmentHelper.getEnchantments(st).size();
            if(n>0) fr.drawString(n+" enchantments", (int)(W-210), (int)(140), 0xA78BFA);
        }
        if(mod.modules.byId("enchant_glow").enabled){
            GlassRenderer.border(W-220,120,210,34,1,0x66A78BFA);
        }
    }
    private static void drawBlockSig(Vanta mod,FontRenderer fr,int W,int H,Minecraft mc){
        net.minecraft.util.math.RayTraceResult r=mc.objectMouseOver;
        if(r==null||r.typeOfHit!=net.minecraft.util.math.RayTraceResult.Type.BLOCK||r.getBlockPos()==null) return;
        net.minecraft.block.Block b=mc.world.getBlockState(r.getBlockPos()).getBlock();
        String name=String.valueOf(b.getRegistryName());
        chip(10,H-120,200,20,0xAA0B1226); fr.drawString(name, (int)(18), (int)(H-114), 0xE2E8F0);
    }
    private static void drawSession(Vanta mod,FontRenderer fr,int W,int H){
        long sec=(System.currentTimeMillis()-com.vanta.events.GameEvents.sessionStart)/1000;
        chip(W-170,34,160,20,0xAA0B1226);
        fr.drawString(String.format(Locale.ROOT,"Session %d:%02d",sec/60,sec%60), (int)(W-160), (int)(40), 0xFFFFFF);
    }
    private static void drawCompass(Vanta mod,FontRenderer fr,int W,int H,Minecraft mc){
        float yaw=((mc.player.rotationYaw%360)+360)%360;
        chip(W/2f-110,8,220,18,0xAA0B1226);
        fr.drawString(dirName(yaw)+"  "+(int)yaw+"°", (int)(W/2f-28), (int)(14), 0xFFFFFF);
    }
    private static void drawCinematic(Vanta mod,ScaledResolution sr,int W,int H){
        Module m=mod.modules.byId("cinematic_edges");
        float v=(float)m.numVal("Vignette",0.35);
        if(v>0.02 && mod.quality>0){
            // cheap edges: top/bottom/left/right dark strips with gradient illusion via alpha rects
            int a=(int)(v*90);
            GlassRenderer.rect(0,0,W,26,(a<<24)); GlassRenderer.rect(0,H-26,W,26,(a<<24));
            GlassRenderer.rect(0,0,20,H,(a<<24)); GlassRenderer.rect(W-20,0,20,H,(a<<24));
        }
        float lb=(float)m.numVal("Letterbox",0);
        if(lb>0){ int lh=(int)(H*lb); GlassRenderer.rect(0,0,W,lh,0xFF000000); GlassRenderer.rect(0,H-lh,W,lh,0xFF000000); }
    }
    private static void drawImpact(Vanta mod,ScaledResolution sr,int W,int H){
        float since=(System.currentTimeMillis()-com.vanta.events.GameEvents.lastHurtAt)/1000f;
        Module m=mod.modules.byId("impact_cinema");
        float dur=(float)m.numVal("Duration",0.35);
        if(since>dur) return;
        float f=1-since/dur;
        int a=(int)(120*f*m.numVal("Intensity",0.6));
        int col=m.colorVal("Color",0xF87171);
        GlassRenderer.rect(0,0,W,10,(a<<24)|(col&0xFFFFFF)); GlassRenderer.rect(0,H-10,W,10,(a<<24)|(col&0xFFFFFF));
        GlassRenderer.rect(0,0,10,H,(a<<24)|(col&0xFFFFFF)); GlassRenderer.rect(W-10,0,10,H,(a<<24)|(col&0xFFFFFF));
    }
}
