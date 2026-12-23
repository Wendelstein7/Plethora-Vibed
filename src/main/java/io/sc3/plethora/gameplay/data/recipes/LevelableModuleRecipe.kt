package io.sc3.plethora.gameplay.data.recipes

import io.sc3.plethora.gameplay.modules.LevelableModuleItem
import net.minecraft.world.inventory.CraftingContainer
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.Ingredient.of
import net.minecraft.world.item.crafting.ShapelessRecipe
import net.minecraft.world.item.crafting.CraftingBookCategory
import net.minecraft.core.RegistryAccess
import net.minecraft.resources.ResourceLocation
import net.minecraft.core.NonNullList

abstract class LevelableModuleRecipe(
  id: ResourceLocation,
  category: CraftingBookCategory = CraftingBookCategory.MISC,
  val module: LevelableModuleItem
) : ShapelessRecipe(
  id, "", category, ItemStack(module), NonNullList.of(
    Ingredient.EMPTY, // Defaulted item
    of(module), // Module to be upgraded
    of(Items.NETHER_STAR),
    of(Items.NETHERITE_INGOT)
  )
) {
  override fun assemble(inv: CraftingContainer, manager: RegistryAccess): ItemStack {
    val output = getResultItem(manager)

    for (i in 0 until inv.getContainerSize()) {
      val stack: ItemStack = inv.getItem(i)
      if (stack.item !is LevelableModuleItem || stack.item !== output.item) {
        continue
      }

      val result = stack.copyWithCount(1)

      // Only increment the level if the module is not already at the max - i.e. only if the effective radius is
      // different to before
      val oldLevel = LevelableModuleItem.getLevel(stack)
      val oldRange = LevelableModuleItem.getEffectiveRange(stack)
      val newRange = LevelableModuleItem.getEffectiveRange(stack, oldLevel + 1)
      if (oldRange == newRange) return ItemStack.EMPTY

      // Increment the level by updating the NBT of the result item
      val tag = result.orCreateTag
      tag.putInt("level", oldLevel + 1)
      return result
    }

    return output.copy()
  }

  override fun isSpecial() = false
}
