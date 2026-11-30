package dev.noxclient.gui;

import dev.noxclient.NoxClient;
import dev.noxclient.gui.ds.DS;
import dev.noxclient.module.competitor.*;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/**
 * Rebuilt competitor HUD overlay: world ESP + consolidated HUD only.
 * All first-party finder/auction/session panels from the old client are gone.
 */
public class NoxOverlay implements HudElement {
    private float hs = 1f;
    private static double lastTickNanos = -1, ema = 20f;

    public static void noteTick() {
        long now = System.nanoTime();
        if (lastTickNanos > 0) {
            double tps = 1e9 / (now - lastTickNanos);
            ema = Math.min(20, ema * .95 + tps * .05);
        }
        lastTickNanos = now;
    }

    /** HUD click hook retained for GuiEventListenerMixin; rebuilt HUD currently has no buttons. */
    public static boolean onHudClick(double x, double y) { return false; }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || NoxClient.INSTANCE == null) return;
        var cam = mc.gameRenderer.mainCamera();
        Matrix4f mat = cam.getViewRotationProjectionMatrix(new Matrix4f());
        Vec3 cp = cam.position();
        int w = mc.getWindow().getGuiScaledWidth(), h = mc.getWindow().getGuiScaledHeight();

        drawEntities(g, mc, cp, mat, w, h);
        drawMarks(g, cp, mat, w, h, ContainerESP.HITS);
        drawNamedMarks(g, mc, cp, mat, w, h, HuntScanner.HITS, HuntScanner.LABELS);
        drawNamedMarks(g, mc, cp, mat, w, h, SchematicBuilder.MARKS, SchematicBuilder.LABELS);
        drawChunkMarks(g, cp, mat, w, h);
        drawRemotePins(g, cp, mat, w, h);

        float fit = Math.min(1f, Math.min(w / 560f, h / 320f));
        hs = UICustom.hudScale * Math.max(fit, .5f);
        if (hs != 1f) { g.pose().pushMatrix(); g.pose().scale(hs, hs); }
        int sw = (int)(w / hs), sh = (int)(h / hs);
        drawHud(g, mc, sw, sh);
        drawMusic(g, mc, sw, sh);
        drawStaff(g, mc, sw, sh);
        drawRegionMap(g, mc, sw, sh);
        Toasts.render(g, mc.font, sw, 4);
        if (hs != 1f) g.pose().popMatrix();
    }


    /** MusicHud rendering: now-playing card/compact/borderless with karaoke-style
     *  synced lyrics (lrclib) and a progress bar, lyrics-mod style. */
    private void drawMusic(GuiGraphicsExtractor g, Minecraft mc, int w, int h) {
        if (!(NoxClient.INSTANCE.modules.get("MusicHud") instanceof dev.noxclient.module.competitor.MusicHud mus)
            || !mus.isEnabled()) return;
        if (!dev.noxclient.media.MediaService.active()) return;
        int x = mus.posX.intVal(), y = mus.posY.intVal();
        String artist = dev.noxclient.media.MediaService.artist();
        String title = dev.noxclient.media.MediaService.title();
        boolean playing = dev.noxclient.media.MediaService.playing();
        String style = mus.style.get();
        int accent = DS.accent();
        int textCol = playing ? 0xFFF0F0F8 : 0xFF9898A8;

        if ("Compact".equals(style)) {
            String line = (playing ? "\u266a " : "\u275a\u275a ") + artist + " - " + title;
            Gui.text(g, mc.font, line, x, y, textCol);
            if (mus.lyrics.on() && dev.noxclient.media.LyricsService.found()) {
                String cur = dev.noxclient.media.LyricsService.current();
                if (cur != null && !cur.isBlank()) Gui.text(g, mc.font, cur, x, y + 11, accent);
            }
            rep("music", x - 3, y - 3, 150, 24);
            return;
        }

        int cardW = 196;
        int linesH = mus.lyrics.on() ? (1 + mus.contextLines.intVal() * 2) * 11 : 0;
        int cardH = 30 + linesH + (mus.progress.on() ? 8 : 0);
        if ("Card".equals(style)) {
            Gui.card(g, x - 4, y - 4, cardW, cardH, 8, accent);
        }
        Gui.textBold(g, mc.font, title, x, y, textCol);
        Gui.text(g, mc.font, artist, x, y + 11, 0xFF9898B0);
        int ly = y + 24;
        if (mus.lyrics.on() && dev.noxclient.media.LyricsService.found()) {
            int ctx = mus.contextLines.intVal();
            if (ctx > 0) {
                String prev = dev.noxclient.media.LyricsService.prev();
                if (prev != null && !prev.isBlank()) { Gui.text(g, mc.font, prev, x, ly, 0xFF6A6A80); ly += 11; }
            }
            String cur = dev.noxclient.media.LyricsService.current();
            if (cur != null && !cur.isBlank()) { Gui.textBold(g, mc.font, cur, x, ly, accent); ly += 11; }
            if (ctx > 0) {
                String next = dev.noxclient.media.LyricsService.next();
                if (next != null && !next.isBlank()) { Gui.text(g, mc.font, next, x, ly, 0xFF6A6A80); ly += 11; }
                if (ctx > 1) ly += 11;
            }
        }
        if (mus.progress.on()) {
            double prog = dev.noxclient.media.MediaService.progress();
            Gui.fill(g, x, ly + 2, x + cardW - 12, ly + 4, 0xFF2A2A38);
            Gui.fill(g, x, ly + 2, x + (int)((cardW - 12) * prog), ly + 4, accent);
        }
        rep("music", x - 4, y - 4, cardW, cardH);
    }

    private void rep(String id, int x, int y, int w, int h) {
        HudLayout.report(id, (int)(x * hs), (int)(y * hs), (int)(w * hs), (int)(h * hs));
    }

    private void drawHud(GuiGraphicsExtractor g, Minecraft mc, int w, int h) {
        if (!(NoxClient.INSTANCE.modules.get("ClientHud") instanceof ClientHud hud) || !hud.isEnabled()) return;
        int y = 6;
        if (hud.watermark.on()) {
            Gui.textBold(g, mc.font, "NOX", 7, y, DS.accent());
            y += 11;
        }
        if (hud.fps.on()) { Gui.text(g, mc.font, mc.getFps() + " fps", 7, y, 0xFFE8E8F0); y += 10; }
        if (hud.ping.on() && mc.getConnection() != null) {
            var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) { Gui.text(g, mc.font, info.getLatency() + " ms", 7, y, 0xFFE8E8F0); y += 10; }
        }
        if (hud.tps.on()) { Gui.text(g, mc.font, String.format("%.1f tps", ema), 7, y, 0xFFE8E8F0); y += 10; }
        if (hud.coordinates.on() && !ClipPrivacy.coordsHidden()) {
            var p = mc.player.blockPosition();
            Gui.text(g, mc.font, p.getX() + " " + p.getY() + " " + p.getZ(), 7, y, 0xFFD0D0E0); y += 10;
        }
        if (hud.direction.on()) {
            Gui.text(g, mc.font, mc.player.getDirection().getName(), 7, y, 0xFFA0A0B8); y += 10;
        }
        rep("info", 4, 4, 80, y);
        if (NoxClient.INSTANCE.modules.get("ClipStudio") instanceof ClipStudio clip
                && clip.isEnabled() && clip.fakeBalance.on()) {
            int bx = w - 7, bw = Math.max(mc.font.width(clip.balanceText()) + 20, 96);
            Gui.roundBorder(g, bx - bw, y + 2, bw, 28, 7, 0x40FFFFFF, 0xB314141C);
            Gui.text(g, mc.font, clip.balanceLabel(), bx - bw + 10, y + 9, 0xFF9A9AB0);
            Gui.textBold(g, mc.font, clip.balanceText(), bx - bw + 10, y + 19, 0xFF7DFFB0);
            rep("clipstudio-balance", bx - bw, y + 2, bw, 28);
        }
        if (!hud.arrayList.on()) return;
        int ay = 8;
        var mods = new java.util.ArrayList<dev.noxclient.module.Module>();
        for (var m : NoxClient.INSTANCE.modules.all()) if (m.isEnabled() && !m.hideList()) mods.add(m);
        mods.sort((a,b)->Integer.compare(mc.font.width(b.name),mc.font.width(a.name)));
        for (var m : mods) {
            String s = m.name;
            int tw = mc.font.width(s);
            Gui.text(g, mc.font, s, w - tw - 7, ay, m.risky ? 0xFFFF8888 : DS.accent());
            ay += 10;
        }
        rep("arraylist", w - 90, 4, 88, Math.max(12, ay - 4));
    }

    private void drawEntities(GuiGraphicsExtractor g, Minecraft mc, Vec3 cp, Matrix4f mat, int w, int h) {
        if (!(NoxClient.INSTANCE.modules.get("PlayerWallhack") instanceof PlayerWallhack esp) || !esp.isEnabled()) return;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof Player) || e == mc.player) continue;
            if (mc.player.distanceToSqr(e) > esp.maxDist.get() * esp.maxDist.get()) continue;
            double[] b = projectBox(e.getBoundingBox(), cp, mat, w, h);
            if (b == null) continue;
            int x0=(int)b[0], y0=(int)b[1], x1=(int)b[2], y1=(int)b[3];
            int col=0xFFFF4040;
            if ("Glow".equals(esp.style.get())) Gui.fill(g,x0-1,y0-1,x1+1,y1+1,0x44FF4040);
            if (!"Outline".equals(esp.style.get())) Gui.fill(g,x0,y0,x1,y1,0x22FF4040);
            g.outline(x0,y0,Math.max(2,x1-x0),Math.max(3,y1-y0),col);
            if (esp.names.on() || esp.health.on()) {
                String label=(esp.names.on()?e.getName().getString():"");
                if (esp.health.on() && e instanceof LivingEntity le) label += (label.isEmpty()?"":" ") + (int)le.getHealth()+"hp";
                if (!label.isEmpty()) Gui.textCenter(g,mc.font,label,(x0+x1)/2,y0-10,0xFFFF6666);
            }
            if (esp.tracers.on()) line(g,w/2,h-20,(x0+x1)/2,y1,col);
        }
    }

    private void drawMarks(GuiGraphicsExtractor g, Vec3 cp, Matrix4f mat, int w, int h,
                           java.util.Map<net.minecraft.core.BlockPos,Integer> marks) {
        if (marks.isEmpty()) return;
        for (var en : marks.entrySet()) {
            double[] p = project(Vec3.atCenterOf(en.getKey()), cp, mat, w, h);
            if (p == null || p[2] > 220) continue;
            int s=(int)Math.max(3,Math.min(12,150/p[2]));
            int x=(int)p[0], y=(int)p[1], col=en.getValue();
            Gui.fill(g,x-s,y-1,x+s+1,y+1,col);
            Gui.fill(g,x-1,y-s,x+1,y+s+1,col);
        }
    }

    private void drawNamedMarks(GuiGraphicsExtractor g, Minecraft mc, Vec3 cp, Matrix4f mat, int w, int h,
                                java.util.Map<net.minecraft.core.BlockPos,Integer> marks,
                                java.util.Map<net.minecraft.core.BlockPos,String> labels) {
        if (marks.isEmpty()) return;
        for (var en : marks.entrySet()) {
            double[] p = project(Vec3.atCenterOf(en.getKey()), cp, mat, w, h);
            if (p == null || p[2] > 260) continue;
            int s=(int)Math.max(3,Math.min(11,130/p[2]));
            int x=(int)p[0], y=(int)p[1], col=en.getValue();
            Gui.fill(g,x-s,y-1,x+s+1,y+1,col);
            Gui.fill(g,x-1,y-s,x+1,y+s+1,col);
            String label = labels.get(en.getKey());
            if (label != null && p[2] < 140) Gui.textCenter(g, mc.font, label, x, y-s-11, col | 0xFF000000);
        }
    }

    private void drawChunkMarks(GuiGraphicsExtractor g, Vec3 cp, Matrix4f mat, int w, int h) {
        if (!(NoxClient.INSTANCE.modules.get("GrowthChunkScan") instanceof GrowthChunkScan scan) || !scan.isEnabled()) return;
        for (var en : GrowthChunkScan.SCORES.entrySet()) {
            var c=en.getKey();
            double[] p=project(new Vec3(c.getMiddleBlockX(),80,c.getMiddleBlockZ()),cp,mat,w,h);
            if (p==null) continue;
            int x=(int)p[0],y=(int)p[1];
            Gui.fill(g,x-5,y-5,x+5,y+5,0x66FFAA00);
            g.outline(x-5,y-5,10,10,0xFFFFAA00);
        }
    }

    private void drawRemotePins(GuiGraphicsExtractor g, Vec3 cp, Matrix4f mat, int w, int h) {
        if (!(NoxClient.INSTANCE.modules.get("RemotePresenceRadar") instanceof RemotePresenceRadar r) || !r.isEnabled()) return;
        for (var pin : dev.noxclient.util.SimSignals.pins().values()) {
            double[] p=project(new Vec3(pin.x,pin.y,pin.z),cp,mat,w,h);
            if (p==null) continue;
            int x=(int)p[0],y=(int)p[1];
            Gui.fill(g,x-3,y-3,x+3,y+3,0x99FF5555);
            Gui.textCenter(g,Minecraft.getInstance().font,pin.label,x,y-13,0xFFFF7777);
        }
    }

    private void drawStaff(GuiGraphicsExtractor g, Minecraft mc, int w, int h) {
        if (!(NoxClient.INSTANCE.modules.get("StaffWatch") instanceof StaffWatch sw) || !sw.isEnabled() || StaffWatch.STAFF.isEmpty()) return;
        int rows=Math.min(sw.maxRows(),StaffWatch.STAFF.size());
        int pw=150, ph=rows*11+18, x=w-pw-6, y=42;
        Gui.card(g,x,y,pw,ph,8,0xFFFF6666,1f);
        Gui.textBold(g,mc.font,"Staff online",x+8,y+5,0xFFFF7777);
        int yy=y+17,i=0;
        for (var e:StaffWatch.STAFF.entrySet()) {
            if (i++>=rows) break;
            Gui.text(g,mc.font,e.getKey()+"  "+e.getValue(),x+8,yy,0xFFE8E8F0); yy+=11;
        }
        rep("staff",x,y,pw,ph);
    }

    private void drawRegionMap(GuiGraphicsExtractor g, Minecraft mc, int w, int h) {
        if (!(NoxClient.INSTANCE.modules.get("DonutRegionMap") instanceof DonutRegionMap rm) || !rm.isEnabled()) return;
        float sc=rm.scale.floatVal();
        int cell=(int)(18*sc), rows=4, cols=6, pw=cols*cell+14, ph=rows*cell+(rm.legend.on()?28:14);
        int x=w-pw-8,y=h-ph-8;
        int alpha=(int)(rm.opacity.get()*2.55)<<24;
        Gui.card(g,x,y,pw,ph,8,DS.accent(),1f);
        String[] names={"EU-C","EU-W","NA-E","NA-W","AS","OC"};
        for(int cy=0;cy<rows;cy++)for(int cx=0;cx<cols;cx++){
            int xx=x+7+cx*cell, yy=y+7+cy*cell;
            int col=(alpha & 0xFF000000)|(cx%2==0?0x3040C0FF:0x304080FF);
            Gui.fill(g,xx,yy,xx+cell-1,yy+cell-1,col);
            if(rm.gridLines.on()) g.outline(xx,yy,cell-1,cell-1,0x66FFFFFF);
            if(rm.cellNumbers.on()) Gui.textCenter(g,mc.font,names[cx%names.length],xx+cell/2,yy+cell/2-4,0xFFE8E8F0);
        }
        if(rm.coordinates.on() && mc.player!=null && !ClipPrivacy.coordsHidden())
            Gui.text(g,mc.font,mc.player.blockPosition().getX()+" "+mc.player.blockPosition().getZ(),x+8,y+ph-11,0xFFB0B0C0);
        rep("regionmap",x,y,pw,ph);
    }

    private static final int[][] BOX_EDGES={{0,1},{2,3},{4,5},{6,7},{0,2},{1,3},{4,6},{5,7},{0,4},{1,5},{2,6},{3,7}};
    private final Vector4f[] boxClip={new Vector4f(),new Vector4f(),new Vector4f(),new Vector4f(),new Vector4f(),new Vector4f(),new Vector4f(),new Vector4f()};
    private final boolean[] boxVis=new boolean[8];
    private double[] projectBox(AABB bb, Vec3 cp, Matrix4f mat, int w, int h) {
        double minX=Double.MAX_VALUE,minY=Double.MAX_VALUE,maxX=-Double.MAX_VALUE,maxY=-Double.MAX_VALUE,depth=0; boolean any=false;
        for(int i=0;i<8;i++){
            double cx=(i&1)==0?bb.minX:bb.maxX,cy=(i&2)==0?bb.minY:bb.maxY,cz=(i&4)==0?bb.minZ:bb.maxZ;
            Vector4f v=boxClip[i].set((float)(cx-cp.x),(float)(cy-cp.y),(float)(cz-cp.z),1f).mul(mat);
            boxVis[i]=v.w>.01f;
        }
        for(int[] e:BOX_EDGES){
            for(int i:e)if(boxVis[i]){
                double[] p=projectClip(boxClip[i],w,h);
                minX=Math.min(minX,p[0]);maxX=Math.max(maxX,p[0]);minY=Math.min(minY,p[1]);maxY=Math.max(maxY,p[1]);depth=Math.max(depth,p[2]);any=true;
            }
            if(boxVis[e[0]]==boxVis[e[1]])continue;
            Vector4f a=boxClip[e[0]],b=boxClip[e[1]]; float t=(.01f-a.w)/(b.w-a.w);
            float cx=a.x+(b.x-a.x)*t,cy=a.y+(b.y-a.y)*t,cw=.01f;
            double sx=(cx/cw*.5+.5)*w,sy=(.5-cy/cw*.5)*h;
            minX=Math.min(minX,sx);maxX=Math.max(maxX,sx);minY=Math.min(minY,sy);maxY=Math.max(maxY,sy);any=true;
        }
        return any?new double[]{minX,minY,maxX,maxY,depth}:null;
    }
    private double[] projectClip(Vector4f v,int w,int h){
        float nx=v.x/v.w,ny=v.y/v.w;
        return new double[]{(nx*.5f+.5f)*w,(.5f-ny*.5f)*h,v.w};
    }
    private double[] project(Vec3 pos,Vec3 cp,Matrix4f mat,int w,int h){
        Vector4f v=new Vector4f((float)(pos.x-cp.x),(float)(pos.y-cp.y),(float)(pos.z-cp.z),1f).mul(mat);
        if(v.w<=.01f)return null;
        return projectClip(v,w,h);
    }
    private void line(GuiGraphicsExtractor g,int x0,int y0,int x1,int y1,int col){
        int dx=Math.abs(x1-x0),dy=Math.abs(y1-y0),sx=x0<x1?1:-1,sy=y0<y1?1:-1,err=dx-dy;
        while(true){
            Gui.fill(g,x0,y0,x0+1,y0+1,col);
            if(x0==x1&&y0==y1)break;
            int e2=2*err;if(e2>-dy){err-=dy;x0+=sx;}if(e2<dx){err+=dx;y0+=sy;}
        }
    }
}
