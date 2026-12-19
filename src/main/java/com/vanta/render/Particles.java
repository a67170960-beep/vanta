package com.vanta.render;
import java.util.Random;
public class Particles {
    public static class P { public float x,y,z,vx,vy,vz,life,max; public int color; }
    private final P[] pool;
    private int aliveCap = 64;
    private final Random rnd = new Random(12345);
    public Particles(int cap){ pool=new P[cap]; for(int i=0;i<cap;i++) pool[i]=new P(); }
    public void setCap(int c){ aliveCap=Math.max(0,Math.min(pool.length,c)); }
    public int cap(){ return aliveCap; }
    public int alive(){ int n=0; for(int i=0;i<aliveCap;i++) if(pool[i].life>0) n++; return n; }
    public void spawn(float x,float y,float z,float spread,int color,float life){
        for(int i=0;i<aliveCap;i++){ P p=pool[i]; if(p.life<=0){
            p.x=x+(rnd.nextFloat()-0.5f)*spread; p.y=y+(rnd.nextFloat()-0.5f)*spread; p.z=z+(rnd.nextFloat()-0.5f)*spread;
            p.vx=(rnd.nextFloat()-0.5f)*0.02f; p.vy=rnd.nextFloat()*0.03f; p.vz=(rnd.nextFloat()-0.5f)*0.02f;
            p.life=p.max=life*(0.6f+rnd.nextFloat()*0.7f); p.color=color; return; } }
    }
    public void update(float dt){
        for(int i=0;i<aliveCap;i++){ P p=pool[i]; if(p.life>0){ p.life-=dt; p.x+=p.vx*dt*20; p.y+=p.vy*dt*20; p.z+=p.vz*dt*20; } }
    }
    public P[] pool(){ return pool; }
}
