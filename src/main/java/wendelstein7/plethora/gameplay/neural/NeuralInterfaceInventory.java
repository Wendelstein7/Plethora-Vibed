package wendelstein7.plethora.gameplay.neural;

import wendelstein7.plethora.gameplay.registry.ModDataComponents;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

import static wendelstein7.plethora.gameplay.neural.NeuralHelpers.INV_SIZE;
import static wendelstein7.plethora.gameplay.neural.NeuralHelpers.isItemValid;

/** The inventory of a neural interface. Any changes are immediately written to the item. */
public class NeuralInterfaceInventory extends SimpleContainer {
    private final ItemStack parent;
    private final HolderLookup.Provider registries;

    public NeuralInterfaceInventory(ItemStack parent, HolderLookup.Provider registries) {
        super(INV_SIZE);
        this.parent = parent;
        this.registries = registries;

        parent.getOrDefault(ModDataComponents.NEURAL_INVENTORY, ItemContainerContents.EMPTY).copyInto(items);
    }

    @Override
    public void setChanged() {
        super.setChanged();

        if (isEmpty()) {
            parent.remove(ModDataComponents.NEURAL_INVENTORY);
        } else {
            parent.set(ModDataComponents.NEURAL_INVENTORY, ItemContainerContents.fromItems(items));
        }
    }

    /** Like {@link #removeItem}, this has to be saved. Vanilla expects the caller to do that. */
    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack stack = super.removeItemNoUpdate(slot);
        if (!stack.isEmpty()) setChanged();
        return stack;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return isItemValid(registries, slot, stack);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }
}
