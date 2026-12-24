package wendelstein7.plethora.integration.vanilla.meta.block

import wendelstein7.plethora.api.meta.BaseMetaProvider
import wendelstein7.plethora.api.method.IPartialContext
import wendelstein7.plethora.api.reference.BlockReference
import wendelstein7.plethora.integration.vanilla.VanillaModules.DAYLIGHT_DETECTOR
import wendelstein7.plethora.integration.vanilla.method.DaylightSensorMethods

object BlockLightMeta : BaseMetaProvider<BlockReference>(
  description = "Provides the light level of blocks, if there is a daylight sensor module as well."
) {
  override fun getMeta(context: IPartialContext<BlockReference>): Map<String, *> {
    if (!context.modules.hasModule(DAYLIGHT_DETECTOR)) return emptyMap<String, Any>()

    val location = context.target.location
    val light = mutableMapOf("block" to DaylightSensorMethods.getBlockLight(location.world, location.pos))
    if (location.world.dimensionType().hasSkyLight()) {
      light["sky"] = DaylightSensorMethods.getSkyLight(location.world, location.pos)
    }
    return mapOf("light" to light)
  }
}
