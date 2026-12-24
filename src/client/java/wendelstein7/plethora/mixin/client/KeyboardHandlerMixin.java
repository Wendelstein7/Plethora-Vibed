package wendelstein7.plethora.mixin.client;

import wendelstein7.plethora.gameplay.modules.keyboard.ClientKeyListener;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {
  @Shadow
  @Final
  private Minecraft minecraft;

  @Inject(method = "keyPress", at = @At("HEAD"))
  private void plethora$onKey(long window, int action, KeyEvent event, CallbackInfo ci) {
    if (window == minecraft.getWindow().handle() && minecraft.gui.screen() == null) {
      ClientKeyListener.onKeyEvent(event, action);
    }
  }

  @Inject(method = "charTyped", at = @At("HEAD"))
  private void plethora$onChar(long window, CharacterEvent event, CallbackInfo ci) {
    if (window == minecraft.getWindow().handle() && minecraft.gui.screen() == null) {
      ClientKeyListener.onCharEvent(event.codepoint());
    }
  }
}
