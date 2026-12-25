package wendelstein7.plethora.integration.trinkets

import eu.pb4.trinkets.api.TrinketSlotAccess
import eu.pb4.trinkets.api.TrinketsApi
import eu.pb4.trinkets.api.callback.TrinketCallback
import wendelstein7.plethora.gameplay.neural.NeuralInterfaceItem
import wendelstein7.plethora.gameplay.neural.WornSlot
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.world.Container
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack

/**
 * Trinkets Updated is optional, so its classes may not exist. Only use them in here (and in `TrinketsClientIntegration`),
 * within classes which are not loaded without it.
 */
object TrinketsIntegration {
  @JvmField
  val isLoaded = FabricLoader.getInstance().isModLoaded("trinkets_updated")

  /** Let people wear a neural interface as a trinket. */
  @JvmStatic
  fun register(item: NeuralInterfaceItem) {
    if (isLoaded) Trinkets.register(item)
  }

  /** Find the slot in which a neural interface is worn as a trinket. */
  @JvmStatic
  fun findWorn(entity: LivingEntity, item: NeuralInterfaceItem): WornSlot? =
    if (isLoaded) Trinkets.findWorn(entity, item) else null

  /** Get all trinkets, by their group and slot. This is empty without the mod. */
  fun getInventories(entity: LivingEntity): Map<String, Map<String, Container>> =
    if (isLoaded) Trinkets.getInventories(entity) else emptyMap()

  private object Trinkets {
    fun register(item: NeuralInterfaceItem) = TrinketCallback.setCallback(item, object : TrinketCallback {
      /** Put on the neural interface when right-clicking with it. */
      override fun canEquipFromUse(stack: ItemStack, entity: LivingEntity) = true

      override fun tick(stack: ItemStack, slot: TrinketSlotAccess, entity: LivingEntity) =
        item.tick(stack, TrinketSlot(slot), entity)
    })

    fun findWorn(entity: LivingEntity, item: NeuralInterfaceItem): WornSlot? =
      TrinketsApi.getAttachment(entity).findFirst(item).map(::TrinketSlot).orElse(null)

    fun getInventories(entity: LivingEntity): Map<String, Map<String, Container>> =
      TrinketsApi.getAttachment(entity).inventory
  }

  private class TrinketSlot(private val slot: TrinketSlotAccess) : WornSlot {
    override fun get(): ItemStack = slot.get()
    override fun setChanged() = slot.inventory().setChanged()
  }
}
