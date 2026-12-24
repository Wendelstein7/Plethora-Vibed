package io.sc3.plethora.test.docs

import io.sc3.plethora.gameplay.modules.ModuleItem
import io.sc3.plethora.gameplay.registry.Registration.ModItems
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack

/** Writes the parts of a page about an item which come from the game: its recipes, and what it does in each place. */
class ItemPages(recipes: List<RecipeDoc>, private val uses: Map<Pair<Place, ModuleItem>, ModuleUse>) {
  private val recipes = recipes.groupBy { it.result }
  val all = BuiltInRegistries.ITEM.filter { BuiltInRegistries.ITEM.getKey(it).namespace == "plethora" }.toSet()

  /** Write the start of a section, which is followed by our notes. */
  fun section(out: StringBuilder, item: Item, title: String) {
    when (title) {
      "Features" -> out.details(item)
      "Crafting" -> recipes[item]?.forEach { out.recipe(it) } ?: throw IllegalArgumentException("$item has no recipe")
      "Where it fits" -> if (item is ModuleItem) out.places(item)
      "Lua methods" -> when (item) {
        ModItems.NEURAL_INTERFACE -> out.modules(Place.NEURAL_INTERFACE)
        ModItems.MANIPULATOR_MARK_1, ModItems.MANIPULATOR_MARK_2 -> out.modules(Place.MANIPULATOR)
      }
    }
  }

  private fun StringBuilder.details(item: Item) {
    appendLine("| | |\n| --- | --- |")
    appendLine("| Name of the item | `${BuiltInRegistries.ITEM.getKey(item)}` |")
    if (item is ModuleItem) appendLine("| Name of the module | `${item.module}` |")
    appendLine("| Stacks up to | ${ItemStack(item).maxStackSize} |\n")
  }

  private fun StringBuilder.recipe(recipe: RecipeDoc) {
    val used = recipe.slots.filter { it.name.isNotEmpty() }
    if (!recipe.shaped) {
      appendLine("Anywhere in the grid:\n")
      used.forEach { appendLine("- ${it.name}") }
      appendLine()
    }

    appendLine("![Recipe: ${used.map { it.name }.distinct().joinToString(", ")}](../public/${recipe.picture})\n")
    if (recipe.shaped) {
      appendLine("| | | |\n| :---: | :---: | :---: |")
      recipe.slots.chunked(3).forEach { row -> appendLine("| ${row.joinToString(" | ") { it.name }} |".replace("  ", " ")) }
      appendLine()
    }
  }

  private fun StringBuilder.places(module: ModuleItem) {
    appendLine("| Place | Slot | What it adds |\n| --- | --- | --- |")
    for (place in Place.entries) {
      val use = uses.getValue(place to module)
      appendLine("| ${place.title} | ${if (use.fits) place.slot else "Does not fit"} | ${added(use, "").ifEmpty { if (use.fits) "Nothing" else "" }} |")
    }
    appendLine()
  }

  /** What each module adds to a place. */
  private fun StringBuilder.modules(place: Place) {
    appendLine("| Module | What it adds |\n| --- | --- |")
    for (module in ItemFacts.MODULES) {
      val page = "../items/${module.module.path}.md"
      val added = added(uses.getValue(place to module), page)
      appendLine("| [${name(module)}]($page) | ${added.ifEmpty { "Nothing" }} |")
    }
    appendLine()
  }

  /** What a module adds, with links to the page which explains it. */
  private fun added(use: ModuleUse, page: String): String {
    val methods = (use.methods - GENERAL).sorted().map { "[`$it`]($page#${it.lowercase()})" }
    return (methods + if (use.events) listOf("[Events]($page#events) for the keys you press") else emptyList()).joinToString(", ")
  }

  private fun name(item: Item) = ItemStack(item).hoverName.string

  companion object {
    /** Available everywhere, so not worth mentioning each time. */
    private val GENERAL = setOf("listModules", "hasModule", "filterModules", "getDocs")

    fun picture(item: Item) = "images/items/${BuiltInRegistries.ITEM.getKey(item).path}.png"
  }
}
