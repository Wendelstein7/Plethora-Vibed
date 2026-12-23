package io.sc3.plethora.mixin.client;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.model.player.PlayerModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import io.sc3.plethora.gameplay.client.entity.SquidFeatureRenderer;

@Mixin(PlayerRenderer.class)
public abstract class PlayerEntityRendererMixin extends LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
  @SuppressWarnings("ConstantConditions")
  public PlayerEntityRendererMixin() { super(null, null, 0);}

  @Inject(method="<init>", at=@At("TAIL"))
  public void init(EntityRendererProvider.Context ctx, boolean slim, CallbackInfo ci) {
    addLayer(new SquidFeatureRenderer((PlayerRenderer) (Object) this));
  }
}
