package io.sc3.plethora.gameplay.data.recipes

import io.sc3.plethora.gameplay.registry.Registration.ModItems.SENSOR_MODULE

class SensorModuleUpgradeRecipe : LevelableModuleRecipe(SENSOR_MODULE) {
  override fun getSerializer() = ModRecipeSerializers.SENSOR_MODULE_UPGRADE
}
