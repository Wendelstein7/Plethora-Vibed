package wendelstein7.plethora.gameplay;

import wendelstein7.plethora.gameplay.registry.Registration;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Objects;

public abstract class BaseBlockEntity extends BlockEntity {
    public BaseBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    protected void unload() {}

    /** Called when the block is broken. */
    public void broken() {
        unload();
    }

    /** Called by a {@link ServerBlockEntityEvents#BLOCK_ENTITY_LOAD} event hook in {@link Registration}. */
    public void onChunkLoaded() {}

    /** Called by a {@link ServerBlockEntityEvents#BLOCK_ENTITY_UNLOAD} event hook in {@link Registration}. */
    public void onChunkUnloaded() {
        unload();
    }

    @Override
    public void setRemoved() {
        unload();
        super.setRemoved();
    }

    @Override
    public void preRemoveSideEffects(@Nonnull BlockPos pos, @Nonnull BlockState state) {
        super.preRemoveSideEffects(pos, state);
        broken();
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    /** By default, all the saved data is sent to the client. */
    @Nonnull
    @Override
    public CompoundTag getUpdateTag(@Nonnull HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Nonnull
    public InteractionResult onUse(Player player, InteractionHand hand, BlockHitResult hit) {
        return InteractionResult.PASS;
    }

    /**
     * Improvement over {@link #setChanged()}
     */
    public void markForUpdate() {
        setChanged();
        Level world = Objects.requireNonNull(getLevel());
        BlockPos pos = getBlockPos();
        BlockState state = world.getBlockState(pos);
        world.sendBlockUpdated(getBlockPos(), state, state, Block.UPDATE_ALL);
        world.updateNeighborsAt(pos, state.getBlock(), null);
    }
}
