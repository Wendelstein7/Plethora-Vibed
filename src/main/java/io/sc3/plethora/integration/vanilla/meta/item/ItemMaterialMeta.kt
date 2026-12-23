package io.sc3.plethora.integration.vanilla.meta.item

import io.sc3.plethora.api.meta.BasicMetaProvider
import net.minecraft.world.item.ArmorItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TieredItem
import net.minecraft.world.item.Tiers.*

object ItemMaterialMeta : BasicMetaProvider<ItemStack>() {
  override fun getMeta(target: ItemStack): Map<String, *> {
    val item = target.item
    val name = if (item is TieredItem) {
      when (item.tier) {
        WOOD      -> "wood"
        STONE     -> "stone"
        IRON      -> "iron"
        GOLD      -> "gold"
        DIAMOND   -> "diamond"
        NETHERITE -> "netherite"
        else      -> "unknown"
      }
    } else {
      (item as? ArmorItem)?.material?.name
    }

    return if (name != null) {
      mapOf("material" to name)
    } else {
      emptyMap<String, Any>()
    }
  }
}
