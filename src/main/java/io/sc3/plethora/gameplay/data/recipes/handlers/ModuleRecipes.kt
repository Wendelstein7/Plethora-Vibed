package io.sc3.plethora.gameplay.data.recipes.handlers

import dan200.computercraft.shared.ModRegistry
import io.sc3.library.recipe.BetterComplexRecipeJsonBuilder
import io.sc3.library.recipe.IngredientBrew
import io.sc3.library.recipe.IngredientEnchanted
import io.sc3.library.recipe.RecipeHandler
import io.sc3.plethora.Plethora.ModId
import io.sc3.plethora.gameplay.data.recipes.*
import io.sc3.plethora.gameplay.registry.Registration.ModItems
import net.fabricmc.fabric.api.recipe.v1.ingredient.DefaultCustomIngredients
import net.fabricmc.fabric.api.tag.convention.v1.ConventionalItemTags
import net.minecraft.data.recipes.RecipeBuilder
import net.minecraft.data.recipes.FinishedRecipe
import net.minecraft.data.recipes.RecipeProvider
import net.minecraft.data.recipes.ShapedRecipeBuilder
import net.minecraft.world.item.enchantment.Enchantments
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.item.Items
import net.minecraft.world.item.alchemy.Potions
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.core.registries.BuiltInRegistries.RECIPE_SERIALIZER
import net.minecraft.core.Registry.register
import java.util.function.Consumer

object ModuleRecipes : RecipeHandler {
  override fun registerSerializers() {
    register(RECIPE_SERIALIZER, ModId("scanner_module_upgrade"), ScannerModuleUpgradeRecipe.recipeSerializer)
    register(RECIPE_SERIALIZER, ModId("sensor_module_upgrade"), SensorModuleUpgradeRecipe.recipeSerializer)
  }

  override fun generateRecipes(exporter: Consumer<FinishedRecipe>) {
    // Overlay Glasses
    ShapedRecipeBuilder
      .shaped(RecipeCategory.MISC, ModItems.GLASSES_MODULE)
      .pattern("MIM")
      .pattern("GGG")
      .pattern("IAI")
      .define('A', Items.IRON_HELMET)
      .define('G', ModRegistry.Items.MONITOR_ADVANCED.get())
      .define('I', ConventionalItemTags.IRON_INGOTS)
      .define('M', ModRegistry.Items.WIRELESS_MODEM_NORMAL.get())
      .hasModuleHandler()
      .save(exporter)

    // Introspection Module
    ShapedRecipeBuilder
      .shaped(RecipeCategory.MISC, ModItems.INTROSPECTION_MODULE)
      .pattern("GCG")
      .pattern("CHC")
      .pattern("GCG")
      .define('C', Items.ENDER_CHEST)
      .define('G', ConventionalItemTags.GOLD_INGOTS)
      .define('H', Items.DIAMOND_HELMET)
      .hasModuleHandler()
      .save(exporter)

    // Keyboard
    ShapedRecipeBuilder
      .shaped(RecipeCategory.MISC, ModItems.KEYBOARD_MODULE)
      .pattern("  C")
      .pattern("SSI")
      .pattern("SSS")
      .define('C', ModRegistry.Items.CABLE.get())
      .define('I', ConventionalItemTags.IRON_INGOTS)
      .define('S', Items.STONE)
      .hasModuleHandler()
      .save(exporter)

    // Block Scanner
    ShapedRecipeBuilder
      .shaped(RecipeCategory.MISC, ModItems.SCANNER_MODULE)
      .pattern("EDE")
      .pattern("IOI")
      .pattern("III")
      .define('D', Items.DIRT)
      .define('E', Items.ENDER_EYE)
      .define('I', ConventionalItemTags.IRON_INGOTS)
      .define('O', Items.OBSERVER)
      .hasModuleHandler()
      .save(exporter)

    // Entity Sensor
    ShapedRecipeBuilder
      .shaped(RecipeCategory.MISC, ModItems.SENSOR_MODULE)
      .pattern("ERE")
      .pattern("IOI")
      .pattern("III")
      .define('E', Items.ENDER_EYE)
      .define('I', ConventionalItemTags.IRON_INGOTS)
      .define('O', Items.OBSERVER)
      .define('R', Items.ROTTEN_FLESH)
      .hasModuleHandler()
      .save(exporter)

    // Kinetic Augment
    ShapedRecipeBuilder
      .shaped(RecipeCategory.MISC, ModItems.KINETIC_MODULE)
      .pattern("RGR")
      .pattern("PBP")
      .pattern("RGR")
      .define('R', ConventionalItemTags.REDSTONE_DUSTS)
      .define('G', ConventionalItemTags.GOLD_INGOTS)
      .define('P', Items.PISTON)
      .define('B', IngredientBrew(MobEffects.JUMP, Potions.LEAPING).toVanilla())
      .hasModuleHandler()
      .save(exporter)

    // Frickin' Laser Beam
    ShapedRecipeBuilder
      .shaped(RecipeCategory.MISC, ModItems.LASER_MODULE)
      .pattern("III")
      .pattern("GDF")
      .pattern("  I")
      .define('I', ConventionalItemTags.IRON_INGOTS)
      .define('G', ConventionalItemTags.GLASS_BLOCKS)
      .define('D', ConventionalItemTags.DIAMONDS)
      .define(
        'F', DefaultCustomIngredients.any(
          IngredientEnchanted(Enchantments.FLAMING_ARROWS, 1).toVanilla(),
          IngredientEnchanted(Enchantments.FIRE_ASPECT, 1).toVanilla()
        )
      )
      .hasModuleHandler()
      .save(exporter)

    // Module Upgrades
    BetterComplexRecipeJsonBuilder(ModItems.SCANNER_MODULE, ScannerModuleUpgradeRecipe.recipeSerializer)
      .criterion("has_scanner", RecipeProvider.has(ModItems.SCANNER_MODULE))
      .offerTo(exporter, ModId("scanner_module_upgrade"))

    BetterComplexRecipeJsonBuilder(ModItems.SENSOR_MODULE, SensorModuleUpgradeRecipe.recipeSerializer)
      .criterion("has_sensor", RecipeProvider.has(ModItems.SENSOR_MODULE))
      .offerTo(exporter, ModId("sensor_module_upgrade"))
  }

  private val moduleHandlerCriteria = mapOf(
    "has_manipulator_mark_1" to inventoryChange(ModItems.MANIPULATOR_MARK_1),
    "has_manipulator_mark_2" to inventoryChange(ModItems.MANIPULATOR_MARK_2),
    "has_neural_interface"   to inventoryChange(ModItems.NEURAL_INTERFACE)
  )

  private fun RecipeBuilder.hasModuleHandler() = apply {
    moduleHandlerCriteria.forEach { unlockedBy(it.key, it.value) }
  }

  private fun BetterComplexRecipeJsonBuilder<*>.hasModuleHandler() = apply {
    moduleHandlerCriteria.forEach { criterion(it.key, it.value) }
  }
}
