package io.sc3.plethora.mixin.client;

import io.sc3.plethora.gameplay.modules.keyboard.ClientKeyListener;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public class KeyboardMixin {
  @Shadow
  @Final
  private Minecraft minecraft;

  @Inject(
    method = "keyPress",
    at = @At(
      value = "INVOKE",
      target = "Lcom/mojang/blaze3d/platform/InputConstants;getKey(II)Lcom/mojang/blaze3d/platform/InputConstants$Key;"
    )
  )
  private void onKey(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
    ClientKeyListener.onKeyEvent(key, action);
  }

  @Inject(
    method = "charTyped",
    at = @At("HEAD")
  )
  private void onKey(long window, int codePoint, int modifiers, CallbackInfo ci) {
    if (window == minecraft.getWindow().getWindow() && minecraft.screen == null) {
      ClientKeyListener.onCharEvent(codePoint);
    }
  }
}
