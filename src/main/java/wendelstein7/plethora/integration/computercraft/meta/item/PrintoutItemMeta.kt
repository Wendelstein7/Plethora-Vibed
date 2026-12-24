package wendelstein7.plethora.integration.computercraft.meta.item

import dan200.computercraft.shared.ModRegistry
import dan200.computercraft.shared.media.items.PrintoutData
import dan200.computercraft.shared.media.items.PrintoutItem
import wendelstein7.plethora.api.meta.ItemStackMetaProvider
import net.minecraft.world.item.ItemStack

class PrintoutItemMeta : ItemStackMetaProvider<PrintoutItem>(
  PrintoutItem::class.java, "printout",
  description = "Provides the title and text of printed pages."
) {
  override fun getMeta(stack: ItemStack, item: PrintoutItem): Map<String, *> {
    val printout = PrintoutData.getOrEmpty(stack)
    val lines = printout.lines().withIndex().associate { (i, line) -> i + 1 to line.text() }

    val type = when {
      item == ModRegistry.Items.PRINTED_BOOK.get() -> "book"
      item == ModRegistry.Items.PRINTED_PAGES.get() -> "pages"
      item == ModRegistry.Items.PRINTED_PAGE.get() -> "page"
      else -> "unknown"
    }

    return mapOf(
      "type"  to type,
      "title" to printout.title(),
      "pages" to printout.pages(),
      "lines" to lines
    )
  }
}
