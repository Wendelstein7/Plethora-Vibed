package wendelstein7.plethora.integration.vanilla.meta.item

import wendelstein7.plethora.api.meta.ItemStackMetaProvider
import net.minecraft.core.component.DataComponents.WRITTEN_BOOK_CONTENT
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.WrittenBookItem

object WrittenBookItemMeta : ItemStackMetaProvider<WrittenBookItem>(
  WrittenBookItem::class.java,
  description = "Provides the author and pages of a written book."
) {
  override fun getMeta(stack: ItemStack, item: WrittenBookItem): Map<String, *> {
    val content = stack.get(WRITTEN_BOOK_CONTENT) ?: return emptyMap<String, Any>()
    return mapOf(
      "generation" to content.generation(),
      "author"     to content.author(),
      "pages"      to content.getPages(false).map { it.string },
      "opened"     to content.resolved()
    )
  }
}
