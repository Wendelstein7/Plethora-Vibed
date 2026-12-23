package io.sc3.plethora.integration.vanilla.meta.entity

import io.sc3.plethora.api.meta.BasicMetaProvider
import net.minecraft.world.entity.player.Player

object PlayerEntityMeta : BasicMetaProvider<Player>() {
  override fun getMeta(target: Player): Map<String, *> {
    val h = target.foodData
    return mapOf(
      "food" to mapOf(
        "hunger"     to h.foodLevel,
        "saturation" to h.saturationLevel,
        "hungry"     to h.needsFood()
      ),
      "heldItemSlot" to target.inventory.selectedSlot
    )
  }
}
