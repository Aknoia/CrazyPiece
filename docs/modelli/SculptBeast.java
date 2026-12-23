import com.google.gson.*;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.*;
import java.util.*;
import java.util.function.Consumer;
import javax.imageio.ImageIO;

/** THROWAWAY prototype behind docs/MODELLI.md, not part of the build. Args: output folder, textures/entity folder, pixels per unit. Can a recipe in code sculpt something as rich as a hand-made Blockbench model, and can it be judged without Minecraft? */
public class Sculpt {
    // ---------- shape. File space: x<0 = character's right, y up from the feet, front = -z. Same as Bedrock geometry.
    static class Cube { float x, y, z; int w, h, d; float puff; float[] pivot, rot = new float[3]; int u, v; String mat; boolean fixedUv; }
    static class Bone { String name; Bone parent; float[] pivot, rot = new float[3]; List<Cube> cubes = new ArrayList<>(); List<Bone> kids = new ArrayList<>(); float[] pose = new float[3]; }
    static class Model { Map<String, Bone> bones = new LinkedHashMap<>(); int tw = 64, th = 64; BufferedImage tex, glow; }

    static class Clay {
        final Model m = new Model(); Bone at; String mat = "fur"; float[] tilt; float puff; boolean mirror;
        Clay bone(String name, String parent, float x, float y, float z) {
            Bone b = new Bone(); b.name = name; b.pivot = new float[]{x, y, z}; b.parent = m.bones.get(parent);
            if (b.parent != null) b.parent.kids.add(b); m.bones.put(name, b); at = b; return this;
        }
        Clay on(String n) { at = m.bones.get(n); return this; }
        Clay rest(float x, float y, float z) { at.rot = new float[]{x, y, z}; return this; }
        Clay of(String material) { mat = material; return this; }
        /** Next box only. */
        Clay tilt(float x, float y, float z) { tilt = new float[]{x, y, z}; return this; }
        Clay puff(float p) { puff = p; return this; }
        /** By centre and whole size: tilts turn around the centre. */
        Clay box(float cx, float cy, float cz, int w, int h, int d) {
            Cube c = new Cube(); c.w = w; c.h = h; c.d = d; c.x = cx - w / 2f; c.y = cy - h / 2f; c.z = cz - d / 2f; c.puff = puff; c.mat = mat;
            c.pivot = new float[]{cx, cy, cz}; if (tilt != null) c.rot = tilt; tilt = null; puff = 0; at.cubes.add(c); return this;
        }
        Clay pair(float cx, float cy, float cz, int w, int h, int d) {
            float[] t = tilt; float p = puff; box(cx, cy, cz, w, h, d);
            if (t != null) tilt = new float[]{t[0], -t[1], -t[2]}; puff = p; return box(-cx, cy, cz, w, h, d);
        }
        /** A lock of hair, a tail, a tentacle: each piece hangs from the one before, so it can sway. */
        Clay strand(String name, String parent, float x, float y, float z, float[] rest, float[] bend, int[][] sizes) {
            String from = parent; float py = y;
            for (int i = 0; i < sizes.length; i++) {
                bone(name + "_" + i, from, x, py, z).rest(i == 0 ? rest[0] : bend[0], i == 0 ? rest[1] : bend[1], i == 0 ? rest[2] : bend[2]);
                int[] s = sizes[i]; box(x, py - s[1] / 2f, z, s[0], s[1], s[2]); py -= s[1] - 0.4f; from = name + "_" + i;
            }
            return this;
        }
    }

    // ---------- atlas
    static void pack(Model m) {
        List<Cube> all = cubes(m); all.sort((a, b) -> (b.h + b.d) - (a.h + a.d));
        for (int size = 32; ; size *= 2) {
            int x = 0, y = 0, row = 0; boolean ok = true;
            for (Cube c : all) {
                int w = 2 * (c.w + c.d) + 1, h = c.h + c.d + 1;
                if (x + w > size) { x = 0; y += row; row = 0; }
                if (w > size || y + h > size) { ok = false; break; }
                c.u = x; c.v = y; x += w; row = Math.max(row, h);
            }
            if (ok) { m.tw = m.th = size; return; }
        }
    }
    static List<Cube> cubes(Model m) { List<Cube> l = new ArrayList<>(); m.bones.values().forEach(b -> l.addAll(b.cubes)); return l; }

    // ---------- math (row-major 3x4), vanilla model space: x same, y = 24 - y (down), same rotations, order Z Y X
    static float[] id() { return new float[]{1,0,0,0, 0,1,0,0, 0,0,1,0}; }
    static float[] mul(float[] a, float[] b) { float[] r = new float[12]; for (int i = 0; i < 3; i++) for (int j = 0; j < 4; j++) { r[i*4+j] = a[i*4]*b[j] + a[i*4+1]*b[4+j] + a[i*4+2]*b[8+j] + (j == 3 ? a[i*4+3] : 0); } return r; }
    static float[] move(float x, float y, float z) { return new float[]{1,0,0,x, 0,1,0,y, 0,0,1,z}; }
    static float[] turn(float x, float y, float z) {
        double a = Math.toRadians(x), b = Math.toRadians(y), c = Math.toRadians(z); float ca=(float)Math.cos(a), sa=(float)Math.sin(a), cb=(float)Math.cos(b), sb=(float)Math.sin(b), cc=(float)Math.cos(c), sc=(float)Math.sin(c);
        return mul(new float[]{cc,-sc,0,0, sc,cc,0,0, 0,0,1,0}, mul(new float[]{cb,0,sb,0, 0,1,0,0, -sb,0,cb,0}, new float[]{1,0,0,0, 0,ca,-sa,0, 0,sa,ca,0}));
    }
    static float[] at(float[] m, float x, float y, float z) { return new float[]{m[0]*x+m[1]*y+m[2]*z+m[3], m[4]*x+m[5]*y+m[6]*z+m[7], m[8]*x+m[9]*y+m[10]*z+m[11]}; }

    record Placed(Cube c, float[] m) {}
    static BufferedImage framed(List<Model> l,int w,int h,float yaw,float pitch,float topOnly){ float x0=1e9f,x1=-1e9f,y0=1e9f,y1=-1e9f; for(Model m:l)for(Placed p:place(m,true))for(float[][] f:faces(p.c))for(int i=0;i<4;i++){float[] a=at(p.m,f[i][0],f[i][1],f[i][2]);x0=Math.min(x0,a[0]);x1=Math.max(x1,a[0]);y0=Math.min(y0,a[1]);y1=Math.max(y1,a[1]);} float H=(y1-y0)*topOnly; return photo(l,w,h,yaw,pitch,0,y0+H/2,Math.min(h/H/1.15f,topOnly<1?99:w/(x1-x0)/1.1f)); }
    static List<Placed> place(Model m, boolean posed) { List<Placed> out = new ArrayList<>(); for (Bone b : m.bones.values()) if (b.parent == null) place(b, id(), 0, 24, 0, posed, out); return out; }
    static void place(Bone b, float[] from, float px, float py, float pz, boolean posed, List<Placed> out) {
        float[] m = mul(from, move(b.pivot[0] - px, py - b.pivot[1], b.pivot[2] - pz));
        m = mul(m, turn(b.rot[0] + (posed ? b.pose[0] : 0), b.rot[1] + (posed ? b.pose[1] : 0), b.rot[2] + (posed ? b.pose[2] : 0)));
        for (Cube c : b.cubes) {
            float[] p = c.pivot == null ? b.pivot : c.pivot;
            float[] cm = mul(mul(m, move(p[0] - b.pivot[0], b.pivot[1] - p[1], p[2] - b.pivot[2])), turn(c.rot[0], c.rot[1], c.rot[2]));
            out.add(new Placed(c, mul(cm, move(-p[0], p[1], -p[2]))));   // then a cube corner is (x, -y, z)
        }
        for (Bone k : b.kids) place(k, m, b.pivot[0], b.pivot[1], b.pivot[2], posed, out);
    }
    /** The six faces exactly like net.minecraft...ModelPart.Cube: corners in order (u2,v1)(u1,v1)(u1,v2)(u2,v2). */
    static float[][][] faces(Cube c) {
        float g = c.puff, x = c.x - g, X = c.x + c.w + g, y = -(c.y + c.h) - g, Y = -c.y + g, z = c.z - g, Z = c.z + c.d + g;
        float[] v7={x,y,z}, v0={X,y,z}, v1={X,Y,z}, v2={x,Y,z}, v3={x,y,Z}, v4={X,y,Z}, v5={X,Y,Z}, v6={x,Y,Z};
        float a=c.u, b=a+c.d, e=b+c.w, f=e+c.w, h=e+c.d, i=h+c.w, t=c.v, s=t+c.d, r=s+c.h;
        return new float[][][]{{v4,v3,v7,v0,{b,t,e,s},{0,-1,0}}, {v1,v2,v6,v5,{e,s,f,t},{0,1,0}}, {v7,v3,v6,v2,{a,s,b,r},{-1,0,0}}, {v0,v7,v2,v1,{b,s,e,r},{0,0,-1}}, {v4,v0,v1,v5,{e,s,h,r},{1,0,0}}, {v3,v4,v5,v6,{h,s,i,r},{0,0,1}}};
    }

    // ---------- paint: every texel knows where it is on the body, so the pattern runs across cubes
    interface Material { int color(float x, float y, float z, float[] n, float edge, Random r); }
    static float hash(int x, int y, int z, int k) { int h = x*374761393 + y*668265263 + z*1274126177 + k*974711; h = (h ^ (h >>> 13)) * 1274126177; h ^= h >>> 16; return (h & 0xFFFF) / 65535f; }
    static float noise(float x, float y, float z) { int X=(int)Math.floor(x),Y=(int)Math.floor(y),Z=(int)Math.floor(z); float fx=x-X,fy=y-Y,fz=z-Z,s=0; for(int i=0;i<8;i++){int a=i&1,b=i>>1&1,c=i>>2; s+=hash(X+a,Y+b,Z+c,9)*(a==1?fx:1-fx)*(b==1?fy:1-fy)*(c==1?fz:1-fz);} return s; }
    static int mix(int a, int b, float t) { t=Math.max(0,Math.min(1,t)); int r=0; for(int s=0;s<24;s+=8) r|=Math.round((a>>s&255)*(1-t)+(b>>s&255)*t)<<s; return r; }
    static int shade(int c, float k) { int r=0; for(int s=0;s<24;s+=8) r|=Math.max(0,Math.min(255,Math.round((c>>s&255)*k)))<<s; return r; }
    /** Broken dark rings with a brown heart, by the nearest scattered seed. */
    static int rosettes(float x, float y, float z, int base, float cell) {
        float qx=x/cell, qy=y/cell, qz=z/cell, best=9; float[] to=new float[3]; int bx=0,by=0,bz=0;
        for(int i=-1;i<=1;i++)for(int j=-1;j<=1;j++)for(int k=-1;k<=1;k++){int X=(int)Math.floor(qx)+i,Y=(int)Math.floor(qy)+j,Z=(int)Math.floor(qz)+k; float a=qx-X-.2f-.6f*hash(X,Y,Z,1),b=qy-Y-.2f-.6f*hash(X,Y,Z,2),c=qz-Z-.2f-.6f*hash(X,Y,Z,3),d=(float)Math.sqrt(a*a+b*b+c*c); if(d<best){best=d;to=new float[]{a,b,c};bx=X;by=Y;bz=Z;}}
        float gap=(float)Math.sin(Math.atan2(to[1],to[0]+to[2])*1.5+hash(bx,by,bz,4)*6.28);
        if(best<.2f) return mix(base,0xB97F26,.55f); if(best<.42f&&gap>-.55f) return 0x1B1511; return base;
    }
    static final int GOLD=0xE6B544, GOLD2=0xC8922E, WHITE=0xFBF8EC, CREAM=0xEBDDB4, CREAM2=0xCDB886, INK=0x1B1511;
    static int gold(float x,float y,float z){ return mix(GOLD,GOLD2,noise(x*.6f,y*.4f,z*.6f)*.9f-.15f); }
    static int white(float x,float y,float z){ return mix(WHITE,0xDCD3B8,noise(x*1.6f,y*.7f,z*1.6f)*.75f); }
    static int cream(float x,float y,float z){ return mix(CREAM,CREAM2,noise(x*.8f,y*.8f,z*.8f)*.7f); }
    static final float HY=1.4f, HZ=.7f;
    /** Broken rings on the plane of the face they are painted on, so no face is left bare. */
    static int coat(float x,float y,float z,float[] n,float cell){
        float ax=Math.abs(n[0]),ay=Math.abs(n[1]),az=Math.abs(n[2]); int k=ax>ay&&ax>az?1:ay>az?2:3; float a=(k==1?z:x)/cell+k*.37f, b=(k==2?z:y)/cell*.88f; int base=gold(x,y,z);
        float best=9,da=0,db=0; int ia=0,ib=0; for(int i=-1;i<=1;i++)for(int j=-1;j<=1;j++){ int A=(int)Math.floor(a)+i,B=(int)Math.floor(b)+j; float p=a-A-.3f-.4f*hash(A,B,k,1),q=b-B-.3f-.4f*hash(A,B,k,2),d=(float)Math.sqrt(p*p+q*q); if(d<best){best=d;da=p;db=q;ia=A;ib=B;} }
        float gap=(float)Math.cos(Math.atan2(db,da)-hash(ia,ib,k,4)*6.28f); if(cell<2) return best<.27f+.12f*hash(ia,ib,k,7)?INK:base; if(best<.19f) return mix(base,0xB97F26,.65f); return best<.42f&&gap<.6f?INK:base;
    }
    static int cloth(float x,float y,float z){ return mix(0x23222C,0x121118,noise(x*.9f+y*.5f,y*.45f,z*.9f)*1.1f); }
    /** Black symmetrical flames that climb from the brows, as on Lucci's forehead. */
    static boolean flames(float x,float y,float z){ y-=HY; int c=(int)(Math.abs(x)*2); return c==0&&y>30.1f || c==2&&y>29f || c==3&&y>29.7f&&y<30.5f || c==5&&y>29.9f; }
    static int chest(float x,float y,float z,float[] n){
        float side=Math.abs(x)-(5.4f-Math.max(0,18-y)*.35f)+(noise(x*2,y*1.3f,3)-.5f)*1.6f; boolean front=n[2]<-.35f||n[1]>.5f&&z<-2.2f||n[1]<-.5f&&z<-1.5f;
        if(!front||side>0) return front||Math.abs(n[0])>.6f&&z<-2.6f+noise(x,y*1.5f,z)?white(x,y,z):coat(x,y,z,n,2.7f);
        float ragged=20.6f+Math.abs(x)*.28f+(noise(x*1.7f,1,1)-.5f)*2.6f; if(y>ragged) return white(x,y,z);
        return cream(x,y,z);
    }
    static final Map<String, Material> MATERIALS = new HashMap<>();
    static {
        MATERIALS.put("torso", (x,y,z,n,e,r) -> chest(x,y,z,n));
        MATERIALS.put("abs", (x,y,z,n,e,r) -> e==0?0xB49C68:cream(x,y,z));
        MATERIALS.put("back", (x,y,z,n,e,r) -> coat(x,y,z,n,2.7f));
        MATERIALS.put("suit", (x,y,z,n,e,r) -> cloth(x,y,z));
        MATERIALS.put("suitfront", (x,y,z,n,e,r) -> { float open=(y-18.6f)*1.05f; if(n[2]<-.35f||n[1]>.5f&&z<-2) { if(Math.abs(x)<open) return white(x,y,z); if(Math.abs(x)<open+.6f) return 0x3A3846; if(Math.abs(x)<.4f&&Math.floorMod((int)y,2)==0) return 0x4A4858; } return cloth(x,y,z); });
        MATERIALS.put("cuff", (x,y,z,n,e,r) -> mix(0x6B6A72,0x4E4D56,noise(x,y*1.4f,z)));
        MATERIALS.put("tie", (x,y,z,n,e,r) -> mix(0xF2F2F8,0xC4C6D6,noise(x*2,y,z)));
        MATERIALS.put("arm", (x,y,z,n,e,r) -> { float s=Math.signum(x), in=-n[0]*s; float line=(noise(x*2,y*1.4f,z*2)-.5f)*1.8f;
            if(in>.6f||n[2]<-.5f&&Math.abs(x)<8.1f+line) return y<11||hash(Math.round(x),Math.round(y*1.5f),Math.round(z*1.5f),6)<.93f?white(x,y,z):INK; return coat(x,y,z,n,y<11.8f?1.6f:2.5f); });
        MATERIALS.put("shoulder", (x,y,z,n,e,r) -> { float A=Math.abs(y-22.5f), B=Math.abs(z-.1f), m=Math.max(A,B); if(n[0]*Math.signum(x)>.6f&&m<2.9f) return m<2.2f&&(m>1.7f||Math.abs(A-B)<.3f)?0x2E1C44:gold(x,y,z);
            return n[2]<-.5f&&Math.abs(x)<8.2f+(noise(x*2,y*1.4f,1)-.5f)*2?white(x,y,z):coat(x,y,z,n,2.5f); });
        MATERIALS.put("hand", (x,y,z,n,e,r) -> -n[0]*Math.signum(x)>.5f||n[1]<-.5f?cream(x,y,z):hash(Math.round(x),Math.round(y*1.2f),Math.round(z*1.2f),5)>.84f?INK:gold(x,y,z));
        MATERIALS.put("paw", (x,y,z,n,e,r) -> y>2.2f?(hash(Math.round(x*1.2f),Math.round(y*1.2f),Math.round(z*1.2f),5)>.74f?INK:gold(x,y,z)):cream(x,y,z));
        MATERIALS.put("tail", (x,y,z,n,e,r) -> hash(Math.round(x*.9f),Math.round(y*.75f),Math.round(z*.75f),5)>.68f?INK:gold(x,y,z));
        MATERIALS.put("tip", (x,y,z,n,e,r) -> mix(0x1A1720,0x2C2834,noise(x*2,y,z)));
        MATERIALS.put("face", (x,y,z,n,e,r) -> flames(x,y,z)&&(n[2]<-.4f||n[1]>.4f)?INK:Math.abs(n[0])>.6f&&z>-3.4f&&hash(Math.round(x),Math.round(y*1.1f),Math.round(z*1.1f),6)>.72f?INK:gold(x,y,z));
        MATERIALS.put("brow", (x,y,z,n,e,r) -> n[1]<-.5f?INK:flames(x,y,z)?INK:gold(x,y,z));
        MATERIALS.put("gold", (x,y,z,n,e,r) -> gold(x,y,z));
        MATERIALS.put("neck", (x,y,z,n,e,r) -> n[2]<-.4f||Math.abs(n[0])>.6f&&z<-2?white(x,y,z):coat(x,y,z,n,1.8f));
        MATERIALS.put("white", (x,y,z,n,e,r) -> white(x,y,z));
        MATERIALS.put("cream", (x,y,z,n,e,r) -> cream(x,y,z));
        MATERIALS.put("hair", (x,y,z,n,e,r) -> mix(0x0E0C13,0x35313F,(float)Math.pow(noise(x*1.7f,y*1.7f,z*1.7f),3)*2.2f));
        MATERIALS.put("claw", (x,y,z,n,e,r) -> mix(0x5A5866,0x2C2A34,noise(x*2,y*1.2f,z*2)));
        MATERIALS.put("tooth", (x,y,z,n,e,r) -> mix(0xFFFFFF,0xDAD6CC,noise(x*3,y*2,z*3)));
        MATERIALS.put("ink", (x,y,z,n,e,r) -> INK);
        MATERIALS.put("nose", (x,y,z,n,e,r) -> n[1]>.5f?0x5B4526:0x33271D);
        MATERIALS.put("mouth", (x,y,z,n,e,r) -> 0x5E1E22);
        MATERIALS.put("eye", (x,y,z,n,e,r) -> 0xF4F7FA);
        MATERIALS.put("iris", (x,y,z,n,e,r) -> 0x5FA3CF);
    }
    static float[] norm(float[] v) { float l=(float)Math.sqrt(v[0]*v[0]+v[1]*v[1]+v[2]*v[2]); return new float[]{v[0]/l,v[1]/l,v[2]/l}; }
    static float[] dir(float[] m, float[] n) { return norm(new float[]{m[0]*n[0]+m[1]*n[1]+m[2]*n[2], m[4]*n[0]+m[5]*n[1]+m[6]*n[2], m[8]*n[0]+m[9]*n[1]+m[10]*n[2]}); }
    static void paint(Model m, int density) {
        m.tex = new BufferedImage(m.tw*density, m.th*density, BufferedImage.TYPE_INT_ARGB); m.glow = new BufferedImage(m.tw*density, m.th*density, BufferedImage.TYPE_INT_ARGB);
        List<Placed> all = place(m, false); float[][] inv = new float[all.size()][]; for (int i=0;i<inv.length;i++) inv[i]=invert(all.get(i).m);
        float[][] rays = new float[20][]; for (int i=0;i<20;i++){ double y=1-2*(i+.5)/20, f=Math.sqrt(1-y*y), a=i*2.39996; rays[i]=new float[]{(float)(Math.cos(a)*f),(float)y,(float)(Math.sin(a)*f)}; }
        all.parallelStream().forEach(p -> { Random r = new Random(p.c.u*31L+p.c.v); Material mat = MATERIALS.get(p.c.mat);
            for (float[][] f : faces(p.c)) { float u0=Math.min(f[4][0],f[4][2]),u1=Math.max(f[4][0],f[4][2]),v0=Math.min(f[4][1],f[4][3]),v1=Math.max(f[4][1],f[4][3]); float[] n=dir(p.m,f[5]);
                int W=Math.round((u1-u0)*density),H=Math.round((v1-v0)*density);
                for(int i=0;i<W;i++)for(int j=0;j<H;j++){ float s=(i+.5f)/W,t=(j+.5f)/H; float su=f[4][2]>f[4][0]?s:1-s, sv=f[4][3]>f[4][1]?t:1-t; float[] q=new float[3]; for(int k=0;k<3;k++) q[k]=(f[1][k]*(1-su)+f[0][k]*su)*(1-sv)+(f[2][k]*(1-su)+f[3][k]*su)*sv;
                    float[] w=at(p.m,q[0],q[1],q[2]); float edge=Math.min(Math.min(i,W-1-i),Math.min(j,H-1-j));
                    int c=mat.color(w[0],24-w[1],w[2],n,edge,r); int hit=0,cast=0;
                    for(float[] ray:rays){ float dn=ray[0]*n[0]+ray[1]*n[1]+ray[2]*n[2]; if(dn<.15f)continue; cast++; if(blocked(all,inv,p,w,n,ray,3.2f))hit++; }
                    boolean lit=p.c.mat.equals("eye"); float k=lit?1:(1-.5f*hit/Math.max(1,cast))*(n[1]>.5f?.86f:1)*(edge==0&&W>4&&H>4?1.07f:1)*(.965f+r.nextFloat()*.07f);
                    int X=Math.round(u0*density)+i,Y=Math.round(v0*density)+j; m.tex.setRGB(X,Y,0xFF000000|shade(c,k)); if(lit) m.glow.setRGB(X,Y,0xFF000000|c);
                } } });
    }
    static float[] invert(float[] m) { float[] r=new float[12]; for(int i=0;i<3;i++){for(int j=0;j<3;j++) r[i*4+j]=m[j*4+i]; r[i*4+3]=-(m[i]*m[3]+m[4+i]*m[7]+m[8+i]*m[11]);} return r; }
    static boolean blocked(List<Placed> all, float[][] inv, Placed self, float[] w, float[] n, float[] ray, float far) {
        for(int i=0;i<inv.length;i++){ Placed p=all.get(i); if(p==self)continue; float[] o=at(inv[i],w[0]+n[0]*.05f,w[1]+n[1]*.05f,w[2]+n[2]*.05f), d=new float[3]; for(int k=0;k<3;k++) d[k]=inv[i][k*4]*ray[0]+inv[i][k*4+1]*ray[1]+inv[i][k*4+2]*ray[2];
            Cube c=p.c; float g=c.puff; float[] lo={c.x-g,-(c.y+c.h)-g,c.z-g},hi={c.x+c.w+g,-c.y+g,c.z+c.d+g}; float a=0,b=far; for(int k=0;k<3&&a<=b;k++){ if(Math.abs(d[k])<1e-6){ if(o[k]<lo[k]||o[k]>hi[k]) b=-1; continue; } float t0=(lo[k]-o[k])/d[k],t1=(hi[k]-o[k])/d[k]; a=Math.max(a,Math.min(t0,t1)); b=Math.min(b,Math.max(t0,t1)); } if(a<=b) return true; }
        return false;
    }

    // ---------- photo: plain z-buffer with the two entity lights of Minecraft
    static BufferedImage photo(List<Model> models, int w, int h, float yaw, float pitch, float cx, float cy, float zoom) {
        int S=2,W=w*S,H=h*S; float[] depth=new float[W*H]; Arrays.fill(depth,1e9f); int[] px=new int[W*H]; for(int i=0;i<px.length;i++) px[i]=mix(0x59636F,0x2B3038,(float)(i/W)/H);
        float[] view=mul(turn(pitch,0,0),turn(0,yaw,0)); float[] l0=norm(new float[]{.2f,-1,-.7f}),l1=norm(new float[]{-.2f,-1,.7f});
        for(Model m:models) for(Placed p:place(m,true)) for(float[][] f:faces(p.c)){ float[] n=dir(p.m,f[5]); float light=Math.min(1,.4f+.6f*(Math.max(0,n[0]*l0[0]+n[1]*l0[1]+n[2]*l0[2])+Math.max(0,n[0]*l1[0]+n[1]*l1[1]+n[2]*l1[2])));
            float[][] q=new float[4][]; for(int i=0;i<4;i++){ float[] a=at(p.m,f[i][0],f[i][1],f[i][2]); a=at(view,a[0],a[1]-cy,a[2]); q[i]=new float[]{W/2f+(a[0]-cx)*zoom*S,H/2f+a[1]*zoom*S,a[2]}; }
            float ux=q[0][0]-q[1][0],uy=q[0][1]-q[1][1],vx=q[2][0]-q[1][0],vy=q[2][1]-q[1][1],det=ux*vy-uy*vx; if(Math.abs(det)<1e-4)continue;
            int x0=W,x1=0,y0=H,y1=0; for(float[] a:q){x0=Math.min(x0,(int)a[0]);x1=Math.max(x1,(int)a[0]+1);y0=Math.min(y0,(int)a[1]);y1=Math.max(y1,(int)a[1]+1);} x0=Math.max(0,x0);y0=Math.max(0,y0);x1=Math.min(W-1,x1);y1=Math.min(H-1,y1);
            for(int y=y0;y<=y1;y++)for(int x=x0;x<=x1;x++){ float dx=x+.5f-q[1][0],dy=y+.5f-q[1][1],s=(dx*vy-dy*vx)/det,t=(ux*dy-uy*dx)/det; if(s<0||s>1||t<0||t>1)continue; float z=q[1][2]+s*(q[0][2]-q[1][2])+t*(q[2][2]-q[1][2]); int i=y*W+x; if(z>=depth[i])continue;
                float u=f[4][0]+s*(f[4][2]-f[4][0]),v=f[4][1]+t*(f[4][3]-f[4][1]); int tx=Math.floorMod((int)Math.floor(u/m.tw*m.tex.getWidth()),m.tex.getWidth()),ty=Math.floorMod((int)Math.floor(v/m.th*m.tex.getHeight()),m.tex.getHeight()); int c=m.tex.getRGB(tx,ty); if((c>>>24)<26)continue; boolean g=m.glow!=null&&(m.glow.getRGB(tx,ty)>>>24)>0; depth[i]=z; px[i]=shade(c,g?1:light); } }
        BufferedImage out=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB); for(int y=0;y<h;y++)for(int x=0;x<w;x++){int r=0;for(int s=0;s<24;s+=8){int k=0;for(int a=0;a<S;a++)for(int b=0;b<S;b++)k+=px[(y*S+a)*W+x*S+b]>>s&255; r|=k/(S*S)<<s;} out.setRGB(x,y,r);} return out;
    }

    // ---------- files
    static JsonArray arr(double... v){JsonArray a=new JsonArray();for(double d:v)a.add(Math.round(d*1000)/1000.0);return a;}
    static void save(Model m, String name, Path dir) throws Exception {
        JsonArray bones=new JsonArray(); for(Bone b:m.bones.values()){JsonObject o=new JsonObject();o.addProperty("name",b.name);if(b.parent!=null)o.addProperty("parent",b.parent.name);o.add("pivot",arr(b.pivot[0],b.pivot[1],b.pivot[2]));if(b.rot[0]!=0||b.rot[1]!=0||b.rot[2]!=0)o.add("rotation",arr(b.rot[0],b.rot[1],b.rot[2]));
            JsonArray cs=new JsonArray();for(Cube c:b.cubes){JsonObject k=new JsonObject();k.add("origin",arr(c.x,c.y,c.z));k.add("size",arr(c.w,c.h,c.d));if(c.puff!=0)k.addProperty("inflate",c.puff);if(c.rot[0]!=0||c.rot[1]!=0||c.rot[2]!=0){k.add("pivot",arr(c.pivot[0],c.pivot[1],c.pivot[2]));k.add("rotation",arr(c.rot[0],c.rot[1],c.rot[2]));}k.add("uv",arr(c.u,c.v));cs.add(k);}if(cs.size()>0)o.add("cubes",cs);bones.add(o);}
        JsonObject d=new JsonObject();d.addProperty("identifier","geometry."+name);d.addProperty("texture_width",m.tw);d.addProperty("texture_height",m.th);JsonObject g=new JsonObject();g.add("description",d);g.add("bones",bones);JsonArray gs=new JsonArray();gs.add(g);JsonObject root=new JsonObject();root.addProperty("format_version","1.12.0");root.add("minecraft:geometry",gs);
        Files.writeString(dir.resolve(name+".geo.json"),new GsonBuilder().setPrettyPrinting().create().toJson(root)); ImageIO.write(m.tex,"png",dir.resolve(name+".png").toFile()); ImageIO.write(m.glow,"png",dir.resolve(name+"_glow.png").toFile());
    }
    static float[] f3(JsonElement e){if(e==null)return new float[3];JsonArray a=e.getAsJsonArray();return new float[]{a.get(0).getAsFloat(),a.get(1).getAsFloat(),a.get(2).getAsFloat()};}
    static Model load(String json, BufferedImage tex){ JsonObject g=JsonParser.parseString(json).getAsJsonObject().getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject(),d=g.getAsJsonObject("description"); Clay c=new Clay(); Model m=c.m;m.tw=d.get("texture_width").getAsInt();m.th=d.get("texture_height").getAsInt();m.tex=tex; int skipped=0;
        for(JsonElement e:g.getAsJsonArray("bones")){JsonObject o=e.getAsJsonObject();float[] p=f3(o.get("pivot"));c.bone(o.get("name").getAsString(),o.has("parent")?o.get("parent").getAsString():null,p[0],p[1],p[2]);c.at.rot=f3(o.get("rotation")); if(o.has("cubes"))for(JsonElement k:o.getAsJsonArray("cubes")){JsonObject q=k.getAsJsonObject();if(!q.get("uv").isJsonArray()){skipped++;continue;}Cube u=new Cube();float[] a=f3(q.get("origin")),s=f3(q.get("size"));u.x=a[0];u.y=a[1];u.z=a[2];u.w=Math.round(s[0]);u.h=Math.round(s[1]);u.d=Math.round(s[2]);u.puff=q.has("inflate")?q.get("inflate").getAsFloat():0;u.rot=f3(q.get("rotation"));u.pivot=q.has("pivot")?f3(q.get("pivot")):null;u.u=q.getAsJsonArray("uv").get(0).getAsInt();u.v=q.getAsJsonArray("uv").get(1).getAsInt();c.at.cubes.add(u);}}
        if(skipped>0)System.out.println("skipped per-face-uv cubes: "+skipped); return m; }

    // ---------- the recipe: Lucci's hybrid as drawn at Enies Lobby. Bones named like the player's parts follow the player's own animation.
    static Clay curls(Clay c, Random r, float x, float y, float z, float dx, float dy, float dz, int n, int size) {
        for (int i = 0; i < n; i++) c.tilt(r.nextFloat()*70-35, r.nextFloat()*70-35, r.nextFloat()*70-35).box(x+(r.nextFloat()*2-1)*dx, y+(r.nextFloat()*2-1)*dy, z+(r.nextFloat()*2-1)*dz, size, size, size-(i%2));
        return c;
    }
    static Model leopard(boolean suit) {
        Clay c=new Clay(); Random r=new Random(7);
        // Head: small, sunk between the shoulders and pushed forward.
        c.bone("head",null,0,24,0);
        c.of("face").box(0,28.6f,-1.8f,7,6,6).tilt(-12,0,0).puff(-.05f).box(0,30.9f,-3f,6,2,4).tilt(20,0,0).box(0,28.3f,-5.1f,2,4,2);           // skull, forehead, nose bridge
        c.of("nose").tilt(12,0,0).box(0,27.2f,-6.1f,4,1,2).puff(-.15f).box(0,26.5f,-6.5f,2,1,1);
        c.of("ink").tilt(0,0,10).puff(-.05f).pair(-2.1f,28.7f,-4.5f,3,1,1).of("eye").tilt(0,0,10).puff(-.14f).pair(-2.15f,28.65f,-4.75f,2,1,1).of("iris").puff(-.2f).pair(-1.85f,28.6f,-4.95f,1,1,1);
        c.of("brow").tilt(8,0,17).pair(-2.2f,29.6f,-4.7f,4,1,2);
        c.of("white").tilt(0,12,0).pair(-1.75f,26f,-5.1f,3,2,3).box(0,25.9f,-4.7f,2,2,3).tilt(0,26,10).pair(-3.4f,26.4f,-2.6f,2,4,4);                      // broad white muzzle and jowls
        c.of("mouth").puff(-.05f).box(0,24.7f,-4.6f,5,1,3).of("tooth").puff(-.1f).box(0,24.75f,-5.4f,4,1,3).puff(-.1f).pair(-1.8f,24.5f,-6.1f,1,1,1);
        for(int s=-1;s<=1;s+=2){ c.bone("ear_"+(s<0?"right":"left"),"head",s*3.4f,30.6f,-1).rest(0,s*-20,s*48); c.of("gold").box(s*3.4f,31.8f,-1,2,3,1).of("white").puff(-.25f).box(s*3.4f,31.7f,-1.4f,2,2,1).of("ink").puff(-.2f).box(s*3.4f,33.2f,-1,2,1,1); }
        c.bone("jaw","head",0,25,-1.5f).rest(5,0,0).of("white").box(0,23.4f,-3.9f,5,2,4).box(0,22.9f,-5.9f,4,2,1);                                // wide flat chin
        c.of("ink").tilt(0,0,-14).puff(-.15f).pair(-2f,23.1f,-6.25f,1,2,1).puff(-.15f).pair(-1.2f,22.2f,-6.25f,2,1,1).puff(-.1f).pair(-2.35f,24f,-5.9f,1,1,1);   // the two hooks of the goatee
        c.on("head").of("hair").box(0,31.6f,.6f,7,2,5).box(0,28.6f,2.4f,8,6,3);
        curls(c,r,0,32.3f,.2f,3,.5f,2,8,3); for(int s=-1;s<=1;s+=2) curls(c,r,s*4,29.3f,1.6f,.6f,2,1.1f,5,3);
        String from="head"; float[] w={3.6f,4.3f,3.8f,2.6f}; for(int i=0;i<4;i++){ float y=28-i*3.1f; c.bone("mane_"+i,from,0,y+1.5f,4).of("hair").box(0,y,4.7f+i*.45f,(int)(w[i]*1.7f),4,2); curls(c,r,0,y,5.1f+i*.45f,w[i],1.1f,.8f,i<3?8:6,i<3?3:2); from="mane_"+i; }
        for(int s=-1;s<=1;s+=2){ String at="head"; for(int i=0;i<3;i++){ float y=27.6f-i*1.9f; c.bone("side_"+(s<0?"right_":"left_")+i,at,s*4.4f,y+1,1.4f).of("hair"); curls(c,r,s*(4.5f+i*.5f),y,1.6f+i*.3f,.5f,.5f,.7f,3,i<2?3:2); at="side_"+(s<0?"right_":"left_")+i; } }

        for(Bone b:c.m.bones.values()){ if(!b.name.equals("head")){ b.pivot[1]+=HY; b.pivot[2]-=HZ; } for(Cube k:b.cubes){ k.y+=HY; k.z-=HZ; k.pivot[1]+=HY; k.pivot[2]-=HZ; } }

        // Trunk: a wedge, shoulders three times the waist.
        String front=suit?"suitfront":"torso", back=suit?"suit":"back";
        c.bone("body",null,0,24,0);
        c.of(front).box(0,21.8f,.1f,13,6,7).box(0,17.6f,0,9,4,5).box(0,14.4f,0,6,5,4);
        c.of(front).tilt(0,0,-24).pair(-4.9f,18.4f,.3f,3,7,5);                                                                                   // lats, wide at the top
        c.of(front).tilt(-7,7,-3).pair(-3.1f,21.4f,-3.5f,6,5,2);                                                                                  // pectorals
        c.of(back).tilt(0,0,-20).pair(-4.2f,25f,.8f,7,3,6).tilt(14,0,0).box(0,22.8f,3.2f,11,7,3).tilt(-10,0,0).box(0,17.8f,2.3f,7,6,2);              // traps, hunched back
        c.of("neck").tilt(16,0,0).box(0,25,-.4f,7,4,5);
        c.of("white").tilt(-10,0,10).puff(-.1f).pair(-2.4f,22.9f,-3.9f,3,3,1).tilt(-12,0,0).puff(-.1f).box(0,22f,-4.3f,3,3,1).tilt(-8,0,26).puff(-.15f).pair(-4.6f,23.6f,-3.4f,2,3,1);   // ruff
        if(suit){ c.of("tie").tilt(-8,0,0).box(0,19.6f,-4.9f,2,1,1).tilt(-4,0,0).puff(-.1f).box(0,17.9f,-4.2f,2,3,1).tilt(0,0,-18).puff(-.2f).box(4,21.8f,-4.7f,2,1,1);
            c.of("suit").tilt(0,0,-40).pair(-3.6f,21.6f,-4.6f,2,6,1); }
        else for(int i=0;i<3;i++) c.of("abs").tilt(0,0,2).puff(-.1f).pair(-1.4f+i*.1f,18f-i*1.85f,-2.55f+i*.25f,3,2,1);
        c.of("suit").box(0,12.5f,0,7,2,5);

        for(int s=-1;s<=1;s+=2){ String side=s<0?"right":"left"; float x=s*8.7f;
            // Long heavy arms: the fists hang by the knees.
            c.bone(side+"_arm",null,s*5,22,0);
            c.of(suit?"suit":"shoulder").tilt(0,0,s*10).box(x,22.6f,.1f,5,6,6).of(suit?"suit":"arm").tilt(0,0,s*32).puff(-.1f).box(x-s*.6f,24.9f,.2f,4,3,5);
            c.tilt(0,0,s*-6).box(x+s*.5f,18.4f,.1f,4,5,5).tilt(0,s*8,0).box(x+s*.3f,18.8f,-1.6f,3,4,2);
            if(suit) c.of("cuff").puff(.35f).box(x+s*.7f,16f,-.1f,5,2,5).tilt(0,0,s*5).puff(.1f).box(x+s*.7f,14.6f,-.1f,5,1,5);
            c.of("arm").tilt(-8,0,0).box(x+s*.7f,13.6f,-.3f,5,6,5).tilt(-8,0,s*-7).box(x+s*1.9f,14.4f,-.2f,2,5,4).tilt(-8,0,0).puff(-.1f).box(x+s*.6f,10.4f,-.8f,4,3,4);
            c.of("hand").box(x+s*.6f,8.2f,-1.1f,3,3,5);
            for(int i=0;i<4;i++){ float z=-3f+i*1.25f; c.of("hand").tilt(0,0,s*10).box(x+s*.9f,6.2f,z,1,3,1).puff(.12f).box(x+s*1.1f,7f,z,1,1,1).of("claw").tilt(0,0,s*26).puff(-.15f).box(x+s*.35f,4.4f,z,1,2,1); }
            c.of("hand").tilt(-28,0,s*-12).box(x-s*.9f,7.6f,-3.2f,1,3,1).of("claw").tilt(-20,0,0).puff(-.15f).box(x-s*.6f,5.9f,-3.7f,1,2,1);

            c.bone(side+"_item",side+"_arm",x+s*.6f,7.6f,-1.1f);   // where the fist closes on a held item
            // Narrow hips, full thighs, tight shins, bare paws.
            c.bone(side+"_leg",null,s*1.9f,12,0); float l=s*2.7f;
            c.of("suit").tilt(-12,0,s*-8).box(l,9.4f,-.6f,4,7,5).tilt(-4,0,s*-4).puff(-.1f).box(l+s*.35f,6.2f,-.7f,4,4,4).tilt(9,0,0).puff(-.25f).box(l+s*.4f,4.5f,.1f,4,4,4);
            c.of("paw").box(l+s*.4f,2.3f,.4f,3,2,3).box(l+s*.5f,1.1f,-1.3f,4,2,5).tilt(12,0,0).box(l+s*.5f,2.1f,-1.6f,3,1,4);
            for(int i=-1;i<=1;i++) c.of("paw").tilt(0,i*-8*1f,0).box(l+s*.5f+i*1.5f,.95f,-4.1f,1,2,2).of("claw").tilt(24,0,0).puff(-.12f).box(l+s*.5f+i*1.55f,.8f,-5.3f,1,1,2);
        }
        c.of("tail").strand("tail","body",0,13.2f,2,new float[]{58,0,0},new float[]{-3,0,0},new int[][]{{2,5,2},{2,5,2},{2,5,2},{2,4,2},{2,4,2},{2,3,2},{2,3,2}});
        for(int i=5;i<7;i++){ Cube k=c.m.bones.get("tail_"+i).cubes.get(0); k.mat="tip"; k.puff=.2f; c.m.bones.get("tail_"+i).rot=new float[]{28,0,0}; } c.m.bones.get("tail_4").rot=new float[]{24,0,0}; c.m.bones.get("tail_3").rot=new float[]{18,0,0};
        return c.m;
    }
    static void pose(Model m, String b, float x, float y, float z){ if(m.bones.containsKey(b)) m.bones.get(b).pose=new float[]{x,y,z}; }
    static BufferedImage sheet(List<BufferedImage> shots,int cols,String title){int w=shots.get(0).getWidth(),h=shots.get(0).getHeight(),rows=(shots.size()+cols-1)/cols;BufferedImage o=new BufferedImage(w*cols,h*rows+22,BufferedImage.TYPE_INT_RGB);Graphics2D g=o.createGraphics();g.setFont(new Font("SansSerif",Font.PLAIN,14));g.setColor(Color.WHITE);g.drawString(title,8,16);for(int i=0;i<shots.size();i++)g.drawImage(shots.get(i),i%cols*w,22+i/cols*h,null);g.dispose();return o;}
    // ---------- Lucci as a whole leopard: no hair, no goatee, still in his black trousers
    static final int MILK=0xF6F3EA;
    static int milk(float x,float y,float z){ return mix(MILK,0xD2CBBB,noise(x*1.3f,y*.8f,z*1.3f)*.7f); }
    static int spots(float x,float y,float z,float[] n,float cell,boolean solid){
        float ax=Math.abs(n[0]),ay=Math.abs(n[1]),az=Math.abs(n[2]); int k=ax>ay&&ax>az?1:ay>az?2:3; float a=(k==1?z:x)/cell+k*.37f+(x<0?.5f:0), b=(k==2?z:y)/cell; int base=gold(x,y,z);
        float best=9,da=0,db=0; int ia=0,ib=0; for(int i=-1;i<=1;i++)for(int j=-1;j<=1;j++){ int A=(int)Math.floor(a)+i,B=(int)Math.floor(b)+j; float off=Math.floorMod(B,2)*.5f, p=a-A-.35f-.3f*hash(A,B,k,1)-off+.25f,q=b-B-.35f-.3f*hash(A,B,k,2),D=(float)Math.sqrt(p*p+q*q); if(D<best){best=D;da=p;db=q;ia=A;ib=B;} }
        if(solid) return best<.2f+.1f*hash(ia,ib,k,7)?INK:base;
        if(hash(ia,ib,k,5)<.22f) return best<.17f?INK:base;
        double open=-1.57+(hash(ia,ib,k,4)-.5)*2.2; float gap=(float)Math.cos(Math.atan2(db,da)-open);
        return best>.18f&&best<.41f&&gap<.55f?INK:best<=.18f?mix(base,0xB97F26,.45f):base;
    }
    static int dots(float x,float y,float z,float[] n,float cell){ return spots(x,y,z,n,cell,true); }
    static float rag(float a,float b){ return (noise(a*1.5f,b*1.5f,4)-.5f)*2.4f; }
    static {
        MATERIALS.put("hide", (x,y,z,n,e,r) -> n[1]>.6f||y<11.4f+rag(z,x)-(z+6)*.05f||n[2]<-.6f&&y<16&&Math.abs(x)<3+rag(y,x)?milk(x,y,z):spots(x,y,z,n,3.9f,false));
        MATERIALS.put("upper", (x,y,z,n,e,r) -> -n[0]*Math.signum(x)>.5f||n[1]>.6f?milk(x,y,z):spots(x,y,z,n,3.8f,false));
        MATERIALS.put("fore", (x,y,z,n,e,r) -> -n[0]*Math.signum(x)>.5f||n[2]>.5f&&Math.abs(x)<5.4f+rag(y,z)||y<3.9f+rag(z,x)*.6f?milk(x,y,z):dots(x,y,z,n,1.9f));
        MATERIALS.put("mitt", (x,y,z,n,e,r) -> milk(x,y,z));
        MATERIALS.put("scalp", (x,y,z,n,e,r) -> y<13.9f+rag(z,x)*.4f&&Math.abs(n[0])>.4f||n[1]>.6f?milk(x,y,z):dots(x,y,z,n,1.75f));
        MATERIALS.put("nape", (x,y,z,n,e,r) -> n[1]>.5f||y<14+rag(z,x)*.6f?milk(x,y,z):spots(x,y,z,n,2.7f,false));
        MATERIALS.put("trousers", (x,y,z,n,e,r) -> mix(0x24242E,0x101016,noise(x*.8f+y*.7f,y*.5f,z*.9f)*1.15f));
        MATERIALS.put("hem", (x,y,z,n,e,r) -> mix(0x2F2F3B,0x1A1A22,noise(x,y,z)));
        MATERIALS.put("tongue", (x,y,z,n,e,r) -> mix(0xE0828A,0xC4606C,noise(x,y,z)));
        MATERIALS.put("snout", (x,y,z,n,e,r) -> n[1]<-.5f?0x7A6266:0x4A3A3E);
        MATERIALS.put("cat", (x,y,z,n,e,r) -> dots(x,y,z,n,1.8f));
    }
    static Model beast() {
        Clay c=new Clay();
        // Trunk: a wall of shoulders higher than the head, a lean belly, hips in cloth.
        c.bone("body",null,0,13.5f,8.6f);
        c.of("hide").box(0,14.6f,-6.2f,10,10,10).tilt(14,0,0).box(0,19.8f,-6.6f,9,4,7).tilt(-13,0,0).box(0,19.6f,-1.6f,8,4,8).puff(-.1f).box(0,21.6f,-4.4f,6,2,5);
        c.tilt(5,0,0).puff(-.2f).box(0,15f,2f,8,7,9).tilt(-14,0,0).puff(-.1f).box(0,11.4f,-9.6f,7,6,4);
        c.tilt(0,0,-14).pair(-4.5f,17.6f,-5.2f,3,8,8);
        c.bone("hips","body",0,14.5f,5);
        c.of("trousers").tilt(8,0,0).box(0,14.4f,8.6f,9,8,7).tilt(-22,0,0).puff(-.1f).box(0,14f,11.4f,7,7,3).of("hem").tilt(6,0,0).puff(.2f).box(0,14.5f,5.2f,8,7,1);
        // Neck and head hang forward, below the hump.
        c.bone("nape","body",0,16.5f,-10); c.of("nape").tilt(20,0,0).box(0,16.6f,-11.6f,8,8,6).tilt(8,0,0).puff(-.1f).box(0,17.4f,-9.8f,9,7,4);
        c.bone("head",null,0,17,-13);
        c.of("scalp").box(0,17.4f,-16.4f,8,6,7).tilt(10,0,0).puff(-.05f).box(0,20.3f,-15.8f,6,1,5).tilt(0,18,8).pair(-3.7f,16f,-15.8f,2,5,5);
        c.of("cat").tilt(24,0,0).box(0,17.6f,-20.6f,3,3,5);
        c.of("snout").tilt(10,0,0).puff(.05f).box(0,16.7f,-23.2f,3,1,1).puff(-.1f).box(0,15.9f,-23.4f,1,1,1);
        c.of("mitt").tilt(0,8,0).puff(.05f).pair(-1.4f,15.5f,-21.5f,3,2,4);
        c.of("ink").tilt(0,0,16).pair(-2.35f,18f,-19.6f,3,1,1).of("eye").tilt(0,0,16).puff(-.1f).pair(-2.3f,17.9f,-19.85f,2,1,1).of("ink").puff(-.3f).pair(-1.95f,17.85f,-20.2f,1,1,1);
        c.of("cat").tilt(6,0,22).pair(-2.3f,19.1f,-19.7f,4,1,2).of("ink").tilt(6,0,22).puff(-.2f).pair(-2.5f,18.7f,-20.3f,4,1,1);
        c.of("mouth").puff(-.05f).box(0,14.4f,-19.6f,5,1,5).of("tooth").puff(-.2f).pair(-1.7f,13.9f,-22.6f,1,2,1).puff(-.25f).box(0,14.4f,-22.9f,3,1,1);
        for(int k=0;k<3;k++) c.of("ink").tilt(0,14,-8+k*9).puff(-.4f).pair(-5.1f,15.6f+(1-k)*.5f,-21.6f+k*.3f,6,1,1);
        for(int s=-1;s<=1;s+=2){ c.bone("ear_"+(s<0?"right":"left"),"head",s*3.2f,20,-14.6f).rest(0,s*-24,s*34); c.of("cat").box(s*3.2f,21.2f,-14.6f,3,3,1).puff(-.15f).box(s*3.2f,22.8f,-14.6f,2,1,1).of("mitt").puff(-.2f).box(s*3.2f,21.2f,-15f,2,2,1); }
        c.bone("jaw","head",0,14.4f,-16.6f).rest(7,0,0); c.of("mitt").puff(-.1f).box(0,13.1f,-19.4f,5,2,5).puff(-.1f).box(0,13f,-21.8f,4,2,1).of("tongue").puff(-.1f).box(0,14f,-20f,3,1,4);
        c.of("tooth").puff(-.2f).pair(-1.5f,14.1f,-22f,1,2,1).puff(-.28f).box(0,13.9f,-22.2f,2,1,1);
        for(Bone b:c.m.bones.values()) if(!List.of("body","hips").contains(b.name)){ float g=b.name.equals("nape")?.6f:1.5f; if(!b.name.equals("nape")) b.pivot[1]-=g; for(Cube k:b.cubes){ k.y-=g; k.pivot[1]-=g; } }
        for(int s=-1;s<=1;s+=2){ String side=s<0?"right":"left"; float x=s*4.9f;
            c.bone(side+"_arm",null,s*4.4f,15.5f,-6.5f);
            c.of("upper").tilt(10,0,s*-4).box(x,14.4f,-6.2f,4,9,7).tilt(-14,0,0).puff(-.05f).box(x+s*.2f,9.6f,-5.6f,4,5,5);
            c.bone(side+"_arm_low",side+"_arm",x,8.6f,-5); c.of("fore").tilt(8,0,0).box(x+s*.2f,5.6f,-5.7f,4,7,4).tilt(8,0,0).puff(-.1f).box(x+s*.2f,7.4f,-4.4f,3,4,3);
            paw(c,side+"_arm_paw",side+"_arm_low",x+s*.2f,-7.4f,5); c.bone(side+"_item",side+"_arm",x+s*.2f,1.5f,-7.4f);
            float h=s*3.6f;
            c.bone(side+"_leg",null,h,13.5f,8.6f); c.of("trousers").tilt(-16,0,s*-3).box(h+s*.4f,11f,8.4f,4,8,7).tilt(-24,0,0).puff(-.05f).box(h+s*.3f,7.7f,6.9f,4,4,5);
            c.bone(side+"_leg_low",side+"_leg",h,7,7); c.of("trousers").tilt(38,0,0).box(h+s*.3f,5.9f,9f,3,6,4).of("hem").tilt(38,0,0).puff(.15f).box(h+s*.3f,4.2f,10.5f,3,1,4);
            c.of("mitt").tilt(-8,0,0).puff(-.1f).box(h+s*.3f,2.7f,10.2f,3,4,3);
            paw(c,side+"_leg_paw",side+"_leg_low",h+s*.3f,7.8f,4);
        }
        float[][] bend={{78,0,0},{-14,0,0},{-14,0,0},{-8,0,0},{10,0,0},{26,0,0},{32,0,0},{30,0,0}};
        c.of("tail").strand("tail","hips",0,15.6f,11.6f,bend[0],bend[1],new int[][]{{3,5,3},{2,5,2},{2,5,2},{2,5,2},{2,4,2},{2,4,2},{2,3,2},{2,3,2}});
        for(int i=0;i<8;i++){ Bone b=c.m.bones.get("tail_"+i); b.rot=bend[i]; }
        return c.m;
    }
    static void paw(Clay c,String name,String parent,float x,float z,int w){
        c.bone(name,parent,x,2,z+2); c.of("mitt").box(x,1.4f,z+.6f,w,3,4);
        for(int i=0;i<4;i++){ float t=x+(i-1.5f)*w/4f*1.02f, f=z-1.9f-(i==1||i==2?.4f:0); c.of("mitt").puff(.04f).box(t,1.1f,f,1,2,2).of("claw").tilt(26,0,0).puff(-.2f).box(t,.6f,f-1.3f,1,1,2); }
    }
    static void sit(Model r,float jaw,float look){ pose(r,"jaw",jaw,0,0); pose(r,"head",-4,look,0); }
    static Model dark(Model m){ Model k=new Model(); k.bones=m.bones;k.tw=m.tw;k.th=m.th; k.tex=new BufferedImage(4,4,2); for(int i=0;i<16;i++)k.tex.setRGB(i%4,i/4,0xFF000000); return k; }
    public static void main(String[] a) throws Exception {
        Path out=Path.of(a[0]); int density=Integer.parseInt(a[2]); String name="leopard_beast";
        Model m=beast(); pack(m); paint(m,density); save(m,name,out);
        for(Cube k:cubes(m)) if(k.w<1||k.h<1||k.d<1||Math.min(k.w,Math.min(k.h,k.d))+2*k.puff<=0) System.out.println("EMPTY CUBE "+k.mat);
        float low=99; for(Placed p:place(m,true))for(float[][] f:faces(p.c))for(int i=0;i<4;i++) low=Math.min(low,24-at(p.m,f[i][0],f[i][1],f[i][2])[1]);
        System.out.println("cubes "+cubes(m).size()+", bones "+m.bones.size()+", texture "+m.tex.getWidth()+", lowest "+low);
        Model r=load(Files.readString(out.resolve(name+".geo.json")),ImageIO.read(out.resolve(name+".png").toFile())); r.glow=ImageIO.read(out.resolve(name+"_glow.png").toFile());
        List<Model> l=List.of(r); List<BufferedImage> s=new ArrayList<>(); int w=640,h=480; float z=13;
        s.add(photo(l,w,h,-38,10,0,12,z+1)); s.add(photo(l,w,h,90,3,5,12,11)); s.add(photo(l,w,h,0,4,0,12,18));
        s.add(photo(l,w,h,145,14,0,12,z)); sit(r,30,0); s.add(photo(l,w,h,-34,6,10.5f,9,30)); s.add(photo(l,w,h,0,4,0,9,30));
        sit(r,0,0); s.add(photo(List.of(dark(r)),w,h,90,3,5,12,11));
        ImageIO.write(sheet(s,3,"Neko Neko no Mi, modello leopardo: forma intera. Prova di scultura, non ancora nella mod."),"png",out.resolve("sheet.png").toFile());
    }
}
