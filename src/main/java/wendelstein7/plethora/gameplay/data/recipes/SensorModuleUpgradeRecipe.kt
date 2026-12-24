package wendelstein7.plethora.gameplay.data.recipes

import wendelstein7.plethora.gameplay.registry.Registration.ModItems.SENSOR_MODULE

class SensorModuleUpgradeRecipe : LevelableModuleRecipe(SENSOR_MODULE) {
  override fun getSerializer() = ModRecipeSerializers.SENSOR_MODULE_UPGRADE
}
