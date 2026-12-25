package wendelstein7.plethora.gameplay.neural

import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack

/** The slot in which somebody wears a neural interface: the one of Trinkets, or otherwise that of a helmet. */
interface WornSlot {
  fun get(): ItemStack

  /** Must be called after changing the item in this slot. */
  fun setChanged()

  class Helmet(private val player: Player) : WornSlot {
    override fun get(): ItemStack = player.getItemBySlot(EquipmentSlot.HEAD)
    override fun setChanged() = player.inventory.setChanged()
  }
}
