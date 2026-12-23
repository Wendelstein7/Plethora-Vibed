package io.sc3.plethora.gameplay.neural;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.NonNullList;
import io.sc3.plethora.mixin.SimpleInventoryAccessor;

import static io.sc3.plethora.gameplay.neural.NeuralComputerHandler.DIRTY;
import static io.sc3.plethora.gameplay.neural.NeuralHelpers.INV_SIZE;
import static io.sc3.plethora.gameplay.neural.NeuralHelpers.isItemValid;

public class NeuralInterfaceInventory extends SimpleContainer {
    final ItemStack parent;

    public NeuralInterfaceInventory(ItemStack parent) {
        super(INV_SIZE);

        this.parent = parent;

        // Write the inventory to Items under the neural interface every time Inventory.markDirty is called
        addListener(i -> ContainerHelper.saveAllItems(parent.getOrCreateTag(), getOwnStacks()));
    }

    @Override
    public void startOpen(Player player) {
        super.startOpen(player);
        ContainerHelper.loadAllItems(parent.getOrCreateTag(), getOwnStacks());
    }

    @Override
    public void stopOpen(Player player) {
        super.stopOpen(player);
        ContainerHelper.saveAllItems(parent.getOrCreateTag(), getOwnStacks());
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return isItemValid(slot, stack);
    }

    public NonNullList<ItemStack> getOwnStacks() {
        return ((SimpleInventoryAccessor) this).getStacks();
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        super.setItem(slot, stack);

        CompoundTag nbt = parent.getOrCreateTag();
        nbt.putShort(DIRTY, (short) (nbt.getShort(DIRTY) | (1 << slot)));
    }
}
