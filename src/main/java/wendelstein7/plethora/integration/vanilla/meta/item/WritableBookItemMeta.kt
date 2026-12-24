package wendelstein7.plethora.integration.vanilla.meta.item

import wendelstein7.plethora.api.meta.ItemStackMetaProvider
import net.minecraft.core.component.DataComponents.WRITABLE_BOOK_CONTENT
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.WritableBookItem

object WritableBookItemMeta : ItemStackMetaProvider<WritableBookItem>(
  WritableBookItem::class.java,
  description = "Provides the pages of a book and quill."
) {
  override fun getMeta(stack: ItemStack, item: WritableBookItem): Map<String, *> = mapOf(
    "pages" to stack.get(WRITABLE_BOOK_CONTENT)?.getPages(false)?.toList()?.ifEmpty { null }
  )
}
