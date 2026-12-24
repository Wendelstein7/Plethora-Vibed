/*
 * Based on sc-library (https://github.com/SwitchCraftCC/sc-library), Copyright (c) 2022, used under the MIT License.
 */
package wendelstein7.plethora.util.ext

import net.minecraft.core.Direction
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private const val QUARTER_TURN = Math.PI.toFloat() / 2

/** Rotate a box in the 0-16 range to point towards the given direction. */
fun AABB.rotate(facing: Direction): AABB = when (facing) {
  Direction.UP    -> this
  Direction.DOWN  -> rotate { it.xRot(2 * QUARTER_TURN) }
  Direction.NORTH -> rotate { it.xRot(QUARTER_TURN) }
  Direction.EAST  -> rotate { it.xRot(QUARTER_TURN) }.rotate { it.yRot(3 * QUARTER_TURN) }
  Direction.SOUTH -> rotate { it.xRot(QUARTER_TURN) }.rotate { it.yRot(2 * QUARTER_TURN) }
  Direction.WEST  -> rotate { it.xRot(QUARTER_TURN) }.rotate { it.yRot(QUARTER_TURN) }
}

private inline fun AABB.rotate(rotation: (Vec3) -> Vec3): AABB {
  val min = rotation(Vec3(minX - 8, minY - 8, minZ - 8))
  val max = rotation(Vec3(maxX - 8, maxY - 8, maxZ - 8))

  return AABB(
    round(min(min.x, max.x)), round(min(min.y, max.y)), round(min(min.z, max.z)),
    round(max(min.x, max.x)), round(max(min.y, max.y)), round(max(min.z, max.z))
  )
}

private fun round(value: Double) = ((value + 8) * 32).roundToInt() / 32.0

fun AABB.toDiv16(): AABB =
  AABB(minX / 16.0, minY / 16.0, minZ / 16.0, maxX / 16.0, maxY / 16.0, maxZ / 16.0)

fun AABB.toMul16(): AABB =
  AABB(minX * 16.0, minY * 16.0, minZ * 16.0, maxX * 16.0, maxY * 16.0, maxZ * 16.0)
