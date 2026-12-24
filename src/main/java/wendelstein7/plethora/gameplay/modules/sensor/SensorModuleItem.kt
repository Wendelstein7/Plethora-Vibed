package wendelstein7.plethora.gameplay.modules.sensor

import wendelstein7.plethora.Plethora
import wendelstein7.plethora.gameplay.modules.LevelableModuleItem
import wendelstein7.plethora.gameplay.registry.PlethoraModules.SENSOR_M
import net.minecraft.resources.Identifier

class SensorModuleItem(settings: Properties) : LevelableModuleItem("sensor", settings) {
  private val cfg
    get() = Plethora.config.sensor

  override fun getModule(): Identifier = SENSOR_M

  override val baseRange = cfg.radius
  override val maxRange  = cfg.maxRadius
  override val levelCost = cfg.senseLevelCost
}
