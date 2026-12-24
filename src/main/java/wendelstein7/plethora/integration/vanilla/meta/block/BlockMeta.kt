package wendelstein7.plethora.integration.vanilla.meta.block

import wendelstein7.plethora.api.meta.BasicMetaProvider
import net.minecraft.world.level.block.Block
import net.minecraft.core.registries.BuiltInRegistries

object BlockMeta : BasicMetaProvider<Block>(
  description = "Provide the registry name, display name and translation key of a block."
) {
  override fun getMeta(target: Block): Map<String, *> {
    val name = BuiltInRegistries.BLOCK.getKey(target)
    return mapOf(
      "name"           to name.toString(),
      "displayName"    to target.name.string,
      "translationKey" to target.descriptionId
    )
  }
}
