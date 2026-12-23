package io.sc3.plethora.gameplay.data.recipes

import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer
import net.minecraft.world.item.crafting.CraftingBookCategory
import net.minecraft.resources.ResourceLocation
import io.sc3.plethora.gameplay.registry.Registration.ModItems.SCANNER_MODULE

class ScannerModuleUpgradeRecipe(
  id: ResourceLocation,
  category: CraftingBookCategory = CraftingBookCategory.MISC
) : LevelableModuleRecipe(id, category, SCANNER_MODULE) {
  override fun getSerializer() = recipeSerializer

  companion object {
    val recipeSerializer = SimpleCraftingRecipeSerializer(::ScannerModuleUpgradeRecipe)
  }
}
