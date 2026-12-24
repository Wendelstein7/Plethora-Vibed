package wendelstein7.plethora.gameplay.neural;

import wendelstein7.plethora.gameplay.registry.ModDataComponents;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.HashMap;
import java.util.Map;

import static wendelstein7.plethora.gameplay.neural.NeuralHelpers.INV_SIZE;
import static wendelstein7.plethora.gameplay.neural.NeuralHelpers.isItemValid;

/** The inventory of a neural interface. Any changes are immediately written to the item. */
public class NeuralInterfaceInventory extends SimpleContainer {
    private final ItemStack parent;
    private final HolderLookup.Provider registries;

    /** The contents of the item, as of when we last read or wrote it. */
    private ItemContainerContents contents = ItemContainerContents.EMPTY;

    public NeuralInterfaceInventory(ItemStack parent, HolderLookup.Provider registries) {
        super(INV_SIZE);
        this.parent = parent;
        this.registries = registries;

        update();
    }

    private ItemContainerContents read() {
        return parent.getOrDefault(ModDataComponents.NEURAL_INVENTORY, ItemContainerContents.EMPTY);
    }

    /** Peripherals can change or remove their own item, such as while the screen is open. */
    private void update() {
        ItemContainerContents latest = read();
        if (latest == contents) return;

        contents = latest;
        items.clear();
        latest.copyInto(items);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        clearUpgradeData();

        if (items.stream().allMatch(ItemStack::isEmpty)) {
            parent.remove(ModDataComponents.NEURAL_INVENTORY);
        } else {
            parent.set(ModDataComponents.NEURAL_INVENTORY, ItemContainerContents.fromItems(items));
        }
        contents = read();
    }

    /** The data of a peripheral belongs to the item in that slot, so remove it along with the item. */
    private void clearUpgradeData() {
        Map<Integer, DataComponentPatch> data = parent.get(ModDataComponents.NEURAL_UPGRADE_DATA);
        if (data == null) return;

        NonNullList<ItemStack> old = NonNullList.withSize(INV_SIZE, ItemStack.EMPTY);
        contents.copyInto(old);
        Map<Integer, DataComponentPatch> remaining = new HashMap<>(data);
        remaining.keySet().removeIf(slot -> slot < 0 || slot >= INV_SIZE || !ItemStack.matches(old.get(slot), items.get(slot)));

        if (remaining.isEmpty()) {
            parent.remove(ModDataComponents.NEURAL_UPGRADE_DATA);
        } else {
            parent.set(ModDataComponents.NEURAL_UPGRADE_DATA, Map.copyOf(remaining));
        }
    }

    @Override
    public ItemStack getItem(int slot) {
        update();
        return super.getItem(slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        update();
        super.setItem(slot, stack);
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        update();
        return super.removeItem(slot, count);
    }

    /** Like {@link #removeItem}, this has to be saved. Vanilla expects the caller to do that. */
    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        update();
        ItemStack stack = super.removeItemNoUpdate(slot);
        if (!stack.isEmpty()) setChanged();
        return stack;
    }

    @Override
    public boolean isEmpty() {
        update();
        return super.isEmpty();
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
