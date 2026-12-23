package io.sc3.plethora.integration.vanilla.meta.item

import io.sc3.plethora.api.meta.ItemStackMetaProvider
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.WritableBookItem
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.StringTag

object WritableBookItemMeta : ItemStackMetaProvider<WritableBookItem>(WritableBookItem::class.java) {
  override fun getMeta(stack: ItemStack, item: WritableBookItem): Map<String, *> = mapOf(
    "pages" to stack.tag?.getList("pages", CompoundTag.TAG_STRING.toInt())
      ?.filterIsInstance<StringTag>()
      ?.map { it.getAsString() }
  )
}
