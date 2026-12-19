package com.vanta.render;
import com.vanta.Vanta;
import com.vanta.core.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import org.lwjgl.opengl.GL11;
public class SwingRenderer {
    public static float ease(float t,String curve){
        if(t<0)t=0; if(t>1)t=1;
        if("Ease In Out".equals(curve)) return t<0.5f ? 2*t*t : 1-(float)Math.pow(-2*t+2,2)/2;
        if("Linear".equals(curve)) return t;
        if("Back".equals(curve)){ float c=1.70158f; return 1+(c+1)*(float)Math.pow(t-1,3)+c*(float)Math.pow(t-1,2); }
        return 1-(float)Math.pow(1-t,3); // Ease Out
    }
    public static float progress(Minecraft mc){
        if(mc.player==null) return 0;
        EntityLivingBase p=mc.player;
        // 1.12.2 EntityLivingBase.getSwingProgress(float) exists (used by vanilla renderer)
        return p.getSwingProgress(1.0f);
    }
    /** Apply transforms BEFORE vanilla renderItemInFirstPersonSwingArm is called is complex via events;
        VANTA applies via RenderItemInFirstPersonEvent-style hook in GameEvents using RenderPlayerEvent/render overlay:
        the actual matrix is applied in the Forge event handler wrapper (see GameEvents.applySwingTransform). */
    public static void applySwingTransform(Minecraft mc, float swingProgressFromEvent){
        // use event swing progress (0..1 across swing) directly
        pendingProgress = swingProgressFromEvent;
        applySwingTransform(mc);
    }
    private static float pendingProgress = -1;
    public static void applySwingTransform(Minecraft mc){
        Vanta mod=Vanta.get(); if(mod==null||mod.modules==null) return;
        Module sw=mod.modules.byId("swing_studio"); if(sw==null||!sw.enabled) return;
        Module ha=mod.modules.byId("hand_atelier");
        if(ha!=null&&ha.enabled){
            GL11.glTranslatef((float)ha.numVal("Hand X",0),(float)ha.numVal("Hand Y",0),(float)ha.numVal("Hand Z",0));
        }
        float t=pendingProgress>=0?pendingProgress:progress(mc);
        pendingProgress=-1;
        if(t<=0) return;
        double speed=sw.numVal("Swing Speed",1);
        double angleMul=sw.numVal("Swing Angle",1);
        double ret=sw.numVal("Return Speed",1);
        String preset=sw.modeVal("Preset","Classic");
        float e=ease(Math.min(1,t*(float)speed), sw.modeVal("Animation Curve","Ease Out"));
        float swing = (float)Math.sin(e*Math.PI);
        float pitch = -swing*70f*(float)angleMul;
        float yaw=0, roll=0;
        if("Spin".equals(preset)){ roll = swing*360f*(float)angleMul; }
        else if("Reverse".equals(preset)){ pitch = swing*70f*(float)angleMul; yaw = swing*40f; }
        else if("Smooth".equals(preset)){ pitch*=0.6f; yaw=swing*18f; }
        else if("Dynamic".equals(preset)){ pitch*=1.3f; yaw=swing*30f; roll=swing*25f; }
        else if("Custom".equals(preset)){
            pitch = -swing*70f*(float)angleMul;
            roll = (float)sw.numVal("Swing Rotation",0);
            yaw = swing*20f;
        }
        GL11.glRotatef(pitch*(float)(1/ Math.max(0.2,ret)*0.5+0.5),1,0,0);
        GL11.glRotatef(yaw,0,1,0);
        GL11.glRotatef(roll,0,0,1);
        GL11.glTranslatef((float)sw.numVal("Swing Offset X",0),(float)sw.numVal("Swing Offset Y",0),(float)sw.numVal("Swing Offset Z",0));
        float s=(float)sw.numVal("Hand Scale",1);
        if(s!=1f && handIsRight(mc,sw)) GL11.glScalef(s,s,s);
    }
    private static boolean handIsRight(Minecraft mc, Module sw){
        // True when active hand is right (default) or if Right Hand toggle on and player not forced left.
        boolean left=sw.boolVal("Left Hand",false);
        boolean right=sw.boolVal("Right Hand",true);
        return right || !left;
    }
    public static boolean useLeftHand(Module sw){ return sw!=null && sw.boolVal("Left Hand",false); }
}
