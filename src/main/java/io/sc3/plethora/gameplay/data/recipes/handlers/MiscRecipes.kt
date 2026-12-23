package io.sc3.plethora.gameplay.data.recipes.handlers

import dan200.computercraft.api.ComputerCraftTags
import dan200.computercraft.shared.ModRegistry
import io.sc3.library.recipe.BetterComplexRecipeJsonBuilder
import io.sc3.library.recipe.RecipeHandler
import io.sc3.library.recipe.offerTo
import io.sc3.plethora.Plethora.ModId
import io.sc3.plethora.gameplay.data.recipes.NeuralInterfaceRecipe
import io.sc3.plethora.gameplay.data.recipes.inventoryChange
import io.sc3.plethora.gameplay.registry.Registration.ModItems
import net.fabricmc.fabric.api.tag.convention.v1.ConventionalItemTags
import net.minecraft.data.recipes.RecipeBuilder
import net.minecraft.data.recipes.FinishedRecipe
import net.minecraft.data.recipes.ShapedRecipeBuilder
import net.minecraft.world.item.Items
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.core.registries.BuiltInRegistries.RECIPE_SERIALIZER
import net.minecraft.core.Registry.register
import java.util.function.Consumer

object MiscRecipes : RecipeHandler {
  override fun registerSerializers() {
    register(RECIPE_SERIALIZER, ModId("neural_interface"), NeuralInterfaceRecipe.Serializer)
  }

  override fun generateRecipes(exporter: Consumer<FinishedRecipe>) {
    // Manipulator Mark I
    ShapedRecipeBuilder
      .shaped(RecipeCategory.MISC, ModItems.MANIPULATOR_MARK_1)
      .pattern("GCG")
      .pattern("RMR")
      .pattern("III")
      .define('C', ConventionalItemTags.GOLD_INGOTS)
      .define('G', ConventionalItemTags.GLASS_BLOCKS)
      .define('I', ConventionalItemTags.IRON_INGOTS)
      .define('M', ModRegistry.Items.CABLE.get())
      .define('R', ConventionalItemTags.REDSTONE_DUSTS)
      .hasComputer()
      .save(exporter)

    // Manipulator Mark II
    ShapedRecipeBuilder
      .shaped(RecipeCategory.MISC, ModItems.MANIPULATOR_MARK_2)
      .pattern("CCC")
      .pattern("RMR")
      .pattern("III")
      .define('C', ConventionalItemTags.GOLD_INGOTS)
      .define('I', ConventionalItemTags.IRON_INGOTS)
      .define('M', ModItems.MANIPULATOR_MARK_1)
      .define('R', ConventionalItemTags.REDSTONE_DUSTS)
      .hasComputer()
      .save(exporter)

    // Neural Connector
    ShapedRecipeBuilder
      .shaped(RecipeCategory.MISC, ModItems.NEURAL_CONNECTOR)
      .pattern("  R")
      .pattern("IIR")
      .pattern("IEI")
      .define('E', Items.ENDER_PEARL)
      .define('I', ConventionalItemTags.IRON_INGOTS)
      .define('R', ConventionalItemTags.REDSTONE_DUSTS)
      .hasComputer()
      .save(exporter)

    // Neural Interface
    ShapedRecipeBuilder
      .shaped(RecipeCategory.MISC, ModItems.NEURAL_INTERFACE)
      .pattern("  G")
      .pattern("IPR")
      .pattern(" GM")
      .define('G', ConventionalItemTags.GOLD_INGOTS)
      .define('I', ConventionalItemTags.IRON_INGOTS)
      .define('R', ConventionalItemTags.REDSTONE_DUSTS)
      .define('M', ComputerCraftTags.Items.WIRED_MODEM)
      .define('P', ModRegistry.Items.POCKET_COMPUTER_ADVANCED.get())
      .hasComputer()
      .offerTo(exporter, NeuralInterfaceRecipe.Serializer)

    // Redstone Integrator
    ShapedRecipeBuilder
      .shaped(RecipeCategory.MISC, ModItems.REDSTONE_INTEGRATOR)
      .pattern("SRS")
      .pattern("RCR")
      .pattern("SRS")
      .define('S', Items.STONE)
      .define('C', ModRegistry.Items.CABLE.get())
      .define('R', ConventionalItemTags.REDSTONE_DUSTS)
      .hasComputer()
      .save(exporter)
  }

  private val computerCriteria = lazy {
    mapOf(
      "has_computer_normal" to inventoryChange(ModRegistry.Items.COMPUTER_NORMAL.get()),
      "has_computer_advanced" to inventoryChange(ModRegistry.Items.COMPUTER_ADVANCED.get()),
      "has_turtle_normal" to inventoryChange(ModRegistry.Items.TURTLE_NORMAL.get()),
      "has_turtle_advanced" to inventoryChange(ModRegistry.Items.TURTLE_ADVANCED.get()),
      "has_pocket_normal" to inventoryChange(ModRegistry.Items.POCKET_COMPUTER_NORMAL.get()),
      "has_pocket_advanced" to inventoryChange(ModRegistry.Items.POCKET_COMPUTER_ADVANCED.get()),
    )
  }

  private fun RecipeBuilder.hasComputer() = apply {
    computerCriteria.value.forEach { unlockedBy(it.key, it.value) }
  }

  private fun BetterComplexRecipeJsonBuilder<*>.hasComputer() = apply {
    computerCriteria.value.forEach { criterion(it.key, it.value) }
  }
}
