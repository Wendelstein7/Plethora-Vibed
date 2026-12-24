package wendelstein7.plethora.integration.vanilla.meta.item

import wendelstein7.plethora.api.meta.ItemStackMetaProvider
import net.minecraft.core.component.DataComponents.POTION_CONTENTS
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.LingeringPotionItem
import net.minecraft.world.item.PotionItem
import net.minecraft.world.item.SplashPotionItem
import net.minecraft.world.item.alchemy.PotionContents

object PotionItemMeta : ItemStackMetaProvider<PotionItem>(
  PotionItem::class.java,
  description = "Provides the type and effects of potions."
) {
  override fun getMeta(stack: ItemStack, item: PotionItem): MutableMap<String, *> {
    val potion = stack.getOrDefault(POTION_CONTENTS, PotionContents.EMPTY)

    val data = mutableMapOf<String, Any>(
      "potionType" to when (item) {
        is LingeringPotionItem -> "lingering"
        is SplashPotionItem    -> "splash"
        else                   -> "normal"
      },
      "splash" to (item is SplashPotionItem),
      "potion" to potion.potion().map { it.registeredName }.orElse("minecraft:empty")
    )

    val effects = potion.allEffects.toList()
    if (effects.isNotEmpty()) {
      data["effects"] = effects.map { effect ->
        val type = effect.effect.value()
        mapOf(
          "duration"  to effect.duration / 20, // ticks!
          "amplifier" to effect.amplifier,
          "name"      to type.displayName.string,
          "instant"   to type.isInstantaneous,
          "color"     to type.color
        )
      }
    }

    return data
  }
}
