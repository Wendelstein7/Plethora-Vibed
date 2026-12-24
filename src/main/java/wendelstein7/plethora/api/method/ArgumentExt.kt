package wendelstein7.plethora.api.method

import dan200.computercraft.api.lua.IArguments
import dan200.computercraft.api.lua.LuaException
import dan200.computercraft.api.lua.LuaValues
import dan200.computercraft.api.lua.LuaValues.badArgumentOf
import wendelstein7.plethora.util.Vec2d
import net.minecraft.world.item.Item
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.InteractionHand
import net.minecraft.resources.Identifier
import net.minecraft.world.phys.Vec3

object ArgumentExt {
  fun IArguments.getVec2d(startIndex: Int = 0): Vec2d =
    getVec2dNullable(startIndex) ?: throw badArgumentOf(this, startIndex, "number")

  fun IArguments.getVec2dNullable(startIndex: Int = 0): Vec2d? =
    if (count() < startIndex || count() == startIndex && this[0] == null) {
      null
    } else {
      Vec2d(getDouble(startIndex), getDouble(startIndex + 1))
    }

  fun IArguments.getVec2dTable(index: Int = 0): Vec2d {
    val point = getTable(index)
    return if (point.containsKey("x")) {
      Vec2d(point.getFiniteDouble("x"), point.getFiniteDouble("y"))
    } else {
      Vec2d(point.getFiniteDouble(1.0), point.getFiniteDouble(2.0))
    }
  }

  fun IArguments.getVec3dNullable(startIndex: Int = 0): Vec3? =
    if (count() < startIndex || count() == startIndex && this[0] == null) {
      null
    } else {
      Vec3(getDouble(startIndex), getDouble(startIndex + 1), getDouble(startIndex + 2))
    }

  fun IArguments.getVec3d(startIndex: Int = 0): Vec3 =
    getVec3dNullable(startIndex) ?: throw badArgumentOf(this, startIndex, "number")

  fun IArguments.getVec3dTable(index: Int = 0): Vec3 {
    val point = getTable(index)
    return if (point.containsKey("x")) {
      Vec3(point.getFiniteDouble("x"), point.getFiniteDouble("y"), point.getFiniteDouble("z"))
    } else {
      Vec3(point.getFiniteDouble(1.0), point.getFiniteDouble(2.0), point.getFiniteDouble(3.0))
    }
  }

  @JvmStatic
  fun assertIntBetween(value: Int, min: Int, max: Int, message: String): Int {
    if (value < min || value > max) {
      throw LuaException(String.format(message, "between $min and $max"))
    }
    return value
  }

  @JvmStatic
  fun IArguments.assertIntBetween(index: Int, min: Int, max: Int, message: String) =
    ArgumentExt.assertIntBetween(getInt(index), min, max, message)

  @JvmStatic
  fun assertDoubleBetween(value: Double, min: Double, max: Double, message: String): Double {
    if (value < min || value > max || value.isNaN()) {
      throw LuaException(String.format(message, "between $min and $max"))
    }
    return value
  }

  @JvmStatic
  fun IArguments.assertDoubleBetween(index: Int, min: Double, max: Double, message: String) =
    assertDoubleBetween(getFiniteDouble(index), min, max, message)

  @JvmStatic
  fun IArguments.assertStringLength(index: Int, min: Int, max: Int,
                                    message: String = "string length out of bounds (%s)"): String {
    val value = getString(index)
    ArgumentExt.assertIntBetween(value.length, min, max, message)
    return value
  }

  fun IArguments.optHand(index: Int): InteractionHand {
    return when (val hand = optString(index, "main")!!.lowercase()) {
      "main", "mainhand" -> InteractionHand.MAIN_HAND
      "off", "offhand" -> InteractionHand.OFF_HAND
      else -> throw LuaException("Unknown hand '$hand', expected 'main' or 'off'")
    }
  }

  fun IArguments.getItem(index: Int): Item {
    val name = getString(index)
    return Identifier.tryParse(name)?.let { BuiltInRegistries.ITEM.getOptional(it).orElse(null) }
      ?: throw LuaException("Unknown item '$name'")
  }

  private fun Map<*, *>.getFiniteDouble(key: Any): Double {
    val obj = this[key] ?: throw LuaException("Expected number for key $key, got nil")
    if (obj !is Number) throw badKey(obj, key.toString(), "number")

    val value = obj.toDouble()
    if (!value.isFinite()) throw badKey(obj, key.toString(), "number")

    return value
  }

  private fun badKey(obj: Any?, key: String, expected: String) =
    LuaException("Expected " + expected + " for key " + key + ", got " + LuaValues.getType(obj))
}
