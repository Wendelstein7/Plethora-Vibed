package io.sc3.plethora.mixin.client;

import io.sc3.plethora.gameplay.modules.glasses.canvas.CanvasHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class InGameHudMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(
        method= "render(Lnet/minecraft/client/gui/GuiGraphics;F)V",
        at={
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/spectator/SpectatorGui;renderHotbar(Lnet/minecraft/client/gui/GuiGraphics;)V"),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;renderHotbar(FLnet/minecraft/client/gui/GuiGraphics;)V"),
        }
    )
    private void render(GuiGraphics ctx, float tickDelta, CallbackInfo ci) {
        this.minecraft.getProfiler().push("plethora:renderCanvas2DOverlay");
        CanvasHandler.render2DOverlay(minecraft, ctx);
        this.minecraft.getProfiler().pop();
    }
}
