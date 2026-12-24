package wendelstein7.plethora.integration.vanilla.meta.entity

import wendelstein7.plethora.api.IWorldLocation
import wendelstein7.plethora.api.meta.BaseMetaProvider
import wendelstein7.plethora.api.method.ContextKeys.ORIGIN
import wendelstein7.plethora.api.method.IPartialContext
import wendelstein7.plethora.util.EntityHelpers
import wendelstein7.plethora.util.Helpers
import wendelstein7.plethora.util.VelocityDeterminable
import net.minecraft.world.entity.Entity
import net.minecraft.core.Direction
import java.util.*

object EntityMeta : BaseMetaProvider<Entity>(
  description = "Provides some basic information about an entity, such as their their UUID and name."
) {
  private val allAxes = EnumSet.allOf(Direction.Axis::class.java)

  override fun getMeta(ctx: IPartialContext<Entity>): Map<String, *> {
    val entity = ctx.target
    val location = ctx.getContext(ORIGIN, IWorldLocation::class.java)

    val result = getBasicProperties(entity, location)

    val pos = entity.eyePosition.subtract(entity.eyePosition.align(allAxes))
    result["withinBlock"] = mapOf(
      "x" to pos.x,
      "y" to pos.y,
      "z" to pos.z
    )

    return result
  }

  @JvmStatic
  fun getBasicProperties(entity: Entity, location: IWorldLocation?): MutableMap<String, Any> {
    val motion = entity.deltaMovement
    val deltaPos = (entity as VelocityDeterminable).deltaPos

    val result = mutableMapOf<String, Any>(
      "id" to entity.uuid.toString(),

      // TODO: Is this a good idea to add? In 1.12, block IDs are returned but not entity IDs, so you have to do some
      //       guesswork based on the names of the entity.
      "key"         to EntityHelpers.getKey(entity),
      "name"        to EntityHelpers.getName(entity),
      "displayName" to entity.name.string,

      // Server-side velocity. Only includes velocity that was initiated from the server, when the player is not on
      // the ground. This will update immediately, but will not reflect all changes of the player's position.
      "motionX" to motion.x,
      "motionY" to motion.y,
      "motionZ" to motion.z,

      // Client-side velocity. Includes velocity that was initiated from the client, such as when the player is
      // moving around. This will NOT update immediately, and some changes may be delayed according to the player's
      // network latency, as the client is responsible for updating the player's position.
      "deltaPosX" to deltaPos.x,
      "deltaPosY" to deltaPos.y,
      "deltaPosZ" to deltaPos.z,

      "pitch" to Helpers.normaliseAngle(entity.xRot.toDouble()),
      "yaw"   to Helpers.normaliseAngle(entity.yRot.toDouble())
    )

    if (location != null && location.world === entity.level()) {
      val pos = entity.eyePosition.subtract(location.loc)
      result["x"] = pos.x
      result["y"] = pos.y
      result["z"] = pos.z
    }

    return result
  }
}
