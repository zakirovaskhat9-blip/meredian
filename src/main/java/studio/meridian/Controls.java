package studio.meridian;

import net.minecraft.client.gui.DrawContext;
import static studio.meridian.Paint.*;

/** Stateless painters shared by settings. Input regions are registered by the containing screen. */
final class Controls {
    private Controls() {}

    static void toggle(DrawContext g,int x,int y,double progress,int accent){
        box(g,x,y,23,13,6,blend(0xff48525f,accent,progress));
        box(g,x+2+(int)Math.round(10*progress),y+2,9,9,4,blend(PAPER,0xff193830,progress));
    }
    static void slider(DrawContext g,int x,int y,int width,double value,int accent){
        int filled=(int)Math.round(width*Math.clamp(value,0,1));
        box(g,x,y,width,3,1,EDGE);
        box(g,x,y,filled,3,1,accent);
        box(g,x+filled-3,y-3,7,9,3,PAPER);
    }
    static void swatch(DrawContext g,int x,int y,int color,boolean selected){
        if(selected)box(g,x-2,y-2,18,18,5,PAPER);
        box(g,x,y,14,14,4,color);
    }
}
