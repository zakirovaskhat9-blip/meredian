package studio.meridian;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.*;
import net.minecraft.util.Identifier;
import java.util.LinkedHashMap;

final class Paint {
    static final int PAPER=0xffe6eeef, DIM=0xffa4b0ba, MINT=0xff87dcca, PANEL=0xf51b222b, TILE=0xff28313b, EDGE=0xff39444f;
    static final Style FONT=Style.EMPTY.withFont(new StyleSpriteSource.Font(Identifier.of("meridian","ui")));
    static final LinkedHashMap<String,Text> labels=new LinkedHashMap<>();
    static void label(DrawContext g,String s,int x,int y,int c){
        if(labels.size()>512)labels.clear();
        g.drawText(MinecraftClient.getInstance().textRenderer,labels.computeIfAbsent(s,k->Text.literal(k).setStyle(FONT)),x,y,c,false);
    }
    static void box(DrawContext g,int x,int y,int w,int h,int r,int c){
        if(w<=0||h<=0)return;
        r=Math.min(r,Math.min(w,h)/2);
        g.fill(x,y+r,x+w,y+h-r,c);
        for(int i=0;i<r;i++){
            int inset=(int)Math.round(r-Math.sqrt(r*r-Math.pow(r-i-.5,2)));
            g.fill(x+inset,y+i,x+w-inset,y+i+1,c);
            g.fill(x+inset,y+h-i-1,x+w-inset,y+h-i,c);
        }
    }
    static int blend(int a,int b,double t){
        int result=0xff000000;
        for(int s:new int[]{0,8,16})result|=(int)Math.round(((a>>>s)&255)*(1-t)+((b>>>s)&255)*t)<<s;
        return result;
    }
    static double step(double a,double b,double rate,double dt){return b+(a-b)*Math.exp(-rate*dt);}
}
