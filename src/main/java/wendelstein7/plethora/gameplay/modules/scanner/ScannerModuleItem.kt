package wendelstein7.plethora.gameplay.modules.scanner

import wendelstein7.plethora.Plethora
import wendelstein7.plethora.gameplay.modules.LevelableModuleItem
import wendelstein7.plethora.gameplay.registry.PlethoraModules.SCANNER_M
import net.minecraft.resources.Identifier

class ScannerModuleItem(settings: Properties) : LevelableModuleItem("scanner", settings) {
  private val cfg
    get() = Plethora.config.scanner

  override fun getModule(): Identifier = SCANNER_M

  override val baseRange = cfg.radius
  override val maxRange  = cfg.maxRadius
  override val levelCost = cfg.scanLevelCost
}
