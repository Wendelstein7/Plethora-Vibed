package io.sc3.plethora.integration.vanilla.meta.item

import io.sc3.plethora.api.meta.BasicMetaProvider
import net.minecraft.network.chat.contents.TranslatableContents
import net.minecraft.world.item.ItemStack

object BasicItemMeta : BasicMetaProvider<ItemStack>() {
  override fun getMeta(target: ItemStack): Map<String, *> {
    if (target.isEmpty) return emptyMap<String, Any>()
    // Use the name rather than the item's ID, as this includes the type for potions and tipped arrows.
    val key = (target.itemName.contents as? TranslatableContents)?.key ?: target.item.descriptionId
    return mapOf("rawName" to key)
  }
}
