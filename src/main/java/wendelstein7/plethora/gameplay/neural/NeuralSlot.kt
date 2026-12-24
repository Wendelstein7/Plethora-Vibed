package wendelstein7.plethora.gameplay.neural

import net.minecraft.world.Container
import net.minecraft.world.item.ItemStack
import net.minecraft.world.inventory.Slot

class NeuralSlot(inv: Container, i: Int, x: Int, y: Int) : Slot(inv, i, x, y) {
  override fun mayPlace(stack: ItemStack): Boolean {
    return !stack.isEmpty && container.canPlaceItem(containerSlot, stack)
  }

  override fun getMaxStackSize() = 1
}
