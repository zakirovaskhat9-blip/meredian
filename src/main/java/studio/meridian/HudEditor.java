package studio.meridian;

import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import static studio.meridian.Paint.*;

final class HudEditor extends Screen {
    final Desk parent;
    Hud.Item selected,drag;
    double dx,dy;
    int guideX=-1,guideY=-1;
    HudEditor(Desk parent){super(Text.literal("HUD editor"));this.parent=parent;}
    public boolean shouldPause(){return false;}
    @Override public void close(){Studio.save();client.setScreen(parent);}
    int barY(){return Math.max(0,height-25);}
    @Override public void render(DrawContext g,int mx,int my,float delta){
        g.fill(0,0,width,height,0x56141924);
        if(guideX>=0)g.fill(guideX,0,guideX+1,height,0xab87dcca);
        if(guideY>=0)g.fill(0,guideY,width,guideY+1,0xab87dcca);
        for(var i:Hud.Item.values())Hud.draw(g,i,width,height,i==selected);
        box(g,3,barY(),Math.min(width-6,304),22,5,PANEL);
        label(g,"‹ Back",10,barY()+7,MINT);label(g,"Reset",51,barY()+7,PAPER);
        if(width>170)label(g,selected==null?"Drag a widget  ·  Scroll to scale":selected.name+"   "+Math.round(selected.pos().scale*100)+"%   ·   Scroll to scale",98,barY()+7,DIM);
    }
    Hud.Item hit(double x,double y){
        var all=Hud.Item.values();
        for(int n=all.length-1;n>=0;n--){
            var i=all[n];int l=Hud.left(i,width),t=Hud.top(i,height);
            if(x>=l&&y>=t&&x<l+i.w*i.pos().scale&&y<t+i.h*i.pos().scale)return i;
        }
        return null;
    }
    @Override public boolean mouseClicked(Click e,boolean twice){
        if(e.button()!=0)return false;
        if(e.y()>=barY()&&e.x()<88){
            if(e.x()<47)close();else{Studio.data.hud.clear();selected=null;Studio.changed();}
            return true;
        }
        selected=drag=hit(e.x(),e.y());
        if(drag!=null){dx=e.x()-Hud.left(drag,width);dy=e.y()-Hud.top(drag,height);}
        return true;
    }
    private record Snap(double origin,int guide){}
    private Snap snap(double value,double size,int limit){
        double[] targets={0,(limit-size)/2,limit-size};
        int[] guides={0,limit/2,limit-1};
        for(int n=0;n<3;n++)if(Math.abs(value-targets[n])<=5)return new Snap(targets[n],guides[n]);
        return new Snap(value,-1);
    }
    @Override public boolean mouseDragged(Click e,double ax,double ay){
        if(drag==null)return false;
        var p=drag.pos();
        Snap x=snap(e.x()-dx,drag.w*p.scale,width),y=snap(e.y()-dy,drag.h*p.scale,height);
        p.x=Math.clamp(x.origin/Math.max(1,width-drag.w*p.scale),0,1);
        p.y=Math.clamp(y.origin/Math.max(1,height-drag.h*p.scale),0,1);
        guideX=x.guide;guideY=y.guide;Studio.changed();return true;
    }
    @Override public boolean mouseReleased(Click e){drag=null;guideX=guideY=-1;Studio.save();return true;}
    @Override public boolean mouseScrolled(double x,double y,double horizontal,double vertical){
        var i=hit(x,y);if(i==null)return false;
        selected=i;i.pos().scale=Math.clamp(i.pos().scale+vertical*.1,.5,Math.min(2.5,Math.max(.5,Math.min((double)width/i.w,(double)height/i.h))));
        Studio.changed();return true;
    }
    @Override public boolean keyPressed(KeyInput e){if(e.key()==256){close();return true;}return super.keyPressed(e);}
}
