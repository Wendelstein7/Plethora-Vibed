package io.sc3.plethora.gameplay.data.recipes

import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer
import net.minecraft.world.item.crafting.CraftingBookCategory
import net.minecraft.resources.ResourceLocation
import io.sc3.plethora.gameplay.registry.Registration.ModItems.SENSOR_MODULE

class SensorModuleUpgradeRecipe(
  id: ResourceLocation,
  category: CraftingBookCategory = CraftingBookCategory.MISC
) : LevelableModuleRecipe(id, category, SENSOR_MODULE) {
  override fun getSerializer() = recipeSerializer

  companion object {
    val recipeSerializer = SimpleCraftingRecipeSerializer(::SensorModuleUpgradeRecipe)
  }
}
