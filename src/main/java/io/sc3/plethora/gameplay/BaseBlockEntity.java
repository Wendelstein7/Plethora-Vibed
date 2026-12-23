package io.sc3.plethora.gameplay;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import io.sc3.plethora.gameplay.registry.Registration;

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

    /**
     * Called to save data for the client
     *
     * @param nbt The data to send
     */
    protected void writeDescription(CompoundTag nbt) {}

    /**
     * Read data from the canvas
     *
     * @param nbt The data to read
     */
    protected void readDescription(CompoundTag nbt) {}

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag nbt = new CompoundTag();
        writeDescription(nbt);
        return nbt;
    }

    @Nonnull
    public InteractionResult onUse(Player player, InteractionHand hand, BlockHitResult hit) {
        return InteractionResult.PASS;
    }

    /**
     * Improvement over {@link #markDirty()}
     */
    public void markForUpdate() {
        setChanged();
        Level world = Objects.requireNonNull(getLevel());
        BlockPos pos = getBlockPos();
        BlockState state = world.getBlockState(pos);
        world.sendBlockUpdated(getBlockPos(), state, state, Block.UPDATE_ALL);
        world.updateNeighborsAt(pos, state.getBlock());
    }
}
