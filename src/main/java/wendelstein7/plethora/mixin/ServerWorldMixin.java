package wendelstein7.plethora.mixin;

import wendelstein7.plethora.util.VelocityDeterminable;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public class ServerWorldMixin {
  @Inject(at = @At("TAIL"), method = "tickNonPassenger(Lnet/minecraft/world/entity/Entity;)V")
  private void setPrevPos(Entity entity, CallbackInfo ci) {
    ((VelocityDeterminable) entity).storePrevPos();
  }

  @Inject(at = @At("TAIL"), method = "tickPassenger(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)V")
  private void setPrevPosRiding(Entity vehicle, Entity passenger, CallbackInfo ci) {
    ((VelocityDeterminable) passenger).storePrevPos();
  }
}
