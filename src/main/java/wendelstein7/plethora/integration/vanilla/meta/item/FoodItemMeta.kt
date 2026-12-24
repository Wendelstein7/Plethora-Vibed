package wendelstein7.plethora.integration.vanilla.meta.item

import wendelstein7.plethora.api.meta.BasicMetaProvider
import net.minecraft.core.component.DataComponents.FOOD
import net.minecraft.world.item.ItemStack

object FoodItemMeta : BasicMetaProvider<ItemStack>(
  description = "Provides the hunger and saturation this foodstuff restores."
) {
  override fun getMeta(target: ItemStack): Map<String, Any> {
    val food = target.get(FOOD) ?: return emptyMap()
    return mapOf(
      "hunger"     to food.nutrition(),
      // Expose the saturation modifier, rather than the amount of saturation restored.
      "saturation" to if (food.nutrition() == 0) 0.0f else food.saturation() / (food.nutrition() * 2.0f)
    )
  }
}
