package wendelstein7.plethora.gameplay;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nonnull;

public abstract class BaseBlockWithEntity extends BaseEntityBlock {
    protected BaseBlockWithEntity(Properties settings) {
        super(settings);
    }

    @Nonnull
    @Override
    protected RenderShape getRenderShape(@Nonnull BlockState state) {
        return RenderShape.MODEL;
    }

    @Nonnull
    @Override
    protected InteractionResult useItemOn(@Nonnull ItemStack stack, @Nonnull BlockState state, Level world, @Nonnull BlockPos pos, @Nonnull Player player, @Nonnull InteractionHand hand, @Nonnull BlockHitResult hit) {
        // This is called for both hands, even if they're empty. As such, we don't need to override useWithoutItem.
        return world.getBlockEntity(pos) instanceof BaseBlockEntity base
            ? base.onUse(player, hand, hit)
            : InteractionResult.PASS;
    }
}
