package wendelstein7.plethora.gameplay.data.recipes

import wendelstein7.plethora.Plethora.ModId
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.RecipeSerializer

object ModRecipeSerializers {
  @JvmField
  val NEURAL_INTERFACE = register("neural_interface", NeuralInterfaceRecipe.SERIALIZER)
  @JvmField
  val SCANNER_MODULE_UPGRADE =
    register("scanner_module_upgrade", LevelableModuleRecipe.serializer(::ScannerModuleUpgradeRecipe))
  @JvmField
  val SENSOR_MODULE_UPGRADE =
    register("sensor_module_upgrade", LevelableModuleRecipe.serializer(::SensorModuleUpgradeRecipe))

  /** Registers the ingredients. Calling this also forces the recipe serializers to be registered. */
  @JvmStatic
  fun init() {
    CustomIngredientSerializer.register(IngredientEnchanted.Serializer)
    CustomIngredientSerializer.register(IngredientBrew.Serializer)
  }

  private fun <T : Recipe<*>> register(id: String, serializer: RecipeSerializer<T>): RecipeSerializer<T> =
    Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, ModId(id), serializer)
}
