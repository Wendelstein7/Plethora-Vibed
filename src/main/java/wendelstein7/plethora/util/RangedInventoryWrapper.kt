package wendelstein7.plethora.util

import wendelstein7.plethora.api.reference.IReference
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.Container
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ItemStack.EMPTY

class RangedInventoryWrapper<T : LivingEntity>(
  entityReference: IReference<T>,
  private val minSlot: Int,
  private val size: Int,
  private val inventoryProvider: (T) -> Container?
) : LivingEntityInventoryWrapper<T>(entityReference), Container {
  override fun getContainerSize() = size
  override fun isEmpty() = false
  override fun getMaxStackSize() = safeInv?.maxStackSize ?: 64

  override fun stillValid(player: Player) =
    safeInv?.stillValid(player) ?: false

  private fun checkSlot(localSlot: Int) =
    localSlot in 0 until size && safeInv != null

  override fun getItem(slot: Int): ItemStack =
    if (checkSlot(slot)) inv.getItem(slot + minSlot) else EMPTY

  override fun removeItem(slot: Int, amount: Int): ItemStack =
    if (checkSlot(slot)) inv.removeItem(slot + minSlot, amount) else EMPTY

  override fun removeItemNoUpdate(slot: Int): ItemStack =
    if (checkSlot(slot)) inv.removeItemNoUpdate(slot + minSlot) else EMPTY

  override fun setItem(slot: Int, stack: ItemStack) {
    if (checkSlot(slot)) inv.setItem(slot + minSlot, stack)
  }

  override fun canPlaceItem(slot: Int, stack: ItemStack): Boolean =
    checkSlot(slot) && inv.canPlaceItem(slot + minSlot, stack)

  override fun setChanged() {
    safeInv?.setChanged()
  }

  override fun clearContent() {
    throw UnsupportedOperationException()
  }

  override fun provideInventory(entity: T): Container? =
    inventoryProvider(entity)
}
