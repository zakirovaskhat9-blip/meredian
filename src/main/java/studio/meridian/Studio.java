package studio.meridian;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.LoggerFactory;
import java.nio.file.*;
import java.util.*;

public final class Studio {
    public record Module(String name,String group,String description) {}
    public static final List<Module> MODULES=List.of(
        new Module("Afterglow","Scene","Soft light after sunset"), new Module("Cloud veil","Scene","Layers of atmosphere"),
        new Module("Night sky","Scene","A quieter night palette"), new Module("Bloom","Scene","Diffuse bright highlights"),
        new Module("Trails","Motion","Ribbons behind movement"), new Module("Ripples","Motion","Rings at your feet"),
        new Module("Particles","Motion","Ambient drifting motes"), new Module("Viewmodel","Camera","First-person framing"),
        new Module("Focus","Camera","A softer focal plane"), new Module("Vignette","Camera","Shade the outer frame"));
    public static class Options { public boolean enabled; public double strength=.65; public int style, key=-1, color=0xff87dcca; }
    public static class Placement {
        public double x,y,scale=1;
        public Placement(double x,double y){this.x=x;this.y=y;}
    }
    static class Data {
        Map<String,Options> modules=new LinkedHashMap<>();
        Map<String,Placement> hud=new LinkedHashMap<>();
    }
    static final Path FILE=FabricLoader.getInstance().getConfigDir().resolve("meridian.json");
    static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    static Data data=read();
    static long due;
    private static final Set<Integer> down=new HashSet<>();
    static Data read(){
        if(Files.exists(FILE)) try(var r=Files.newBufferedReader(FILE)){
            Data d=JSON.fromJson(r,Data.class);
            if(d!=null && d.modules!=null && d.hud!=null)return d;
        }catch(Exception e){LoggerFactory.getLogger("Meridian").warn("Cannot read configuration",e);}
        return new Data();
    }
    static Options options(Module m){return data.modules.computeIfAbsent(m.name(),k->new Options());}
    static void changed(){due=System.nanoTime()+250_000_000L;}
    public static void save(){
        if(due==0)return;
        try{
            Files.createDirectories(FILE.getParent());
            Path tmp=FILE.resolveSibling("meridian.json.tmp");
            Files.writeString(tmp,JSON.toJson(data));
            try{Files.move(tmp,FILE,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
            catch(AtomicMoveNotSupportedException e){Files.move(tmp,FILE,StandardCopyOption.REPLACE_EXISTING);}
            due=0;
        }catch(Exception e){due=System.nanoTime()+5_000_000_000L;LoggerFactory.getLogger("Meridian").warn("Cannot save configuration",e);}
    }
    public static void tick(MinecraftClient client){
        if(due!=0 && System.nanoTime()>=due)save();
        if(client.getWindow()==null)return;
        Set<Integer> now=new HashSet<>();
        for(Module m:MODULES){
            Options o=options(m);
            if(o.key>=32 && o.key<=GLFW.GLFW_KEY_LAST && InputUtil.isKeyPressed(client.getWindow(),o.key)){
                now.add(o.key);
                if(client.player!=null && client.currentScreen==null && !down.contains(o.key)){o.enabled=!o.enabled;changed();}
            }
        }
        int open=GLFW.GLFW_KEY_RIGHT_SHIFT;
        if(InputUtil.isKeyPressed(client.getWindow(),open)){
            now.add(open);
            if(client.currentScreen==null && client.player!=null && !down.contains(open))client.setScreen(new Desk());
        }
        down.clear();down.addAll(now);
    }
}
