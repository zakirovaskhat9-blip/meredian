package studio.meridian;

import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.*;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.util.*;
import static studio.meridian.Paint.*;

final class Desk extends Screen {
    static final int W=404,H=252,LIST=104,TOP=57,BOTTOM=228,CARD=286;
    static final List<String> GROUPS=List.of("All modules","Scene","Motion","Camera");
    static final String[] STYLES={"Soft","Balanced","Vivid"};
    static final int[] COLORS={0xff87dcca,0xff85baff,0xffb59cf3,0xffed9fc1,0xffffba85,0xffe6da92};
    record Region(int x,int y,int w,int h,Runnable action){
        boolean has(double mx,double my){return mx>=x&&my>=y&&mx<x+w&&my<y+h;}
    }
    final List<Region> regions=new ArrayList<>();
    final Map<String,Double> motions=new HashMap<>();
    String group=GROUPS.getFirst(),query="";
    Studio.Module expanded,binding,slider;
    boolean searching,closing,dropdown;
    double zoom,ox,oy,mx,my,scroll,target,limit,open,dt,press;
    String pressed="";
    long last=System.nanoTime();
    Desk(){super(Text.literal("Meridian Studio"));}
    @Override public boolean shouldPause(){return false;}
    @Override public void close(){closing=true;searching=false;binding=null;}
    @Override public void removed(){Studio.save();}
    double animate(String id,double goal){double value=step(motions.getOrDefault(id,0d),goal,16,dt);motions.put(id,value);return value;}
    void area(int x,int y,int w,int h,Runnable action){regions.add(new Region(x,y,w,h,action));}
    void listArea(int x,int y,int w,int h,Runnable action){
        int a=Math.max(y,TOP),b=Math.min(y+h,BOTTOM);
        if(b>a)area(x,a,w,b-a,action);
    }
    boolean over(int x,int y,int w,int h){return mx>=x&&my>=y&&mx<x+w&&my<y+h;}
    void resetList(){scroll=target=0;expanded=binding=slider=null;dropdown=false;}
    @Override public void render(DrawContext g,int mouseX,int mouseY,float delta){
        long now=System.nanoTime();dt=Math.min(.1,(now-last)*1e-9);last=now;
        open=step(open,closing?0:1,15,dt);
        if(closing&&open<.015){client.setScreen(null);return;}
        zoom=Math.min((double)(width-4)/W,(double)(height-4)/H)*(.96+.04*open);
        zoom=Math.max(.001,Math.min(1.35,zoom));ox=(width-W*zoom)/2;oy=(height-H*zoom)/2+(1-open)*14;
        mx=(mouseX-ox)/zoom;my=(mouseY-oy)/zoom;
        regions.clear();press=step(press,0,9,dt);
        g.fillGradient(0,0,width,height,((int)(65*open)<<24)|0x101521,((int)(145*open)<<24)|0x101521);
        var mat=g.getMatrices();mat.pushMatrix();mat.translate((float)ox,(float)oy);mat.scale((float)zoom);
        for(int i=4;i>0;i--)box(g,-i,2-i,W+2*i,H+2*i,10+i,0x10000000);
        box(g,0,0,W,H,9,EDGE);box(g,1,1,W-2,H-2,8,PANEL);
        g.fill(94,8,95,H-8,EDGE);
        box(g,10,12,17,17,5,MINT);label(g,"M",14,16,0xff183c37);label(g,"Meridian",32,15,PAPER);
        label(g,"BROWSE",12,42,DIM);
        int ny=58;
        for(String name:GROUPS){
            boolean active=group.equals(name);double hover=animate("nav"+name,over(7,ny,80,22)?1:0);
            box(g,7,ny,80,22,5,blend(active?0xff304842:0xff202730,0xff35434a,hover));
            if(active)box(g,7,ny+6,2,10,1,MINT);
            label(g,name,14,ny+6,active?MINT:PAPER);
            area(7,ny,80,22,()->{group=name;resetList();});ny+=25;
        }
        box(g,7,219,80,23,5,TILE);label(g,"HUD editor  ›",13,226,MINT);
        area(7,219,80,23,()->client.setScreen(new HudEditor(this)));
        label(g,group.equals("All modules")?"Visual library":group,LIST,12,PAPER);
        box(g,LIST,30,CARD,19,5,searching?EDGE:TILE);
        String shown=query.length()>38?query.substring(query.length()-38):query;
        label(g,shown.isEmpty()&&!searching?"Search modules…":shown+(searching?"│":""),LIST+8,35,searching?PAPER:DIM);
        area(LIST,30,CARD,19,()->searching=true);
        scroll=step(scroll,target,18,dt);
        g.enableScissor(LIST,TOP,LIST+CARD+2,BOTTOM);
        int y=TOP-(int)Math.round(scroll),count=0;
        for(var m:Studio.MODULES){
            if(!(group.equals("All modules")||group.equals(m.group()))||!m.name().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT)))continue;
            count++;
            double reveal=animate("expand"+m.name(),expanded==m?1:0);
            int extra=(int)Math.round(reveal*(100+(expanded==m&&dropdown?39:0)));
            if(y+37+extra>TOP&&y<BOTTOM)card(g,m,y,extra);
            y+=42+extra;
        }
        if(count==0)label(g,"No matching modules",LIST+10,TOP+12,DIM);
        g.disableScissor();
        limit=Math.max(0,y+(int)Math.round(scroll)-5-BOTTOM);target=Math.clamp(target,0,limit);
        if(limit>0){int track=BOTTOM-TOP;int thumb=Math.max(12,(int)(track*track/(track+limit)));
            box(g,395,TOP+(int)((track-thumb)*Math.min(scroll/limit,1)),2,thumb,1,EDGE);}
        label(g,count+" modules",LIST,236,DIM);label(g,"ESC   Close",335,236,DIM);
        mat.popMatrix();
    }
    void card(DrawContext g,Studio.Module m,int y,int extra){
        int x=LIST;
        var o=Studio.options(m);
        double hover=animate("hover"+m.name(),over(x,y,CARD,37)&&my>=TOP&&my<BOTTOM?1:0);
        double on=animate("on"+m.name(),o.enabled?1:0);
        box(g,x,y,CARD,37+extra,6,blend(TILE,0xff34434a,Math.min(1,hover*.7+(pressed.equals(m.name())?press*.3:0))));
        box(g,x+8,y+9,19,19,5,blend(EDGE,0xff34564e,on));label(g,m.group().substring(0,1),x+14,y+14,blend(DIM,MINT,on));
        label(g,m.name(),x+34,y+5,PAPER);label(g,m.description(),x+34,y+20,DIM);
        label(g,expanded==m?"−":"+",x+CARD-50,y+12,DIM);
        int sx=x+CARD-33;
        Controls.toggle(g,sx,y+12,on,o.color);
        Runnable fold=()->{expanded=expanded==m?null:m;dropdown=false;binding=null;pressed=m.name();press=1;};
        listArea(x,y,CARD-37,37,fold);
        listArea(x+CARD-37,y,37,37,()->{o.enabled=!o.enabled;pressed=m.name();press=1;Studio.changed();});
        if(extra<=0)return;
        int a=y+37;
        g.enableScissor(x,a,x+CARD,a+extra);
        g.fill(x+9,a,x+CARD-9,a+1,EDGE);
        label(g,"Intensity",x+10,a+8,DIM);
        Controls.slider(g,x+95,a+11,126,o.strength,o.color);
        label(g,Math.round(o.strength*100)+"%",x+236,a+7,PAPER);
        label(g,"Profile",x+10,a+31,DIM);box(g,x+93,a+26,141,19,4,EDGE);
        label(g,STYLES[Math.floorMod(o.style,3)]+"   ▾",x+100,a+31,PAPER);
        boolean editable=expanded==m;
        if(editable&&extra>=18)listArea(x+89,a+2,138,20,()->{slider=m;changeStrength(mx);});
        if(editable&&extra>=45)listArea(x+93,a+26,141,19,()->dropdown=!dropdown);
        int shift=editable&&dropdown?39:0;
        if(shift>0)for(int j=0;j<3;j++){
            final int idx=j;int line=a+46+j*13;
            label(g,STYLES[j],x+100,line,o.style==j?MINT:DIM);
            if(line+12<=a+extra)listArea(x+93,line,141,13,()->{o.style=idx;dropdown=false;Studio.changed();});
        }
        int cy=a+53+shift;label(g,"Accent",x+10,cy+2,DIM);
        for(int j=0;j<COLORS.length;j++){
            int color=COLORS[j],cx=x+94+j*21;
            Controls.swatch(g,cx,cy,color,o.color==color);
            if(editable&&cy+14<=a+extra)listArea(cx-2,cy-2,18,18,()->{o.color=color;Studio.changed();});
        }
        int ky=a+77+shift;label(g,"Keybind",x+10,ky+2,DIM);
        String key=o.key<0?"Unbound":net.minecraft.client.util.InputUtil.fromKeyCode(new KeyInput(o.key,0,0)).getLocalizedText().getString();
        label(g,binding==m?"Press key · Del clears":key,x+95,ky+2,MINT);
        if(editable&&ky+14<=a+extra)listArea(x+89,ky-3,175,21,()->binding=m);
        g.disableScissor();
    }
    void changeStrength(double localX){
        Studio.options(slider).strength=Math.round(Math.clamp((localX-LIST-95)/126,0,1)*100)/100d;Studio.changed();
    }
    @Override public boolean mouseClicked(Click e,boolean twice){
        if(closing||e.button()!=0||zoom<=0)return false;
        mx=(e.x()-ox)/zoom;my=(e.y()-oy)/zoom;searching=false;binding=null;
        for(int i=regions.size()-1;i>=0;i--){var r=regions.get(i);if(r.has(mx,my)){r.action.run();return true;}}
        return true;
    }
    @Override public boolean mouseDragged(Click e,double x,double y){if(slider==null)return false;changeStrength((e.x()-ox)/zoom);return true;}
    @Override public boolean mouseReleased(Click e){slider=null;return true;}
    @Override public boolean mouseScrolled(double x,double y,double h,double v){
        if(zoom>0&&(x-ox)/zoom>=LIST)target=Math.clamp(target-v*28,0,limit);return true;
    }
    @Override public boolean charTyped(CharInput e){
        if(searching&&query.length()<64&&e.isValidChar()){query+=e.asString();resetList();return true;}return false;
    }
    @Override public boolean keyPressed(KeyInput e){
        int key=e.key();
        if(binding!=null){
            if(key!=GLFW.GLFW_KEY_ESCAPE&&key!=GLFW.GLFW_KEY_RIGHT_SHIFT){Studio.options(binding).key=key==GLFW.GLFW_KEY_DELETE?-1:key;Studio.changed();}
            binding=null;return true;
        }
        if(searching){
            if(key==GLFW.GLFW_KEY_BACKSPACE&&!query.isEmpty()){query=query.substring(0,query.offsetByCodePoints(query.length(),-1));resetList();}
            if(key==GLFW.GLFW_KEY_ESCAPE||key==GLFW.GLFW_KEY_ENTER)searching=false;return true;
        }
        if(key==GLFW.GLFW_KEY_ESCAPE||key==GLFW.GLFW_KEY_RIGHT_SHIFT){close();return true;}
        if(key==GLFW.GLFW_KEY_F&&(e.modifiers()&GLFW.GLFW_MOD_CONTROL)!=0){searching=true;return true;}
        return false;
    }
}

