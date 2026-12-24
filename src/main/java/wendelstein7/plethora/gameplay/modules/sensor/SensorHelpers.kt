package wendelstein7.plethora.gameplay.modules.sensor

import wendelstein7.plethora.api.IWorldLocation
import wendelstein7.plethora.util.EntityHelpers
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.AABB
import java.util.*
import java.util.function.Predicate

object SensorHelpers {
  fun getBox(pos: BlockPos, radius: Double) = with(pos) {
    AABB(x - radius, y - radius, z - radius, x + radius, y + radius, z + radius)
  }

  fun findEntityByUuid(loc: IWorldLocation, radius: Double, uuid: UUID): Entity? =
    loc.world.getEntitiesOfClass(Entity::class.java, getBox(loc.pos, radius)) { e ->
      defaultPredicate.test(e) && e.uuid == uuid
    }.firstOrNull()

  fun findEntityByName(loc: IWorldLocation, radius: Double, name: String): Entity? =
    loc.world.getEntitiesOfClass(Entity::class.java, getBox(loc.pos, radius)) { e ->
      defaultPredicate.test(e) && (EntityHelpers.getName(e) == name || EntityHelpers.getKey(e) == name)
    }.firstOrNull()

  val defaultPredicate: Predicate<Entity?> = Predicate { e ->
    e != null && e.isAlive && (e !is Player || !e.isSpectator())
  }
}
