package wendelstein7.plethora.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import wendelstein7.plethora.gameplay.PlethoraFakePlayer;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @Inject(method = "canAttack(Lnet/minecraft/world/entity/LivingEntity;)Z", at = @At("HEAD"), cancellable = true)
    public void shouldContinue(LivingEntity target, CallbackInfoReturnable<Boolean> cir) {
        // Prevent mobs from targeting our fake player
        if (target instanceof PlethoraFakePlayer) {
            cir.setReturnValue(false);
        }
    }
}
