package io.sc3.plethora.gameplay.data.recipes

import io.sc3.plethora.gameplay.data.recipes.handlers.RecipeHandlers.RECIPE_HANDLERS
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider
import net.minecraft.advancements.critereon.InventoryChangeTrigger
import net.minecraft.data.recipes.FinishedRecipe
import net.minecraft.world.level.ItemLike
import java.util.function.Consumer

class RecipeGenerator(out: FabricDataOutput) : FabricRecipeProvider(out) {
  override fun buildRecipes(exporter: Consumer<FinishedRecipe>) {
    RECIPE_HANDLERS.forEach { it.generateRecipes(exporter) }
  }
}

fun inventoryChange(vararg items: ItemLike): InventoryChangeTrigger.TriggerInstance =
  InventoryChangeTrigger.TriggerInstance.hasItems(*items)
