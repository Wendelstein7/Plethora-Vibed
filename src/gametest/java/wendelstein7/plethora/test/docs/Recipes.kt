package wendelstein7.plethora.test.docs

import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.tags.ItemTags
import wendelstein7.plethora.api.module.ModuleHandlers
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.CraftingInput
import net.minecraft.world.item.crafting.CraftingRecipe
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay
import net.minecraft.world.item.crafting.display.SlotDisplay
import net.minecraft.world.item.crafting.display.SlotDisplayContext
import net.minecraft.world.item.enchantment.EnchantmentHelper
import net.minecraft.world.item.enchantment.EnchantmentInstance
import net.minecraft.world.item.enchantment.Enchantments

/** A slot of a crafting recipe: one item which works, and a description of everything which does. */
class RecipeSlot(val name: String, val stack: ItemStack) {
  companion object {
    val EMPTY = RecipeSlot("", ItemStack.EMPTY)
  }
}

/** A crafting recipe, with all nine slots of the grid. */
class RecipeDoc(val id: String, val shaped: Boolean, val slots: List<RecipeSlot>, val result: Item) {
  val picture get() = "images/recipes/$id.png"

  /** Craft this recipe in the same way as a crafting table, returning the result. */
  fun craft(level: ServerLevel): ItemStack {
    val input = CraftingInput.of(3, 3, slots.map { it.stack })
    return level.server.recipeManager.getRecipeFor(RecipeType.CRAFTING, input, level)
      .map { it.value().assemble(input) }.orElse(ItemStack.EMPTY)
  }

  companion object {
    /** All recipes of our mod, and of the modules which are items of Minecraft, as known by the game. */
    fun all(level: ServerLevel): List<RecipeDoc> = level.server.recipeManager.recipes
      .filter { it.value() is CraftingRecipe && (it.id().identifier().namespace == "plethora" || it.id().identifier() in VANILLA) }
      .map { read(level, it.id().identifier().path, it.value() as CraftingRecipe) }.sortedBy { it.id }

    /** These recipes have the same name as their item. */
    private val VANILLA = ModuleHandlers.getRegisteredItems().map { BuiltInRegistries.ITEM.getKey(it) }.toSet()

    private fun read(level: ServerLevel, id: String, recipe: CraftingRecipe): RecipeDoc {
      val display = recipe.display().single()
      val context = SlotDisplayContext.fromLevel(level)
      fun slot(display: SlotDisplay) = slot(level, display.resolveForStacks(context))
      val result = { it: SlotDisplay -> it.resolveForFirstStack(context).item }

      return when (display) {
        is ShapedCraftingRecipeDisplay -> {
          val slots = List(9) { i ->
            val x = i % 3; val y = i / 3
            if (x < display.width() && y < display.height()) slot(display.ingredients()[y * display.width() + x]) else RecipeSlot.EMPTY
          }
          RecipeDoc(id, true, slots, result(display.result()))
        }
        is ShapelessCraftingRecipeDisplay -> {
          val slots = display.ingredients().map(::slot)
          RecipeDoc(id, false, slots + List(9 - slots.size) { RecipeSlot.EMPTY }, result(display.result()))
        }
        else -> throw IllegalArgumentException("Recipe $id is of an unknown kind")
      }
    }

    private fun slot(level: ServerLevel, options: List<ItemStack>): RecipeSlot {
      val items = options.filter { !it.isEmpty }
      if (items.isEmpty()) return RecipeSlot.EMPTY

      // The simplest item has the shortest name, such as glass rather than red stained glass
      val stack = items.minBy { it.item.toString().length }
      return when {
        stack.item === Items.ENCHANTED_BOOK || items.any { it.item === Items.ENCHANTED_BOOK } -> {
          val flame = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FLAME)
          RecipeSlot("Book, weapon or tool with Flame or Fire Aspect", EnchantmentHelper.createBook(EnchantmentInstance(flame, 1)))
        }
        items.all { it.has(DataComponents.POTION_CONTENTS) } -> RecipeSlot("Any ${stack.hoverName.string.lowercase()}", stack)
        items.all { it.`is`(ItemTags.PLANKS) } -> RecipeSlot("Any planks", stack)
        items.all { it.`is`(ItemTags.WOODEN_SLABS) } -> RecipeSlot("Any wooden slab", stack)
        items.size == 1 -> RecipeSlot(stack.hoverName.string, stack)
        else -> RecipeSlot("Any ${stack.hoverName.string.lowercase()}", stack)
      }
    }
  }
}
