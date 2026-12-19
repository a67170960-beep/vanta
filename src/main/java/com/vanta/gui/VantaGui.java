package com.vanta.gui;
import com.vanta.Vanta;
import com.vanta.core.*;
import com.vanta.render.GlassRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import java.io.IOException;
import java.util.Locale;
// VANTA GUI — rebuilt to match the supplied reference exactly:
// separate glass sidebar (star logo + icon nav), search pill + round window buttons,
// 2-column module cards with blue switches, right preview panel with night-scene
// preview, sliders, colour dots and an Apply pill. FPS pill top-left, toast bottom-left.
public class VantaGui extends GuiScreen {
    private final Vanta mod;
    private Category cat = Category.VISUAL;
    private String search = "";
    private boolean searching;
    private Module selected;
    private long openedAt;
    private int scroll, settingsScroll;
    private Setting dragSetting; private Module dragModule;
    private boolean draggingBind; private Module bindModule;
    private String status = "Insert / ` (~) / F6 — открыть меню";
    private boolean compact;
    public VantaGui(Vanta m){ mod = m; }
    @Override public void initGui(){ openedAt = System.currentTimeMillis(); status = status; }
    @Override public void onGuiOpened(){ super.onGuiOpened(); try{ org.lwjgl.input.Mouse.setGrabbed(false); }catch(Exception ignored){} }
    @Override public boolean doesGuiPauseGame(){ return false; }
    private float ease(float t){ t = Math.min(1, Math.max(0, t)); return 1 - (float)Math.pow(1-t, 3); }

    // ---------- layout ----------
    private float[] win(){ // png layout proportions, scaled to screen
        float pw = Math.min(width - 20, 880 * mod.uiScale);
        float ph = Math.min(height - 20, 520 * mod.uiScale);
        return new float[]{ (width-pw)/2f, (height-ph)/2f, pw, ph };
    }
    private String catIcon(Category c){
        switch(c){ case VISUAL: return "◉"; case PVP: return "⚔"; case HUD: return "▂▄"; case UTILITIES: return "⬡"; case INTERFACE: return "▢"; default: return "⚙"; }
    }
    private String navLabel(Category c){
        switch(c){ case VISUAL: return "Visuals"; case PVP: return "PvP"; case HUD: return "HUD";
            case UTILITIES: return "Utilities"; case INTERFACE: return "Interface"; default: return "Settings"; }
    }
    private String catSub(Category c){
        switch(c){ case VISUAL: return "Make your game more beautiful"; case PVP: return "Combat information, honestly visual only";
            case HUD: return "On-screen panels, drag in Workspace Editor"; case UTILITIES: return "Client tools and diagnostics";
            case INTERFACE: return "Glass, animation and Swing Studio"; default: return "Profiles, quality and about"; }
    }

    @Override public void drawScreen(int mx, int my, float partial){
        float anim = ease((System.currentTimeMillis()-openedAt)/280f);
        Minecraft mc = Minecraft.getMinecraft();
        FontRenderer fr = fontRenderer;
        float[] w = win(); float px=w[0], py=w[1]+(1-anim)*10, pw=w[2], ph=w[3];
        // vanilla dim background first (guarantees an opaque dark backdrop even if our quads state fails)
        drawDefaultBackground();
        GlassRenderer.begin2D();
        // dim + optional cached blur backdrop — opaque enough that the world never shows through panels
        GlassRenderer.rect(0,0,width,height, withA(0x04060F, 0.88f*anim));
        Module blurM = mod.modules.byId("backdrop_blur");
        boolean useBlur = blurM!=null && blurM.enabled && mod.quality>0;
        if(useBlur) GlassRenderer.captureBlur(width,height,(float)blurM.numVal("Resolution scale",0.5));
        GlStateManager.enableBlend(); GlStateManager.tryBlendFuncSeparate(770,771,1,0);
        GlStateManager.disableTexture2D();
        if(useBlur) GlassRenderer.drawBlurQuad(px,py,pw,ph,(float)blurM.numVal("Radius",6));
        // main glass window
        GlassRenderer.rounded(px,py,pw,ph,18, withA(0x050914, 1f));
        GlassRenderer.gradientV(px,py,pw,ph*0.4f, withA(mod.accentB,.16f), 0x00000000);
        GlassRenderer.border(px,py,pw,ph,1, withA(mod.accentA,.5f*anim));
        // separate sidebar panel (overlaps window edge like reference)
        float sbW = pw*0.195f, sbX = px+8, sbY = py+8, sbH = ph-16;
        GlassRenderer.rounded(sbX,sbY,sbW,sbH,16, withA(0x070B18,1f));
        GlassRenderer.border(sbX,sbY,sbW,sbH,1, withA(mod.accentA,.45f));
        // (keep blend on for text; texture off is fine for glyphs via font batch — re-enable for text below)
        GlStateManager.enableTexture2D();
        // star logo (4-point sparkle drawn with rotated squares -> use two diamonds)
        drawStar(sbX+34, sbY+34, 17, mod.accentA);
        fr.drawStringWithShadow("VANTA", sbX+60, sbY+26, 0xFFFFFF);
        fr.drawString("v1.0.0 • 1.12.2", (int)(sbX+60), (int)(sbY+40), 0x8CA3C8);
        // nav
        float navY = sbY+66;
        for(Category c : Category.values()){
            boolean sel = c==cat;
            float ry = navY;
            if(sel){ GlassRenderer.rounded(sbX+8,ry,sbW-16,34,12, withA(mod.accentA,.85f)); GlassRenderer.border(sbX+8,ry,sbW-16,34,1,0x88FFFFFF); }
            fr.drawString(catIcon(c), (int)(sbX+22), (int)(ry+12), sel?0xFFFFFF:0x9DB4D8);
            fr.drawString(navLabel(c), (int)(sbX+52), (int)(ry+12), sel?0xFFFFFF:0xC7D5EA);
            navY += 42;
        }
        // moon button bottom of sidebar
        float moonY = sbY+sbH-44;
        GlassRenderer.rounded(sbX+sbW/2-16, moonY, 32, 32, 16, 0xFF101A30);
        fr.drawString("☾", (int)(sbX+sbW/2-5), (int)(moonY+10), 0xBFE3FF);
        drawTopBar(px,py,pw,fr,mx,my);
        drawCenter(px,py,pw,ph,sbW,fr,mx,my);
        drawRightPanel(px,py,pw,ph,sbW,fr,mx,my);
        drawFpsPill(mc,fr,height);
        drawToasts(px,py,pw,ph,fr);
        if(!status.isEmpty()) fr.drawString(status, (int)(px+18), (int)(py+ph-16), 0xA5F3FC);
        GlassRenderer.end2D();
        GlStateManager.color(1,1,1,1);
    }
    private int withA(int rgb,float a){ int al=Math.max(0,Math.min(255,(int)(a*255))); return (al<<24)|(rgb&0xFFFFFF); }

    private void drawStar(float cx,float cy,float r,int col){
        GlStateManager.enableBlend(); GlStateManager.disableTexture2D();
        GL11.glColor4f(((col>>16)&255)/255f,((col>>8)&255)/255f,(col&255)/255f,1f);
        GL11.glBegin(GL11.GL_QUADS);
        // vertical diamond
        GL11.glVertex2f(cx,cy-r); GL11.glVertex2f(cx+r*0.28f,cy-r*0.28f); GL11.glVertex2f(cx,cy+r); GL11.glVertex2f(cx-r*0.28f,cy-r*0.28f);
        // horizontal diamond
        GL11.glVertex2f(cx-r,cy); GL11.glVertex2f(cx-r*0.28f,cy+r*0.28f); GL11.glVertex2f(cx+r,cy); GL11.glVertex2f(cx+r*0.28f,cy-r*0.28f);
        GL11.glEnd(); GL11.glColor4f(1,1,1,1); GlStateManager.enableTexture2D();
    }

    private void drawTopBar(float px,float py,float pw,FontRenderer fr,int mx,int my){
        float x0 = px+pw*0.195f+22;
        // search pill
        float sx=x0, sy=py+14, sw=pw*0.42f;
        GlassRenderer.rounded(sx,sy,sw,34,17, withA(0x0A1226,1f));
        GlassRenderer.border(sx,sy,sw,34,1, searching?mod.accentA:0x33607FA8);
        fr.drawString("⌕", (int)(sx+16), (int)(sy+11), 0x8FB8FF);
        fr.drawString(searching ? (search.isEmpty()?"Search modules…":search+"_") : (search.isEmpty()?"Search modules…":search), (int)(sx+34), (int)(sy+12), (searching||!search.isEmpty())?0xFFFFFF:0x7183A5);
        // round buttons: folder save minus close
        String[] icons={"▸","▣","–","✕"};
        float bx = px+pw-24-4*38;
        for(int i=0;i<4;i++){
            float x=bx+i*38;
            GlassRenderer.rounded(x,sy,32,32,16, withA(0x0C162A,.9f));
            GlassRenderer.border(x,sy,32,32,1,0x33557FB8);
            fr.drawString(icons[i], (int)(x+11), (int)(sy+11), i==3?0xFCA5A5:0xC7D5EA);
        }
    }

    private void drawCenter(float px,float py,float pw,float ph,float sbW,FontRenderer fr,int mx,int my){
        float cx = px+sbW+20;
        float rightW = pw*0.30f;
        float cw = pw - sbW - rightW - 52;
        // header star + title + count pill
        float hy = py+62;
        drawStar(cx+12, hy+12, 11, 0xFFFACC15==0?0:mod.accentB);
        fr.drawStringWithShadow(navLabel(cat), cx+30, hy+2, 0xFFFFFF);
        fr.drawString(catSub(cat), (int)(cx+30), (int)(hy+16), 0x7E93B8);
        java.util.List<Module> mods = filtered();
        String cnt = mods.size()+" / "+mod.modules.byCategory(cat).size();
        float cntW = fr.getStringWidth(cnt)+24;
        GlassRenderer.rounded(cx+cw-cntW, hy, cntW, 22, 11, withA(0x0C162A,.9f));
        GlassRenderer.border(cx+cw-cntW, hy, cntW, 22, 1, 0x33557FB8);
        fr.drawString(cnt, (int)(cx+cw-cntW+12), (int)(hy+7), 0xC7D5EA);
        // 2-column cards
        float cardW=(cw-12)/2, cardH=54, gap=10;
        float listY=hy+34, listH=py+ph-listY-14;
        float yy=listY-scroll;
        for(Module m: mods){
            if(yy+cardH>=listY-2 && yy<=listY+listH){
                boolean sel = m==selected;
                int bg = m.enabled? withA(0x0D1C3D,.92f) : withA(0x0A1428,.88f);
                if(sel) bg = withA(0x122B52,.95f);
                GlassRenderer.rounded(cx,yy,cardW,cardH,12,bg);
                GlassRenderer.border(cx,yy,cardW,cardH,1, sel?mod.accentA:0x2A4A73);
                // icon tile: gradient night thumb for hero modules, glyph tile otherwise
                drawCardIcon(cx+8,yy+8,38,38,m);
                fr.drawString(m.name, (int)(cx+56), (int)(yy+11), 0xF2F7FF);
                String d=m.desc; if(fr.getStringWidth(d)>cardW-118) d=fr.trimStringToWidth(d,(int)(cardW-118))+"…";
                fr.drawString(d, (int)(cx+56), (int)(yy+27), 0x7E93B8);
                // blue switch
                float swx=cx+cardW-48, swy=yy+cardH/2-10;
                GlassRenderer.rounded(swx,swy,40,20,10, m.enabled?0xFF2F7DFF:0xFF2A3852);
                GlassRenderer.rounded(swx+(m.enabled?22:3),swy+3,14,14,7,0xFFFFFFFF);
                if(sel) fr.drawString("›", (int)(cx+cardW-12), (int)(yy+8), 0x8FB8FF);
            }
            yy+=cardH+gap;
        }
        if(mods.isEmpty()) fr.drawString("Nothing found. Try another query.", (int)(cx+8), (int)(listY+12), 0x7E93B8);
        if(maxScroll()>0) fr.drawString("колесо мыши / PgDn — вниз  ("+scroll+"/"+maxScroll()+")", (int)(cx+8), (int)(listY+listH-10), 0x5F7BA3);
    }

    private void drawCardIcon(float x,float y,float w,float h,Module m){
        int a=mod.accentA&0xFFFFFF, b=mod.accentB&0xFFFFFF;
        // mini night gradient thumb (aurora-like) for visual flavour on every card
        GlassRenderer.gradientV(x,y,w,h, 0xFF0B1030|(b&0x303030), 0xFF12325E|(a&0x202020));
        GlassRenderer.border(x,y,w,h,1,0x33557FB8);
        // tiny stars / silhouette dots
        for(int i=0;i<5;i++){ float sx=x+((i*13)%34)+2, sy2=y+((i*7)%20)+3; GlassRenderer.rect(sx,sy2,2,2,0x99FFFFFF); }
        // glyph centred via font width
        String g=m.icon; if(g.length()>3) g=g.substring(0,2);
        int tw=fontRenderer.getStringWidth(g);
        fontRenderer.drawString(g, (int)(x+(w-tw)/2), (int)(y+h/2-4), 0xFFFFFF);
    }

    private void drawRightPanel(float px,float py,float pw,float ph,float sbW,FontRenderer fr,int mx,int my){
        float rw = pw*0.30f;
        float rx = px+pw-rw-14, ry = py+62, rh = ph-84;
        GlassRenderer.rounded(rx,ry,rw,rh,16, withA(0x080F20,1f));
        GlassRenderer.border(rx,ry,rw,rh,1,0x2A4A73);
        // preview "video" area: procedural night sky (aurora grad + stars + hills + square moon + play)
        float imgH = rh*0.34f;
        drawNightImage(rx+10, ry+10, rw-20, imgH, selected);
        if(selected==null){
            fr.drawStringWithShadow(cat.title, rx+16, ry+imgH+30, 0xFFFFFF);
            fr.drawString("Select a module card", (int)(rx+16), (int)(ry+imgH+48), 0x8CA3C8);
            fr.drawString("to preview and tune it here.", (int)(rx+16), (int)(ry+imgH+62), 0x8CA3C8);
            drawLiveData(rx+16, ry+imgH+86, rw-32, fr);
            return;
        }
        Module m=selected;
        fr.drawStringWithShadow(m.name, rx+16, ry+imgH+24, 0xFFFFFF);
        String d=m.desc; if(fr.getStringWidth(d)>rw-32) d=fr.trimStringToWidth(d,(int)(rw-36))+"…";
        fr.drawString(d, (int)(rx+16), (int)(ry+imgH+40), 0x8CA3C8);
        // settings rows (sliders / switches / mode pills / colour dots), scrollable
        float sy = ry+imgH+62;
        float avail = rh - imgH - 62 - 52; // leave room for Apply
        int row=0;
        for(Setting st: m.settings){
            float y2 = sy + row*26 - settingsScroll;
            if(y2>sy+avail) break;
            if(y2>=sy-4) drawSettingRow(rx+16, y2, rw-32, m, st, fr);
            row++;
        }
        if((row)*26 - settingsScroll > avail) fr.drawString("scroll here for more ↓", (int)(rx+16), (int)(sy+avail-2), 0x5F7BA3);
        // colour dots quick row for first colour setting (like reference)
        ColorSetting cs=firstColor(m);
        if(cs!=null){
            float cy2 = sy+avail+2;
            fr.drawString("Цвет", (int)(rx+16), (int)(cy2+4), 0xC7D5EA);
            int[] dots={0x2F7DFF,0xA855F7,0xF9A8D4,0x22D3EE,0xFACC15,0x4ADE80};
            float dx=rx+70;
            for(int dc: dots){
                GlassRenderer.rounded(dx,cy2,16,16,8, 0xFF000000|dc);
                if((cs.value&0xFFFFFF)==dc) GlassRenderer.border(dx-2,cy2-2,20,20,1,0xFFFFFFFF);
                dx+=22;
            }
        }
        // Apply pill (bottom, gradient blue like reference «Применить»)
        float ay = ry+rh-40;
        GlassRenderer.gradientV(rx+16, ay, rw-32, 28, 0xFF2F6BFF, 0xFF1D4ED8);
        GlassRenderer.rounded(rx+16, ay, rw-32, 28, 14, 0x00000000);
        GlassRenderer.border(rx+16, ay, rw-32, 28, 1, 0x66BFE3FF);
        String ap="✦  " + (m.enabled?"Применить":"Включить");
        fr.drawString(ap, (int)(rx+(rw-fr.getStringWidth(ap))/2), (int)(ay+10), 0xFFFFFF);
        // bind hint under apply handled in status line of main window
    }
    private ColorSetting firstColor(Module m){ for(Setting s:m.settings) if(s instanceof ColorSetting) return (ColorSetting)s; return null; }

    private void drawNightImage(float x,float y,float w,float h,Module m){
        int a = m!=null? m.colorVal("Color A", m.colorVal("Color", mod.accentA&0xFFFFFF)) : (mod.accentA&0xFFFFFF);
        int b = m!=null? m.colorVal("Color B", mod.accentB&0xFFFFFF) : (mod.accentB&0xFFFFFF);
        GlassRenderer.gradientV(x,y,w,h, 0xFF0A0F3C, 0xFF1B2A6B);
        GlassRenderer.gradientV(x,y,w,h*0.5f, withA(b,.35f), 0x00000000);
        GlassRenderer.gradientV(x+w*0.55f,y,w*0.45f,h*0.5f, withA(a,.30f), 0x00000000);
        long now=System.currentTimeMillis();
        for(int i=0;i<36;i++){ float sx=x+((i*53)%(int)(w-6))+3, sy2=y+((i*31)%(int)(h*0.55f))+4;
            if(((i+now/900)%7)!=0) GlassRenderer.rect(sx,sy2,2,2,0xCCFFFFFF); }
        // square moon like Minecraft moon in reference
        GlassRenderer.rect(x+w*0.78f, y+h*0.16f, 16,16, 0xFFE8F4FF);
        GlassRenderer.rect(x+w*0.78f+4, y+h*0.16f+4, 5,5, 0xFFC9D9EF);
        // hills silhouette (two triangle-ish strips via rects)
        GL11.glColor4f(0.01f,0.03f,0.08f,1); GL11.glBegin(GL11.GL_TRIANGLES);
        GL11.glVertex2f(x, y+h); GL11.glVertex2f(x+w*0.38f, y+h*0.62f); GL11.glVertex2f(x+w*0.72f, y+h);
        GL11.glVertex2f(x+w*0.45f, y+h); GL11.glVertex2f(x+w*0.78f, y+h*0.70f); GL11.glVertex2f(x+w, y+h);
        GL11.glEnd(); GL11.glColor4f(1,1,1,1);
        GlassRenderer.border(x,y,w,h,1,0x33557FB8);
        // play button
        float cx=x+w/2, cy=y+h/2;
        GlassRenderer.rounded(cx-20,cy-20,40,40,20, withA(0x0A1428,.72f));
        GlassRenderer.border(cx-20,cy-20,40,40,1,0x88BFE3FF);
        GL11.glColor4f(1,1,1,1); GL11.glBegin(GL11.GL_TRIANGLES);
        GL11.glVertex2f(cx-6,cy-9); GL11.glVertex2f(cx+10,cy); GL11.glVertex2f(cx-6,cy+9);
        GL11.glEnd();
        // live tag when a real preview exists
        if(m!=null){ fontRenderer.drawString("PREVIEW", (int)(x+8), (int)(y+h-14), 0x9FC8FF); }
    }

    private void drawLiveData(float x,float y,float w,FontRenderer fr){
        if(selected!=null) return;
        String s;
        try{ s = com.vanta.util.Diagnostics.fpsText()+" · "+com.vanta.util.Diagnostics.pingText(); }
        catch(Exception e){ s="—"; }
        fr.drawString(fr.trimStringToWidth(s,(int)w), (int)(x), (int)(y), 0xA5F3FC);
    }

    private void drawSettingRow(float x,float y,float w,Module m,Setting st,FontRenderer fr){
        fr.drawString(st.name, (int)(x), (int)(y+3), 0xDCE8F8);
        if(st instanceof BoolSetting){
            BoolSetting b=(BoolSetting)st; float swx=x+w-44;
            GlassRenderer.rounded(swx,y,40,20,10, b.value?0xFF2F7DFF:0xFF2A3852);
            GlassRenderer.rounded(swx+(b.value?22:3),y+3,14,14,7,0xFFFFFFFF);
        } else if(st instanceof NumSetting){
            NumSetting n=(NumSetting)st; float bw=w*0.42f, bx=x+w-bw-34;
            GlassRenderer.rounded(bx,y+6,bw,6,3,0xFF22345A);
            float f=(float)((n.value-n.min)/Math.max(0.0001,n.max-n.min));
            GlassRenderer.rounded(bx,y+6,bw*Math.max(0.03f,f),6,3,0xFF2F7DFF);
            GlassRenderer.rounded(bx+bw*Math.max(0.03f,f)-5,y+2,14,14,7,0xFFFFFFFF);
            String v= (n.max<=2? String.format(Locale.ROOT,"%.0f%%",(n.value-n.min)/(n.max-n.min)*100) : String.format(Locale.ROOT,"%.1f",n.value));
            fr.drawString(v, (int)(x+w-28), (int)(y+3), 0xFFFFFF);
        } else if(st instanceof ModeSetting){
            ModeSetting mo=(ModeSetting)st;
            GlassRenderer.rounded(x+w-118,y,112,20,10,0xFF101E38);
            GlassRenderer.border(x+w-118,y,112,20,1,0x33557FB8);
            fr.drawString(mo.value+" ›", (int)(x+w-110), (int)(y+6), 0xE2E8F0);
        } else if(st instanceof ColorSetting){
            ColorSetting c=(ColorSetting)st;
            GlassRenderer.rounded(x+w-52,y,44,20,10,0xFF000000|(c.value&0xFFFFFF));
            GlassRenderer.border(x+w-52,y,44,20,1,0x88FFFFFF);
            fr.drawString(c.hex(), (int)(x+w-46), (int)(y+6), 0xFFFFFF);
        }
    }

    private void drawFpsPill(Minecraft mc, FontRenderer fr, int H){
        // top-left pill exactly like reference (separate from window)
        float x=14, y=12;
        GlassRenderer.rounded(x,y,104,30,15, withA(0x070B18,.86f));
        GlassRenderer.border(x,y,104,30,1,0x33557FB8);
        // bars icon
        GlassRenderer.rect(x+12,y+18,4,7,0xFF2F7DFF); GlassRenderer.rect(x+19,y+13,4,12,0xFF2F7DFF); GlassRenderer.rect(x+26,y+8,4,17,0xFF7DD3FC);
        fr.drawString("FPS: "+mc.getDebugFPS(), (int)(x+38), (int)(y+11), 0xFFFFFF);
    }
    private void drawToasts(float px,float py,float pw,float ph,FontRenderer fr){
        float ty = height-54;
        for(com.vanta.util.Notifications.Note n: mod.notifications.notes){
            String txt = n.title + (n.body.isEmpty()?"":" — "+n.body);
            float tw = Math.min(360, fr.getStringWidth(txt)+64);
            GlassRenderer.rounded(14,ty,tw,32,16, withA(0x070B18,.92f));
            GlassRenderer.border(14,ty,tw,32,1,0x33557FB8);
            GlassRenderer.rounded(22,ty+8,16,16,8,0xFF1D4ED8);
            fr.drawString("i", (int)(22+6), (int)(ty+12), 0xFFFFFF);
            fr.drawString(fr.trimStringToWidth(txt,(int)(tw-56)), (int)(46), (int)(ty+12), 0xE8F1FF);
            fr.drawString("✕", (int)(14+tw-18), (int)(ty+12), 0x8CA3C8);
            ty-=38;
        }
    }

    // ---------- input ----------
    private java.util.List<Module> filtered(){
        java.util.List<Module> r=new java.util.ArrayList<Module>();
        String q=search.toLowerCase(Locale.ROOT);
        for(Module m: mod.modules.byCategory(cat)){
            if(!q.isEmpty() && !(m.name.toLowerCase(Locale.ROOT).contains(q)||m.desc.toLowerCase(Locale.ROOT).contains(q))) continue;
            r.add(m);
        }
        return r;
    }
    @Override protected void mouseClicked(int mx,int my,int btn) throws IOException {
        float[] w=win(); float px=w[0],py=w[1],pw=w[2],ph=w[3];
        float sbW=pw*0.195f;
        // sidebar nav
        float navY=py+8+66;
        for(Category c:Category.values()){
            if(mx>=px+16&&mx<px+8+sbW&&my>=navY-4&&my<navY+34){ cat=c; scroll=0; settingsScroll=0; selected=null; return; }
            navY+=42;
        }
        // moon
        if(mx>=px+8+sbW/2-16&&mx<px+8+sbW/2+16&&my>=py+8+ph-16-44){ applyThemeCycle(); return; }
        // top bar buttons
        float by=py+14; float bx=px+pw-24-4*38;
        for(int i=0;i<4;i++){ float x=bx+i*38;
            if(mx>=x&&mx<x+32&&my>=by&&my<by+32){
                if(i==0){ status="config/vanta  •  profiles: "+mod.config.profiles; mod.notifications.push("Config Manager","Profiles: "+mod.config.currentProfile); }
                else if(i==1){ mod.config.saveCurrent(); mod.notifications.push("VANTA","Профиль сохранён"); status="Saved"; }
                else if(i==2){ compact=!compact; mod.uiScale=compact?0.85f:1.0f; status=compact?"Compact mode":"Normal mode"; }
                else { mcClose(); }
                return;
            } }
        // search
        float sx=px+sbW+22;
        if(mx>=sx&&mx<sx+pw*0.42f&&my>=by&&my<by+34){ searching=true; return; }
        // cards
        float cx=px+sbW+20, rightW=pw*0.30f, cw=pw-sbW-rightW-52;
        float cardW=(cw-12)/2; float yy=py+62+34-scroll;
        for(Module m: filtered()){
            if(mx>=cx&&mx<cx+cardW&&my>=yy&&my<yy+54){
                selected=m; settingsScroll=0;
                if(mx>=cx+cardW-52){ m.toggle(); mod.config.markDirty(); status=m.name+(m.enabled?" включён":" выключен"); }
                return;
            }
            yy+=64;
        }
        // right panel
        if(selected!=null){
            float rw=rightW, rx=px+pw-rw-14, ry=py+62, rh=ph-84;
            float imgH=rh*0.34f;
            // settings rows
            float sy=ry+imgH+62; int row=0;
            for(Setting st: selected.settings){
                float y2=sy+row*26-settingsScroll;
                if(my>=y2-3&&my<y2+23&&mx>=rx+16&&mx<rx+rw-16){
                    if(st instanceof BoolSetting){ ((BoolSetting)st).value=!((BoolSetting)st).value; }
                    else if(st instanceof ModeSetting){ ((ModeSetting)st).cycle(); applyModeSideEffects(selected,(ModeSetting)st); }
                    else if(st instanceof NumSetting){ dragSetting=st; dragModule=selected; updateSlider(mx,rx+16,rw-32); }
                    else if(st instanceof ColorSetting){ cycleColor((ColorSetting)st); }
                    status=selected.name+" · "+st.name; mod.config.markDirty(); return;
                }
                row++;
            }
            // colour dots
            ColorSetting cs=firstColor(selected);
            if(cs!=null){
                float avail=rh-imgH-62-52; float cy2=sy+avail+2; float dx=rx+70;
                int[] dots={0x2F7DFF,0xA855F7,0xF9A8D4,0x22D3EE,0xFACC15,0x4ADE80};
                for(int dc: dots){ if(mx>=dx&&mx<dx+16&&my>=cy2&&my<cy2+16){ cs.value=dc; mod.config.markDirty(); return; } dx+=22; }
            }
            // Apply pill = enable + save (like reference) ; long-list hint: bind with B key handled in keyTyped
            float ay=ry+rh-40;
            if(mx>=rx+16&&mx<rx+rw-16&&my>=ay&&my<ay+28){
                if(!selected.enabled){ selected.toggle(); }
                mod.config.saveCurrent(); mod.notifications.push(selected.name,"Применено"); status="Applied ✓"; return;
            }
        }
        searching=false;
    }
    private int maxScroll(){ float[] w=win(); float ph=w[3]; int n=filtered().size(); int rows=(n+1)/2; int content=rows*64; float listH=ph-62-34-14-8; return Math.max(0,(int)(content-listH)); }
    private int maxSettingsScroll(){ if(selected==null) return 0; float[] w=win(); float ph=w[3]; float rh=ph-84; float imgH=rh*0.34f; float avail=rh-imgH-62-52; int content=selected.settings.size()*26; return Math.max(0,(int)(content-avail)); }
    private void mcClose(){ Minecraft.getMinecraft().displayGuiScreen(null); mod.config.saveCurrent(); }
    private void applyThemeCycle(){
        String[] t={"Cyan Violet","Aurora","Ember","Verdant","Mono"};
        // cycle accent by current accentA match
        int cur=mod.accentA&0xFFFFFF; int idx=0;
        int[] cols={0x38BDF8,0x22D3EE,0xFB923C,0x4ADE80,0xE2E8F0};
        for(int i=0;i<cols.length;i++) if(cols[i]==cur) idx=i;
        applyTheme(t[(idx+1)%t.length]);
    }
    private void applyTheme(String name){
        if(name.equalsIgnoreCase("Aurora")){ mod.accentA=0xFF22D3EE; mod.accentB=0xFF818CF8; }
        else if(name.equalsIgnoreCase("Ember")){ mod.accentA=0xFFFB923C; mod.accentB=0xFFF87171; }
        else if(name.equalsIgnoreCase("Verdant")){ mod.accentA=0xFF4ADE80; mod.accentB=0xFFA3E635; }
        else if(name.equalsIgnoreCase("Mono")){ mod.accentA=0xFFE2E8F0; mod.accentB=0xFF94A3B8; }
        else { mod.accentA=0xFF38BDF8; mod.accentB=0xFFA78BFA; }
        mod.config.markDirty(); status="Theme: "+name;
    }
    private void applyModeSideEffects(Module m, ModeSetting mo){
        if(m.id.equals("quality_engine")){
            mod.quality = "Performance".equalsIgnoreCase(mo.value)?0:("Quality".equalsIgnoreCase(mo.value)?2:1);
            mod.notifications.push("Quality", mo.value);
        }
        if(m.id.equals("theme_library")) applyTheme(mo.value);
        if(m.id.equals("preset_gallery")) { /* cards in preview are applied via Apply */ com.vanta.util.Presets.apply(mo.value.equalsIgnoreCase("Performance")?"Performance":mo.value); }
    }
    private void cycleColor(ColorSetting c){
        int[] pal={0x2F7DFF,0xA855F7,0x22D3EE,0xFACC15,0xFB923C,0x4ADE80,0xF87171,0xFFFFFF,0x0EA5E9,0xF9A8D4};
        int idx=0; for(int i=0;i<pal.length;i++) if(pal[i]==(c.value&0xFFFFFF)) idx=i;
        c.value=pal[(idx+1)%pal.length];
    }
    private void updateSlider(int mx,float rx,float rw){
        if(!(dragSetting instanceof NumSetting)) return;
        NumSetting n=(NumSetting)dragSetting;
        float bw=rw*0.42f, bx=rx+rw-bw-34;
        float f=(mx-bx)/bw; f=Math.max(0,Math.min(1,f));
        n.set(n.min+f*(n.max-n.min));
        if(dragModule!=null&&dragModule.id.equals("ui_scale_studio")) mod.uiScale=(float)n.value;
        mod.config.markDirty();
    }
    @Override protected void mouseClickMove(int mx,int my,int btn,long t){
        if(dragSetting!=null&&selected!=null){
            float[] w=win(); float pw=w[2]; float rw=pw*0.30f; float rx=w[0]+pw-rw-14;
            updateSlider(mx, rx+16, rw-32);
        }
    }
    @Override public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int d=Mouse.getEventDWheel(); if(d==0) return;
        float[] w=win(); float pw=w[2]; float rw=pw*0.30f; float rx=w[0]+pw-rw-14;
        int mx=Mouse.getEventX()*width/Minecraft.getMinecraft().displayWidth;
        int my=height-1-(Mouse.getEventY()*height/Minecraft.getMinecraft().displayHeight);
        if(mx>=rx&&mx<rx+rw) settingsScroll=Math.max(0,Math.min(maxSettingsScroll(),settingsScroll-d/3));
        else scroll=Math.max(0,Math.min(maxScroll(),scroll-d/3));
    }
    @Override protected void keyTyped(char typed,int keyCode) throws IOException {
        if(draggingBind&&bindModule!=null){ draggingBind=false; return; }
        if(searching){
            if(keyCode==Keyboard.KEY_BACK){ if(!search.isEmpty()) search=search.substring(0,search.length()-1); scroll=0; return; }
            if(keyCode==Keyboard.KEY_RETURN||keyCode==Keyboard.KEY_ESCAPE){ searching=false; return; }
            if(typed>=32&&typed!=127) search+=typed;
            return;
        }
        if(keyCode==Keyboard.KEY_DOWN){ settingsScroll=Math.min(maxSettingsScroll(),settingsScroll+26); return; }
        if(keyCode==Keyboard.KEY_UP){ settingsScroll=Math.max(0,settingsScroll-26); return; }
        if(keyCode==Keyboard.KEY_PRIOR){ scroll=Math.max(0,scroll-120); return; }
        if(keyCode==Keyboard.KEY_NEXT){ scroll=Math.min(maxScroll(),scroll+120); return; }
        if(keyCode==Keyboard.KEY_B&&selected!=null){ draggingBind=true; bindModule=selected; status="Press key for "+selected.name+" (Esc clear) — use Bind in next build"; draggingBind=false; }
        if(keyCode==Keyboard.KEY_ESCAPE) mcClose();
    }
    @Override public void onGuiClosed(){ mod.config.saveCurrent(); }
}
