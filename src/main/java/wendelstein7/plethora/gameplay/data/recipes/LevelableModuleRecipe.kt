package wendelstein7.plethora.gameplay.data.recipes

import com.mojang.serialization.MapCodec
import wendelstein7.plethora.gameplay.modules.LevelableModuleItem
import wendelstein7.plethora.gameplay.registry.ModDataComponents.MODULE_LEVEL
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ItemStackTemplate
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.CraftingBookCategory
import net.minecraft.world.item.crafting.CraftingInput
import net.minecraft.world.item.crafting.CraftingRecipe
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.item.crafting.ShapelessRecipe

/** Increases the level of a module, by crafting it with a nether star and a netherite ingot. */
abstract class LevelableModuleRecipe(
  private val module: LevelableModuleItem
) : ShapelessRecipe(
  Recipe.CommonInfo(true),
  CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, ""),
  // Only used to display the recipe, see assemble for the actual result.
  ItemStackTemplate(module),
  listOf(Ingredient.of(module), Ingredient.of(Items.NETHER_STAR), Ingredient.of(Items.NETHERITE_INGOT))
) {
  override fun assemble(input: CraftingInput): ItemStack {
    for (i in 0 until input.size()) {
      val stack = input.getItem(i)
      if (stack.item !== module) continue

      // Only increment the level if the module is not already at the max - i.e. only if the effective radius is
      // different to before
      val newLevel = LevelableModuleItem.getLevel(stack) + 1
      val oldRange = LevelableModuleItem.getEffectiveRange(stack)
      val newRange = LevelableModuleItem.getEffectiveRange(stack, newLevel)
      if (oldRange == newRange) return ItemStack.EMPTY

      return stack.copyWithCount(1).also { it.set(MODULE_LEVEL, newLevel) }
    }

    return ItemStack.EMPTY
  }

  companion object {
    /** These recipes have no properties, so all instances are the same. */
    fun <T : LevelableModuleRecipe> serializer(factory: () -> T): RecipeSerializer<ShapelessRecipe> {
      val recipe: ShapelessRecipe by lazy(factory)
      return RecipeSerializer(
        MapCodec.unit { recipe },
        StreamCodec.of<RegistryFriendlyByteBuf, ShapelessRecipe>({ _, _ -> }, { recipe })
      )
    }
  }
}
