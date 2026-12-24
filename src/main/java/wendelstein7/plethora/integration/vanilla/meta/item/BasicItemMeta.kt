package wendelstein7.plethora.integration.vanilla.meta.item

import wendelstein7.plethora.api.meta.BasicMetaProvider
import net.minecraft.network.chat.contents.TranslatableContents
import net.minecraft.world.item.CompassItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.PotionItem
import net.minecraft.world.item.ShieldItem
import net.minecraft.world.item.TippedArrowItem

object BasicItemMeta : BasicMetaProvider<ItemStack>(
  description = "Provides the translation key of an item's name."
) {
  override fun getMeta(target: ItemStack): Map<String, *> {
    if (target.isEmpty) return emptyMap<String, Any>()
    // Some items have a different name for each of their variants, such as the type of a potion.
    val name = when (target.item) {
      is PotionItem, is TippedArrowItem, is ShieldItem, is CompassItem -> target.itemName.contents as? TranslatableContents
      else -> null
    }
    return mapOf("rawName" to (name?.key ?: target.item.descriptionId))
  }
}
