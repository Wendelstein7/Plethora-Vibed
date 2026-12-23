package io.sc3.plethora.integration.vanilla.meta.item

import io.sc3.plethora.api.meta.ItemStackMetaProvider
import net.minecraft.world.item.ArmorItem
import net.minecraft.world.item.DyeableArmorItem
import net.minecraft.world.item.ItemStack

/**
 * Meta provider for armour properties. Material is handled in [ItemMaterialMeta].
 */
object ArmorItemMeta : ItemStackMetaProvider<ArmorItem>(ArmorItem::class.java, "armor",
  description = "Provides type and colour of armour.") {
  override fun getMeta(stack: ItemStack, item: ArmorItem): Map<String, *> {
    val data = mutableMapOf<String, Any>(
      "armorType" to item.equipmentSlot.getName()
    )

    if (item is DyeableArmorItem) {
      val color = item.getColor(stack)
      if (color >= 0) {
        data["color"] = color
        data["colour"] = color
      }
    }

    return data
  }
}
