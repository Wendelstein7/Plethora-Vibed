package wendelstein7.plethora.util

import wendelstein7.plethora.api.reference.IReference
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.player.Player
import net.minecraft.world.Container
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ItemStack.EMPTY
import net.minecraft.world.item.ItemStack.isSameItemSameComponents

class EquipmentInventoryWrapper(
  private val entityReference: IReference<LivingEntity>
) : Container {
  private val entity: LivingEntity
    get() = entityReference.get()

  override fun getContainerSize() = SLOTS
  override fun isEmpty() = false
  override fun getMaxStackSize() = 64
  override fun stillValid(player: Player) = true

  override fun getItem(slot: Int): ItemStack {
    validateSlotIndex(slot)
    return entity.getItemBySlot(VALUES[slot])
  }

  override fun removeItem(slot: Int, amount: Int): ItemStack {
    if (amount == 0) return EMPTY

    validateSlotIndex(slot)
    val existing = getItem(slot)
    if (existing.isEmpty) return EMPTY

    val toExtract = amount.coerceAtMost(existing.maxStackSize)
    return if (existing.count <= toExtract) {
      setItem(slot, EMPTY)
      onContentsChanged(slot)
      existing
    } else {
      setItem(slot, existing.copyWithCount(existing.count - toExtract))
      onContentsChanged(slot)
      existing.copyWithCount(toExtract)
    }
  }

  override fun removeItemNoUpdate(slot: Int): ItemStack {
    validateSlotIndex(slot)
    val existing = getItem(slot)
    return if (existing.isEmpty) EMPTY else removeItem(slot, existing.count)
  }

  override fun setItem(slot: Int, stack: ItemStack) {
    validateSlotIndex(slot)
    entity.setItemSlot(VALUES[slot], stack)
  }

  override fun canPlaceItem(slot: Int, stack: ItemStack): Boolean {
    validateSlotIndex(slot)
    val slotType = VALUES[slot]

    // Verify the specified item stack is valid for the armor slot
    if (!stack.isEmpty && slotType.type == EquipmentSlot.Type.HUMANOID_ARMOR) {
      val preferredSlot = entity.getEquipmentSlotForItem(stack)
      return slotType == preferredSlot
        && (entity.getItemBySlot(preferredSlot).isEmpty || isSameItemSameComponents(entity.getItemBySlot(slotType), stack))
    }

    return true
  }

  override fun setChanged() {
    (entity as? Player)?.inventory?.setChanged()
  }

  override fun clearContent() {
    throw UnsupportedOperationException()
  }

  private fun onContentsChanged(slot: Int) {
    (entity as? Mob)?.setGuaranteedDrop(VALUES[slot])
      ?: (entity as? Player)?.inventory?.setChanged()
  }

  companion object {
    // The slots every entity has. This excludes those which only animals have, such as for saddles.
    private val VALUES = EquipmentSlot.entries.filter {
      it.type == EquipmentSlot.Type.HAND || it.type == EquipmentSlot.Type.HUMANOID_ARMOR
    }
    private val SLOTS = VALUES.size

    private fun validateSlotIndex(slot: Int) {
      require(slot in 0 until SLOTS) { "Slot $slot not in valid range - [0, $SLOTS)" }
    }
  }
}
