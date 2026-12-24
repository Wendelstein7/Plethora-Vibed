package wendelstein7.plethora.integration.vanilla.converter

import wendelstein7.plethora.api.WorldLocation
import wendelstein7.plethora.api.converter.ConstantConverter
import wendelstein7.plethora.api.converter.DynamicConverter
import wendelstein7.plethora.api.reference.BlockReference
import wendelstein7.plethora.integration.EntityIdentifier
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack

object VanillaConverters {
  val GET_STACK_ITEM = ConstantConverter { obj: ItemStack -> obj.item }

  val GET_BLOCK_REFERENCE_BLOCK = DynamicConverter { obj: BlockReference -> obj.state }
  val GET_BLOCK_REFERENCE_BLOCK_ENTITY = ConstantConverter { obj: BlockReference -> obj.blockEntity }
  val GET_BLOCK_ENTITY_REFERENCE = ConstantConverter { from: BlockEntity ->
    val world = from.level
    val pos = from.blockPos
    if (world != null && pos != null && world.getBlockEntity(pos) === from) {
      BlockReference(WorldLocation(world, pos), world.getBlockState(pos), from)
    } else {
      null
    }
  }

  val GET_BLOCK_STATE_BLOCK = ConstantConverter { obj: BlockState -> obj.block }

  val GET_ENTITY_IDENTIFIER = ConstantConverter { from: Entity ->
    if (from is Player) {
      EntityIdentifier.Player(from.gameProfile)
    } else {
      EntityIdentifier(from)
    }
  }
}
