package com.vanta.render;
import com.vanta.Vanta;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import java.nio.FloatBuffer;
import java.nio.ByteBuffer;
public class GlassRenderer {
    private static int program = -1;
    private static boolean broken = false;
    private static int fbo = -1, fboTex = -1, fboW, fboH;
    private static final String VERT = "#version 120\nvarying vec2 uv; void main(){ uv=gl_TextureCoord[0].xy; gl_Position=gl_ModelViewProjectionMatrix*gl_Vertex; }";
    private static final String FRAG_BLUR =
      "#version 120\nuniform sampler2D t; uniform vec2 res; uniform float radius; varying vec2 uv;\n"+
      "void main(){ vec2 px=radius/res; vec4 c=texture2D(t,uv)*0.227027;\n"+
      " c+=texture2D(t,uv+vec2(px.x,0.))*0.194595; c+=texture2D(t,uv-vec2(px.x,0.))*0.194595;\n"+
      " c+=texture2D(t,uv+vec2(0.,px.y))*0.121622; c+=texture2D(t,uv-vec2(0.,px.y))*0.121622;\n"+
      " c+=texture2D(t,uv+vec2(px.x,px.y))*0.054054; c+=texture2D(t,uv-vec2(px.x,px.y))*0.054054;\n"+
      " c+=texture2D(t,uv+vec2(px.x,-px.y))*0.054054; c+=texture2D(t,uv-vec2(px.x,-px.y))*0.054054; gl_FragColor=c; }";
    private static final String FRAG_GLASS =
      "#version 120\nuniform sampler2D t; uniform vec2 res; uniform float radius; uniform vec4 tint; varying vec2 uv;\n"+
      "void main(){ vec2 px=radius/res; vec4 c=texture2D(t,uv)*0.3+texture2D(t,uv+vec2(px.x,0.))*0.15+texture2D(t,uv-vec2(px.x,0.))*0.15+texture2D(t,uv+vec2(0.,px.y))*0.15+texture2D(t,uv-vec2(0.,px.y))*0.15;\n"+
      " vec3 col=mix(c.rgb,tint.rgb,tint.a); float e=smoothstep(0.0,0.06,uv.x)*smoothstep(1.0,0.94,uv.x)*smoothstep(0.0,0.08,uv.y)*smoothstep(1.0,0.92,uv.y);\n"+
      " gl_FragColor=vec4(col*(0.92+0.08*e),1.0); }";

    public static int compileOrFallback(String frag){
        if(broken) return -1;
        if(program!=-1) return program;
        try{
            int v=GL20.glCreateShader(GL20.GL_VERTEX_SHADER); GL20.glShaderSource(v,VERT); GL20.glCompileShader(v);
            int f=GL20.glCreateShader(GL20.GL_FRAGMENT_SHADER); GL20.glShaderSource(f,frag); GL20.glCompileShader(f);
            if(GL20.glGetShaderi(f,GL20.GL_COMPILE_STATUS)==0){ broken=true; GL20.glDeleteShader(v); GL20.glDeleteShader(f); return -1; }
            int p=GL20.glCreateProgram(); GL20.glAttachShader(p,v); GL20.glAttachShader(p,f); GL20.glLinkProgram(p);
            if(GL20.glGetProgrami(p,GL20.GL_LINK_STATUS)==0){ broken=true; return -1; }
            program=p; return p;
        }catch(Exception e){ broken=true; return -1; }
    }
    public static void resetProgram(){ if(program!=-1){ try{GL20.glDeleteProgram(program);}catch(Exception ignored){} program=-1; } }
    public static boolean blurAvailable(){ return !broken; }

    // Copy current framebuffer region into a cached, downscaled FBO (reused, never per-frame alloc of new FBO unless resized).
    public static boolean captureBlur(int w,int h,float scale){
        if(broken) return false;
        Vanta mod=Vanta.get(); if(mod!=null && mod.quality==0) return false;
        int tw=Math.max(2,(int)(w*scale)), th=Math.max(2,(int)(h*scale));
        try{
            if(fbo==-1 || tw!=fboW || th!=fboH){
                // LWJGL2: all FBO entry points live in GL30, not GL11. GL_RGBA8 is a GL30 sized-internal-format constant.
                if(fbo!=-1){ GL30.glDeleteFramebuffers(fbo); if(fboTex!=-1) GL11.glDeleteTextures(fboTex); fbo=-1; }
                fboTex=GL11.glGenTextures(); GL11.glBindTexture(GL11.GL_TEXTURE_2D,fboTex);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MIN_FILTER,GL11.GL_LINEAR);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MAG_FILTER,GL11.GL_LINEAR);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_S,GL11.GL_CLAMP);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_T,GL11.GL_CLAMP);
                GL11.glTexImage2D(GL11.GL_TEXTURE_2D,0,GL11.GL_RGBA,tw,th,0,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,(ByteBuffer)null);
                fbo=GL30.glGenFramebuffers(); GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER,fbo);
                GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER,GL30.GL_COLOR_ATTACHMENT0,GL11.GL_TEXTURE_2D,fboTex,0);
                int st=GL30.glCheckFramebufferStatus(GL30.GL_FRAMEBUFFER);
                GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER,0);
                if(st!=GL30.GL_FRAMEBUFFER_COMPLETE){ broken=true; return false; }
                fboW=tw; fboH=th;
            }
            // Same-size blit via copyTexImage is not available for FBO read; use glCopyTexSubImage2D into fboTex after binding FBO read default? Simpler: copy screen into texture directly.
            GL11.glBindTexture(GL11.GL_TEXTURE_2D,fboTex);
            GL11.glCopyTexImage2D(GL11.GL_TEXTURE_2D,0,GL11.GL_RGB,0,0,tw,th,0);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D,-1);
            return true;
        }catch(Exception e){ broken=true; return false; }
    }
    public static void drawBlurQuad(float x,float y,float w,float h,float radius){
        if(fboTex==-1||broken){ return; }
        int p=compileOrFallback(FRAG_GLASS); if(p==-1) return;
        GL20.glUseProgram(p);
        try{
            int uRes=GL20.glGetUniformLocation(p,"res"); GL20.glUniform2f(uRes,fboW,fboH);
            int uR=GL20.glGetUniformLocation(p,"radius"); GL20.glUniform1f(uR,radius);
            int uT=GL20.glGetUniformLocation(p,"tint"); GL20.glUniform4f(uT,0.02f,0.03f,0.07f,0.55f);
        }catch(Exception ignored){}
        GL11.glBindTexture(GL11.GL_TEXTURE_2D,fboTex);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        // uv quad
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0,1); GL11.glVertex2f(x,y);
        GL11.glTexCoord2f(1,1); GL11.glVertex2f(x+w,y);
        GL11.glTexCoord2f(1,0); GL11.glVertex2f(x+w,y+h);
        GL11.glTexCoord2f(0,0); GL11.glVertex2f(x,y+h);
        GL11.glEnd();
        GL20.glUseProgram(0);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D,-1);
    }

    // ---- GUI 2D state: called every frame at GUI open. Vanilla pushes its own state for GuiScreen,
    // but our quads are drawn with raw GL11 — must force a sane 2D pipeline or panels vanish under 3D state. ----
    public static void begin2D(){
        net.minecraft.client.renderer.GlStateManager.enableBlend();
        net.minecraft.client.renderer.GlStateManager.tryBlendFuncSeparate(770,771,1,0);
        net.minecraft.client.renderer.GlStateManager.disableTexture2D();
        net.minecraft.client.renderer.GlStateManager.depthMask(false);
        net.minecraft.client.renderer.GlStateManager.disableLighting();
        net.minecraft.client.renderer.GlStateManager.disableCull();
        GL11.glColor4f(1,1,1,1);
    }
    public static void end2D(){
        net.minecraft.client.renderer.GlStateManager.depthMask(true);
        net.minecraft.client.renderer.GlStateManager.enableLighting();
        net.minecraft.client.renderer.GlStateManager.enableCull();
        GL11.glColor4f(1,1,1,1);
    }
    // ---- 2D helpers (no allocation in loop beyond primitives) ----
    public static void rect(float x,float y,float w,float h,int argb){
        float a=((argb>>>24)&255)/255f, r=((argb>>16)&255)/255f, g=((argb>>8)&255)/255f, b=(argb&255)/255f;
        GL11.glColor4f(r,g,b,a);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glVertex2f(x,y); GL11.glVertex2f(x+w,y); GL11.glVertex2f(x+w,y+h); GL11.glVertex2f(x,y+h);
        GL11.glEnd(); GL11.glColor4f(1,1,1,1);
    }
    public static void gradientV(float x,float y,float w,float h,int top,int bot){
        float at=((top>>>24)&255)/255f, rt=((top>>16)&255)/255f, gt=((top>>8)&255)/255f, bt=(top&255)/255f;
        float ab=((bot>>>24)&255)/255f, rb=((bot>>16)&255)/255f, gb=((bot>>8)&255)/255f, bb=(bot&255)/255f;
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glColor4f(rt,gt,bt,at); GL11.glVertex2f(x,y); GL11.glVertex2f(x+w,y);
        GL11.glColor4f(rb,gb,bb,ab); GL11.glVertex2f(x+w,y+h); GL11.glVertex2f(x,y+h);
        GL11.glEnd(); GL11.glColor4f(1,1,1,1);
    }
    public static void rounded(float x,float y,float w,float h,float r,int argb){
        // cheap rounded rect: center + edge strips + corner fans (few segments, cached by path)
        r=Math.min(r, Math.min(w,h)/2f);
        rect(x+r,y,w-2*r,h,argb); rect(x,y+r,w,h-2*r,argb);
        circleSeg(x+r,y+r,r,argb,90,180); circleSeg(x+w-r,y+r,r,argb,0,90);
        circleSeg(x+w-r,y+h-r,r,argb,270,360); circleSeg(x+r,y+h-r,r,argb,180,270);
    }
    public static void circleSeg(float cx,float cy,float rad,int argb,float a0,float a1){
        float a=((argb>>>24)&255)/255f, r=((argb>>16)&255)/255f, g=((argb>>8)&255)/255f, b=(argb&255)/255f;
        GL11.glColor4f(r,g,b,a); GL11.glBegin(GL11.GL_TRIANGLE_FAN); GL11.glVertex2f(cx,cy);
        int seg=6; for(int i=0;i<=seg;i++){ double ang=Math.toRadians(a0+(a1-a0)*i/seg); GL11.glVertex2f(cx+(float)Math.cos(ang)*rad, cy+(float)Math.sin(ang)*rad); }
        GL11.glEnd(); GL11.glColor4f(1,1,1,1);
    }
    public static void border(float x,float y,float w,float h,float t,int argb){
        rect(x,y,w,t,argb); rect(x,y+h-t,w,t,argb); rect(x,y,t,h-t,argb); rect(x+w-t,y,t,h-t,argb);
    }
    public static void glowLine(float x,float y,float w,float alpha,int rgb){
        int a=(int)(120*alpha); int c=(a<<24)|(rgb&0xFFFFFF);
        rect(x,y-1,w,1,(a/2<<24)|(rgb&0xFFFFFF)); rect(x,y,w,1,c); rect(x,y+1,w,1,(a/2<<24)|(rgb&0xFFFFFF));
    }
    public static int withAlpha(int argb,float mul){ int a=(int)(((argb>>>24)&255)*mul); if(a<0)a=0; if(a>255)a=255; return (a<<24)|(argb&0xFFFFFF); }
    public static int lerpColor(int c1,int c2,float t){
        int a1=(c1>>>24)&255, r1=(c1>>16)&255, g1=(c1>>8)&255, b1=c1&255;
        int a2=(c2>>>24)&255, r2=(c2>>16)&255, g2=(c2>>8)&255, b2=c2&255;
        return ((int)(a1+(a2-a1)*t)<<24)|((int)(r1+(r2-r1)*t)<<16)|((int)(g1+(g2-g1)*t)<<8)|(int)(b1+(b2-b1)*t);
    }
}
