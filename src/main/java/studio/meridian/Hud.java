package studio.meridian;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import static studio.meridian.Paint.*;

public final class Hud {
    enum Item {
        SIGNATURE("Meridian",90,22,.03,.05), MOTION("Motion",80,27,.03,.84), SESSION("Session",86,27,.96,.05);
        final String name; final int w,h; final double x,y;
        Item(String name,int w,int h,double x,double y){this.name=name;this.w=w;this.h=h;this.x=x;this.y=y;}
        Studio.Placement pos(){return Studio.data.hud.computeIfAbsent(name,k->new Studio.Placement(x,y));}
    }
    static int left(Item i,int w){return (int)Math.round(i.pos().x*Math.max(0,w-i.w*i.pos().scale));}
    static int top(Item i,int h){return (int)Math.round(i.pos().y*Math.max(0,h-i.h*i.pos().scale));}
    static void draw(DrawContext g,Item i,int w,int h,boolean selected){
        var m=g.getMatrices();m.pushMatrix();m.translate(left(i,w),top(i,h));m.scale((float)i.pos().scale);
        if(selected)box(g,-1,-1,i.w+2,i.h+2,6,MINT);
        box(g,0,0,i.w,i.h,5,0xf21b222a);
        if(i==Item.SIGNATURE){
            box(g,7,7,8,8,3,MINT);label(g,"Meridian",21,6,PAPER);
        }else{
            label(g,i==Item.MOTION?"MOTION":"SESSION",7,3,MINT);
            label(g,i==Item.MOTION?"On foot":"Local studio",7,15,PAPER);
        }
        m.popMatrix();
    }
    public static void overlay(DrawContext g){
        var c=MinecraftClient.getInstance();
        if(c.player==null||c.options.hudHidden||c.currentScreen instanceof HudEditor)return;
        for(var i:Item.values())draw(g,i,g.getScaledWindowWidth(),g.getScaledWindowHeight(),false);
    }
}
