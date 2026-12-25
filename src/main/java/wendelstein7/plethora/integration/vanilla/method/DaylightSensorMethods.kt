package wendelstein7.plethora.integration.vanilla.method

import dan200.computercraft.api.lua.LuaException
import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.LightLayer
import wendelstein7.plethora.api.IWorldLocation
import wendelstein7.plethora.api.method.ContextKeys
import wendelstein7.plethora.api.method.FutureMethodResult
import wendelstein7.plethora.api.method.IUnbakedContext
import wendelstein7.plethora.api.module.IModuleContainer
import wendelstein7.plethora.api.module.SubtargetedModuleMethod
import wendelstein7.plethora.integration.vanilla.VanillaModules.DAYLIGHT_DETECTOR

object DaylightSensorMethods {
  val HAS_SKY = method("hasSky", "function():boolean -- Check whether this world has a sky.") { it.world.dimensionType().hasSkyLight() }

  val GET_SKY_LIGHT = method("getSkyLight", "function():integer -- Get the light level from the sky.") {
    if (!it.world.dimensionType().hasSkyLight()) throw LuaException("The world has no sky")
    getSkyLight(it.world, it.pos)
  }

  val GET_BLOCK_LIGHT = method("getBlockLight", "function():integer -- Get the light level from blocks nearby.") {
    getBlockLight(it.world, it.pos)
  }

  val GET_WEATHER = method("getWeather", "function():string -- Get the weather: \"clear\", \"rain\" or \"thunder\".") {
    val world = it.world
    if (world.isThundering) "thunder" else if (world.isRaining) "rain" else "clear"
  }

  /** The light from the sky, which gets less in the evening and when it rains. */
  fun getSkyLight(world: Level, pos: BlockPos) = (world.getBrightness(LightLayer.SKY, pos) - world.skyDarken).coerceAtLeast(0)

  fun getBlockLight(world: Level, pos: BlockPos) = world.getBrightness(LightLayer.BLOCK, pos)

  private fun method(name: String, doc: String, get: (IWorldLocation) -> Any) = SubtargetedModuleMethod.of(
    name, DAYLIGHT_DETECTOR, IWorldLocation::class.java, doc,
    { unbaked: IUnbakedContext<IModuleContainer>, _ ->
      FutureMethodResult.result(get(unbaked.bake().getContext(ContextKeys.ORIGIN, IWorldLocation::class.java)))
    }
  )
}
