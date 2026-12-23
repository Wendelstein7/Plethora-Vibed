package io.sc3.plethora.mixin;

import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(TntBlock.class)
public interface TntBlockInvoker {
    @Invoker("explode")
    static void invokePrimeTnt(Level world, BlockPos pos, @Nullable LivingEntity igniter) {
        throw new AssertionError();
    }
}
