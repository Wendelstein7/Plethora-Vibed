package io.sc3.plethora.gameplay.modules.scanner

import io.sc3.plethora.Plethora
import io.sc3.plethora.gameplay.modules.LevelableModuleItem
import io.sc3.plethora.gameplay.registry.PlethoraModules.SCANNER_M
import net.minecraft.resources.ResourceLocation

class ScannerModuleItem(settings: Properties) : LevelableModuleItem("scanner", settings) {
  private val cfg
    get() = Plethora.config.scanner

  override fun getModule(): ResourceLocation = SCANNER_M

  override val baseRange = cfg.radius
  override val maxRange  = cfg.maxRadius
  override val levelCost = cfg.scanLevelCost
}
