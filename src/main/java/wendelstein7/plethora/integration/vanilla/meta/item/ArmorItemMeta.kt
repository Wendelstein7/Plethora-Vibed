package wendelstein7.plethora.integration.vanilla.meta.item

import wendelstein7.plethora.api.meta.BasicMetaProvider
import wendelstein7.plethora.integration.vanilla.meta.item.ItemMaterialMeta.getArmorSlot
import net.minecraft.core.component.DataComponents.DYED_COLOR
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.DyedItemColor
import net.minecraft.world.item.equipment.EquipmentAssets
import net.minecraft.core.component.DataComponents.EQUIPPABLE

/**
 * Meta provider for armour properties. Material is handled in [ItemMaterialMeta].
 */
object ArmorItemMeta : BasicMetaProvider<ItemStack>(description = "Provides type and colour of armour.") {
  override fun getMeta(target: ItemStack): Map<String, *> {
    val slot = getArmorSlot(target) ?: return emptyMap<String, Any>()
    val data = mutableMapOf<String, Any>("armorType" to slot.getName())

    // Leather armour always has a colour, even if it has not been dyed.
    val isLeather = target.get(EQUIPPABLE)?.assetId()?.orElse(null) == EquipmentAssets.LEATHER
    if (isLeather || target.has(DYED_COLOR)) {
      val color = DyedItemColor.getOrDefault(target, DyedItemColor.LEATHER_COLOR) and 0xFFFFFF
      data["color"] = color
      data["colour"] = color
    }

    return mapOf("armor" to data)
  }
}
