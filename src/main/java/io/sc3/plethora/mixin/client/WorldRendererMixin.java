package io.sc3.plethora.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.LevelRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import io.sc3.plethora.gameplay.overlay.OverlayRenderer;

@Mixin(LevelRenderer.class)
public class WorldRendererMixin {
  @Shadow
  @Final
  private Minecraft minecraft;

  @Inject(method = "renderLevel", at = @At("TAIL"))
  private void render(
    PoseStack matrices,
    float tickDelta,
    long limitTime,
    boolean renderBlockOutline,
    Camera camera,
    GameRenderer gameRenderer,
    LightTexture lightmapTextureManager,
    Matrix4f positionMatrix,
    CallbackInfo ci
  ) {
    this.minecraft.getProfiler().popPush("plethora:renderOverlay");
    OverlayRenderer.renderOverlay(this.minecraft, matrices, tickDelta, camera);
  }
}
