package wendelstein7.plethora.integration.vanilla.meta.entity

import wendelstein7.plethora.api.meta.BasicMetaProvider
import net.minecraft.world.entity.animal.sheep.Sheep

object SheepEntityMeta : BasicMetaProvider<Sheep>(
  description = "Provides the wool colour of the sheep."
) {
  override fun getMeta(target: Sheep): Map<String, *> {
    val color = target.color.getName()
    return mapOf(
      "woolColour" to color,
      "woolColor"  to color
    )
  }
}
