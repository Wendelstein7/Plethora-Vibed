package wendelstein7.plethora.mixin.client;

import wendelstein7.plethora.gameplay.client.render.LevelOverlayRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.state.GameRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
  @Shadow
  @Final
  private FogRenderer fogRenderer;

  @Shadow
  @Final
  private GameRenderState gameRenderState;

  /** Draw our overlays between the level and the player's hand, while the level's projection matrix is still set. */
  @Inject(method = "render3dHud", at = @At("HEAD"))
  private void plethora$renderOverlays(CallbackInfo ci) {
    var level = gameRenderState.levelRenderState;
    LevelOverlayRenderer.render(
      level.cameraRenderState, level.worldPartialTicks, fogRenderer.getBuffer(FogRenderer.FogMode.NONE)
    );
  }
}
