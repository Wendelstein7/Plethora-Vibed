package wendelstein7.plethora.integration.vanilla.method

import net.minecraft.world.attribute.EnvironmentAttributes
import net.minecraft.world.level.Level
import wendelstein7.plethora.api.IWorldLocation
import wendelstein7.plethora.api.method.ContextKeys
import wendelstein7.plethora.api.method.FutureMethodResult
import wendelstein7.plethora.api.method.IUnbakedContext
import wendelstein7.plethora.api.module.IModuleContainer
import wendelstein7.plethora.api.module.SubtargetedModuleMethod
import wendelstein7.plethora.integration.vanilla.VanillaModules.CLOCK

object ClockMethods {
  private const val DAY = 24000L

  val GET_TIME = method("getTime", "function():integer -- Get the time of the day, in ticks.") { getTime(it.world) % DAY }

  val GET_DAY = method("getDay", "function():integer -- Get the number of days that have passed in this world.") { getTime(it.world) / DAY }

  val GET_CELESTIAL_ANGLE = method(
    "getCelestialAngle", "function():number -- Get the angle of the sun in degrees. It is 0 when right above you."
  ) { it.world.environmentAttributes().getValue(EnvironmentAttributes.SUN_ANGLE, it.loc).mod(360f) }

  val GET_MOON_PHASE = method("getMoonPhase", "function():integer -- Get the phase of the moon, from 0 to 7.") {
    it.world.environmentAttributes().getValue(EnvironmentAttributes.MOON_PHASE, it.loc).index()
  }

  /** Dimensions without a clock of their own, such as the Nether, use the one of the Overworld. */
  private fun getTime(world: Level) =
    if (world.dimensionType().defaultClock().isPresent) world.defaultClockTime else world.overworldClockTime

  private fun method(name: String, doc: String, get: (IWorldLocation) -> Any) = SubtargetedModuleMethod.of(
    name, CLOCK, IWorldLocation::class.java, doc,
    { unbaked: IUnbakedContext<IModuleContainer>, _ ->
      FutureMethodResult.result(get(unbaked.bake().getContext(ContextKeys.ORIGIN, IWorldLocation::class.java)))
    }
  )
}
