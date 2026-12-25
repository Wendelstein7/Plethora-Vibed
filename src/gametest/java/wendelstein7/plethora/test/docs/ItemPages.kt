package wendelstein7.plethora.test.docs

import wendelstein7.plethora.api.module.ModuleHandlers
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack

/** Writes the parts of a page about an item which come from the game: its recipes, and what it does in each place. */
class ItemPages(recipes: List<RecipeDoc>, private val uses: Map<Pair<Place, Item>, ModuleUse>) {
  private val recipes = recipes.groupBy { it.result }
  val all = ALL

  /** Write the start of a section, which is followed by our notes. */
  fun section(out: StringBuilder, item: Item, title: String) {
    when (title) {
      "Features" -> out.details(item)
      "Crafting" -> recipes[item]?.forEach { out.recipe(it) } ?: throw IllegalArgumentException("$item has no recipe")
      "Where it fits" -> if (item in ItemFacts.MODULES) out.places(item)
      "Lua methods" -> when (item) {
        ModItems.NEURAL_INTERFACE -> out.modules(Place.NEURAL_INTERFACE)
        ModItems.MANIPULATOR_MARK_1, ModItems.MANIPULATOR_MARK_2 -> out.modules(Place.MANIPULATOR)
      }
    }
  }

  private fun StringBuilder.details(item: Item) {
    val details = listOfNotNull(
      "Name of the item" to "`${BuiltInRegistries.ITEM.getKey(item)}`",
      ModuleHandlers.get(item)?.let { "Name of the module" to "`${it.module}`" },
      "Stacks up to" to "${ItemStack(item).maxStackSize}",
    )
    appendLine("| ${details.joinToString(" | ") { it.first }} |")
    appendLine("| ${details.joinToString(" | ") { "---" }} |")
    appendLine("| ${details.joinToString(" | ") { it.second }} |\n")
  }

  private fun StringBuilder.recipe(recipe: RecipeDoc) {
    val used = recipe.slots.filter { it.name.isNotEmpty() }
    appendLine("![Recipe: ${used.map { it.name }.distinct().joinToString(", ")}](../${recipe.picture})\n")
    if (recipe.shaped) {
      appendLine("The rows of the crafting grid, from top to bottom:\n")
      recipe.slots.chunked(3).forEachIndexed { i, row -> appendLine("${i + 1}. ${row.joinToString(", ") { it.name.ifEmpty { "*empty*" } }}") }
    } else {
      appendLine("Anywhere in the crafting grid:\n")
      used.forEach { appendLine("- ${it.name}") }
    }
    appendLine()
  }

  private fun StringBuilder.places(module: Item) {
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
      val page = "../${Navigation.page(module).path}"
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

  /** The title of its page, as this is what we call it everywhere else. */
  private fun name(item: Item) = Navigation.pages.first { it.item === item }.title

  companion object {
    /** Available everywhere, so not worth mentioning each time. */
    private val GENERAL = setOf("listModules", "hasModule", "filterModules", "getDocs")

    /** Every item which has a page: all of ours, and those of Minecraft which are modules. */
    val ALL: Set<Item> = BuiltInRegistries.ITEM.filter { BuiltInRegistries.ITEM.getKey(it).namespace == "plethora" }.toSet() +
      ModuleHandlers.getRegisteredItems()

    fun picture(item: Item) = "images/items/${BuiltInRegistries.ITEM.getKey(item).path}.png"

    /** A small picture of an item, with [images] the way to our pictures. GitHub has no other way to give it a size. */
    fun icon(item: Item, title: String, images: String, size: Int) =
      "<img src=\"${images.removeSuffix("/")}/${picture(item).removePrefix("images/")}\" alt=\"$title\" width=\"$size\">"
  }
}
