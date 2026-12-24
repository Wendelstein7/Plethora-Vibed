package wendelstein7.plethora.gameplay.data

import dan200.computercraft.api.ComputerCraftTags
import dan200.computercraft.shared.ModRegistry
import dan200.computercraft.shared.recipe.RecipeProperties
import dan200.computercraft.shared.recipe.ShapedRecipeSpec
import wendelstein7.plethora.Plethora.ModId
import wendelstein7.plethora.gameplay.data.recipes.IngredientBrew
import wendelstein7.plethora.gameplay.data.recipes.IngredientEnchanted
import wendelstein7.plethora.gameplay.data.recipes.NeuralInterfaceRecipe
import wendelstein7.plethora.gameplay.data.recipes.ScannerModuleUpgradeRecipe
import wendelstein7.plethora.gameplay.data.recipes.SensorModuleUpgradeRecipe
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider
import net.fabricmc.fabric.api.recipe.v1.ingredient.DefaultCustomIngredients
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags
import net.minecraft.advancements.Advancement
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.recipes.RecipeBuilder
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.data.recipes.RecipeProvider
import net.minecraft.data.recipes.RecipeUnlockAdvancementBuilder
import net.minecraft.data.recipes.SpecialRecipeBuilder
import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.resources.ResourceKey
import net.minecraft.tags.TagKey
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStackTemplate
import net.minecraft.world.item.Items
import net.minecraft.world.item.alchemy.Potions
import net.minecraft.world.item.crafting.CraftingBookCategory
import net.minecraft.world.item.crafting.CraftingRecipe
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.ShapedRecipePattern
import net.minecraft.world.item.enchantment.Enchantments
import java.util.concurrent.CompletableFuture

class RecipeGenerator(
  out: FabricPackOutput,
  registries: CompletableFuture<HolderLookup.Provider>
) : FabricRecipeProvider(out, registries) {
  override fun createRecipeProvider(
    registries: HolderLookup.Provider,
    recipes: BootstrapContext<Recipe<*>>,
    advancements: BootstrapContext<Advancement>
  ): RecipeProvider = Recipes(recipes, advancements)
}

private class Recipes(
  recipes: BootstrapContext<Recipe<*>>,
  advancements: BootstrapContext<Advancement>
) : RecipeProvider(recipes, advancements) {
  private val items = output.lookup(Registries.ITEM)

  override fun buildRecipes() {
    buildMiscRecipes()
    buildModuleRecipes()
  }

  private fun buildMiscRecipes() {
    // Manipulator Mark I
    shaped(RecipeCategory.MISC, ModItems.MANIPULATOR_MARK_1)
      .pattern("GCG")
      .pattern("RMR")
      .pattern("III")
      .define('C', ConventionalItemTags.GOLD_INGOTS)
      .define('G', ConventionalItemTags.GLASS_BLOCKS)
      .define('I', ConventionalItemTags.IRON_INGOTS)
      .define('M', ModRegistry.Items.CABLE.get())
      .define('R', ConventionalItemTags.REDSTONE_DUSTS)
      .hasComputer()
      .save(output)

    // Manipulator Mark II
    shaped(RecipeCategory.MISC, ModItems.MANIPULATOR_MARK_2)
      .pattern("CCC")
      .pattern("RMR")
      .pattern("III")
      .define('C', ConventionalItemTags.GOLD_INGOTS)
      .define('I', ConventionalItemTags.IRON_INGOTS)
      .define('M', ModItems.MANIPULATOR_MARK_1)
      .define('R', ConventionalItemTags.REDSTONE_DUSTS)
      .hasComputer()
      .save(output)

    // Neural Connector
    shaped(RecipeCategory.MISC, ModItems.NEURAL_CONNECTOR)
      .pattern("  R")
      .pattern("IIR")
      .pattern("IEI")
      .define('E', Items.ENDER_PEARL)
      .define('I', ConventionalItemTags.IRON_INGOTS)
      .define('R', ConventionalItemTags.REDSTONE_DUSTS)
      .hasComputer()
      .save(output)

    // Neural Interface
    buildNeuralInterfaceRecipe()

    // Redstone Integrator
    shaped(RecipeCategory.MISC, ModItems.REDSTONE_INTEGRATOR)
      .pattern("SRS")
      .pattern("RCR")
      .pattern("SRS")
      .define('S', Items.STONE)
      .define('C', ModRegistry.Items.CABLE.get())
      .define('R', ConventionalItemTags.REDSTONE_DUSTS)
      .hasComputer()
      .save(output)
  }

  private fun buildNeuralInterfaceRecipe() {
    val pattern = ShapedRecipePattern.of(
      mapOf(
        'G' to tagged(ConventionalItemTags.GOLD_INGOTS),
        'I' to tagged(ConventionalItemTags.IRON_INGOTS),
        'R' to tagged(ConventionalItemTags.REDSTONE_DUSTS),
        'M' to tagged(ComputerCraftTags.Items.WIRED_MODEM),
        'P' to Ingredient.of(ModRegistry.Items.POCKET_COMPUTER_ADVANCED.get()),
      ),
      listOf(
        "  G",
        "IPR",
        " GM",
      )
    )

    val properties = RecipeProperties(
      CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, ""), Recipe.CommonInfo(true)
    )
    val spec = ShapedRecipeSpec(properties, pattern, ItemStackTemplate(ModItems.NEURAL_INTERFACE))

    val key = ResourceKey.create(Registries.RECIPE, ModId("neural_interface"))
    val advancement = RecipeUnlockAdvancementBuilder()
    computers.forEach { (name, item) -> advancement.unlockedBy(name, has(item)) }
    output.accept(key, NeuralInterfaceRecipe(spec), advancement.build(output, key, RecipeCategory.MISC))
  }

  private fun buildModuleRecipes() {
    // Overlay Glasses
    shaped(RecipeCategory.MISC, ModItems.GLASSES_MODULE)
      .pattern("MIM")
      .pattern("GGG")
      .pattern("IAI")
      .define('A', Items.IRON_HELMET)
      .define('G', ModRegistry.Items.MONITOR_ADVANCED.get())
      .define('I', ConventionalItemTags.IRON_INGOTS)
      .define('M', ModRegistry.Items.WIRELESS_MODEM_NORMAL.get())
      .hasModuleHandler()
      .save(output)

    // Introspection Module
    shaped(RecipeCategory.MISC, ModItems.INTROSPECTION_MODULE)
      .pattern("GCG")
      .pattern("CHC")
      .pattern("GCG")
      .define('C', Items.ENDER_CHEST)
      .define('G', ConventionalItemTags.GOLD_INGOTS)
      .define('H', Items.DIAMOND_HELMET)
      .hasModuleHandler()
      .save(output)

    // Keyboard
    shaped(RecipeCategory.MISC, ModItems.KEYBOARD_MODULE)
      .pattern("  C")
      .pattern("SSI")
      .pattern("SSS")
      .define('C', ModRegistry.Items.CABLE.get())
      .define('I', ConventionalItemTags.IRON_INGOTS)
      .define('S', Items.STONE)
      .hasModuleHandler()
      .save(output)

    // Block Scanner
    shaped(RecipeCategory.MISC, ModItems.SCANNER_MODULE)
      .pattern("EDE")
      .pattern("IOI")
      .pattern("III")
      .define('D', Items.DIRT)
      .define('E', Items.ENDER_EYE)
      .define('I', ConventionalItemTags.IRON_INGOTS)
      .define('O', Items.OBSERVER)
      .hasModuleHandler()
      .save(output)

    // Entity Sensor
    shaped(RecipeCategory.MISC, ModItems.SENSOR_MODULE)
      .pattern("ERE")
      .pattern("IOI")
      .pattern("III")
      .define('E', Items.ENDER_EYE)
      .define('I', ConventionalItemTags.IRON_INGOTS)
      .define('O', Items.OBSERVER)
      .define('R', Items.ROTTEN_FLESH)
      .hasModuleHandler()
      .save(output)

    // Kinetic Augment
    shaped(RecipeCategory.MISC, ModItems.KINETIC_MODULE)
      .pattern("RGR")
      .pattern("PBP")
      .pattern("RGR")
      .define('R', ConventionalItemTags.REDSTONE_DUSTS)
      .define('G', ConventionalItemTags.GOLD_INGOTS)
      .define('P', Items.PISTON)
      .define('B', IngredientBrew(MobEffects.JUMP_BOOST, Potions.LEAPING).toVanilla())
      .hasModuleHandler()
      .save(output)

    // Frickin' Laser Beam
    val enchantments = output.lookup(Registries.ENCHANTMENT)
    shaped(RecipeCategory.MISC, ModItems.LASER_MODULE)
      .pattern("III")
      .pattern("GDF")
      .pattern("  I")
      .define('I', ConventionalItemTags.IRON_INGOTS)
      .define('G', ConventionalItemTags.GLASS_BLOCKS)
      .define('D', ConventionalItemTags.DIAMOND_GEMS)
      .define(
        'F', DefaultCustomIngredients.any(
          IngredientEnchanted(enchantments.getOrThrow(Enchantments.FLAME), 1).toVanilla(),
          IngredientEnchanted(enchantments.getOrThrow(Enchantments.FIRE_ASPECT), 1).toVanilla()
        )
      )
      .hasModuleHandler()
      .save(output)

    // Module Upgrades
    SpecialRecipeBuilder.special(::ScannerModuleUpgradeRecipe)
      .unlockedBy("has_scanner", has(ModItems.SCANNER_MODULE))
      .save(output, ModId("scanner_module_upgrade").toString())

    SpecialRecipeBuilder.special(::SensorModuleUpgradeRecipe)
      .unlockedBy("has_sensor", has(ModItems.SENSOR_MODULE))
      .save(output, ModId("sensor_module_upgrade").toString())
  }

  private fun tagged(tag: TagKey<Item>): Ingredient = Ingredient.of(items.getOrThrow(tag))

  private val computers = mapOf(
    "has_computer_normal"   to ModRegistry.Items.COMPUTER_NORMAL.get(),
    "has_computer_advanced" to ModRegistry.Items.COMPUTER_ADVANCED.get(),
    "has_turtle_normal"     to ModRegistry.Items.TURTLE_NORMAL.get(),
    "has_turtle_advanced"   to ModRegistry.Items.TURTLE_ADVANCED.get(),
    "has_pocket_normal"     to ModRegistry.Items.POCKET_COMPUTER_NORMAL.get(),
    "has_pocket_advanced"   to ModRegistry.Items.POCKET_COMPUTER_ADVANCED.get(),
  )

  private val moduleHandlers = mapOf(
    "has_manipulator_mark_1" to ModItems.MANIPULATOR_MARK_1,
    "has_manipulator_mark_2" to ModItems.MANIPULATOR_MARK_2,
    "has_neural_interface"   to ModItems.NEURAL_INTERFACE
  )

  private fun RecipeBuilder.hasComputer() = apply {
    computers.forEach { (name, item) -> unlockedBy(name, has(item)) }
  }

  private fun RecipeBuilder.hasModuleHandler() = apply {
    moduleHandlers.forEach { (name, item) -> unlockedBy(name, has(item)) }
  }
}
