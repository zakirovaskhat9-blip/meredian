package studio.meridian.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import studio.meridian.Desk;

@Mixin(MinecraftClient.class)
abstract class ClientTick {
    @Unique private boolean meridianShiftDown;

    @Inject(method={"tick","method_1574"}, at=@At("TAIL"), remap=false)
    private void meridianTick(CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient)(Object)this;
        boolean down = InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT);
        if (down && !meridianShiftDown && client.player != null && client.currentScreen == null) {
            client.setScreen(new Desk());
        }
        meridianShiftDown = down;
    }
}
