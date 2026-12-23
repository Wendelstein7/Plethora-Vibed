package io.sc3.plethora.integration.vanilla.meta.item

import io.sc3.plethora.api.meta.ItemStackMetaProvider
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.LingeringPotionItem
import net.minecraft.world.item.PotionItem
import net.minecraft.world.item.SplashPotionItem
import net.minecraft.world.item.alchemy.PotionUtils
import net.minecraft.core.registries.BuiltInRegistries

object PotionItemMeta : ItemStackMetaProvider<PotionItem>(PotionItem::class.java) {
  override fun getMeta(stack: ItemStack, item: PotionItem): MutableMap<String, *> {
    val potion = PotionUtils.getPotion(stack)

    val data = mutableMapOf<String, Any>(
      "potionType" to when (item) {
        is LingeringPotionItem -> "lingering"
        is SplashPotionItem    -> "splash"
        else                   -> "normal"
      },
      "splash" to (item is SplashPotionItem),
      "potion" to BuiltInRegistries.POTION.getKey(potion).toString()
    )

    val effects = PotionUtils.getMobEffects(stack)
    if (effects.isNotEmpty()) {
      data["effects"] = effects.map { effect ->
        val type = effect.effect
        mapOf(
          "duration"  to effect.duration / 20, // ticks!
          "amplifier" to effect.amplifier,
          "name"      to type.displayName.string,
          "instant"   to type.isInstantenous,
          "color"     to type.color
        )
      }
    }

    return data
  }
}
