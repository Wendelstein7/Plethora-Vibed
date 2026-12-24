package wendelstein7.plethora.gameplay

import wendelstein7.plethora.Plethora.ModId
import net.minecraft.world.level.block.Block
import net.minecraft.world.entity.EntityType
import net.minecraft.core.registries.Registries.BLOCK
import net.minecraft.core.registries.Registries.ENTITY_TYPE
import net.minecraft.tags.TagKey

object PlethoraBlockTags {
  val BLOCK_SCANNER_ORES = register("block_scanner_ores")
  val LASER_DONT_DROP = register("laser_dont_drop")

  private fun register(id: String): TagKey<Block> = TagKey.create(BLOCK, ModId(id))
}

object PlethoraEntityTags {
  val LASERS_PROVIDE_ENERGY = register("lasers_provide_energy")

  private fun register(id: String): TagKey<EntityType<*>> = TagKey.create(ENTITY_TYPE, ModId(id))
}
