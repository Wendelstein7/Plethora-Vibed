package wendelstein7.plethora.gameplay.data.recipes

import wendelstein7.plethora.gameplay.registry.Registration.ModItems.SCANNER_MODULE

class ScannerModuleUpgradeRecipe : LevelableModuleRecipe(SCANNER_MODULE) {
  override fun getSerializer() = ModRecipeSerializers.SCANNER_MODULE_UPGRADE
}
