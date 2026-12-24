package wendelstein7.plethora.util

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.server.MinecraftServer
import java.util.*

object EntityHelpers {
  @JvmStatic
  fun getEntityFromUuid(server: MinecraftServer, uuid: UUID): Entity? {
    for (world in server.allLevels) {
      world?.getEntity(uuid)?.let { return it }
    }

    return null
  }

  // TODO: Verify this matches the original logic
  fun getName(e: Entity): String = when (e) {
    is Player -> e.name.string
    else -> e.type.description.string
  }

  fun getKey(e: Entity): String =
    BuiltInRegistries.ENTITY_TYPE.getKey(e.type).toString()
}
