package wendelstein7.plethora.integration.vanilla.meta.entity

import wendelstein7.plethora.api.meta.BasicMetaProvider
import net.minecraft.world.entity.player.Player

object PlayerEntityMeta : BasicMetaProvider<Player>(
  description = "Provides the hunger and selected slot of a player."
) {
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
