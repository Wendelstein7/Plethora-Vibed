package wendelstein7.plethora.integration.vanilla.meta.blockentity

import wendelstein7.plethora.api.meta.BasicMetaProvider
import net.minecraft.world.level.block.entity.BeehiveBlockEntity

object BeehiveBlockEntityMeta : BasicMetaProvider<BeehiveBlockEntity>(
  description = "Provides information about the beehive."
) {
  override fun getMeta(target: BeehiveBlockEntity) =
    mapOf(
      "beeCount" to target.occupantCount,
      "honeyLevel" to BeehiveBlockEntity.getHoneyLevel(target.blockState)
    )
}
