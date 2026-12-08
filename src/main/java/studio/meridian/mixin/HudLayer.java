package studio.meridian.mixin;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import studio.meridian.Hud;
@Mixin(InGameHud.class)
abstract class HudLayer {
    @Inject(method={"render","method_1753"},at=@At("TAIL"),remap=false)
    private void meridianHud(DrawContext g, RenderTickCounter clock, CallbackInfo ci){Hud.overlay(g);}
}
