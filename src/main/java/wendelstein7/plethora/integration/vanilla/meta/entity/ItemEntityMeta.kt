package wendelstein7.plethora.integration.vanilla.meta.entity

import dan200.computercraft.api.detail.VanillaDetailRegistries
import wendelstein7.plethora.api.meta.BaseMetaProvider
import wendelstein7.plethora.api.method.IPartialContext
import net.minecraft.world.entity.item.ItemEntity

object ItemEntityMeta : BaseMetaProvider<ItemEntity>(
  description = "Provides the stack of a dropped item."
) {
  override fun getMeta(context: IPartialContext<ItemEntity>): Map<String, *> {
    val stack = context.target.item
    return mapOf(
      "item" to VanillaDetailRegistries.ITEM_STACK.getDetails(context.target.registryAccess(), stack)
    )
  }
}
