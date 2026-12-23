package io.sc3.plethora.gameplay.data.recipes

import io.sc3.plethora.gameplay.registry.Registration.ModItems.SCANNER_MODULE

class ScannerModuleUpgradeRecipe : LevelableModuleRecipe(SCANNER_MODULE) {
  override fun getSerializer() = ModRecipeSerializers.SCANNER_MODULE_UPGRADE
}
