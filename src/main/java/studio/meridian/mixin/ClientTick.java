package studio.meridian.mixin;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import studio.meridian.Studio;
@Mixin(MinecraftClient.class)
abstract class ClientTick {
    @Inject(method={"tick","method_1574"},at=@At("TAIL"),remap=false)
    private void meridianTick(CallbackInfo ci){Studio.tick((MinecraftClient)(Object)this);}
    @Inject(method={"stop","method_1490"},at=@At("HEAD"),remap=false)
    private void meridianStop(CallbackInfo ci){Studio.save();}
}
