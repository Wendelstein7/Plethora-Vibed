package io.sc3.plethora.integration.vanilla.meta.item

import io.sc3.plethora.api.meta.ItemStackMetaProvider
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.WrittenBookItem
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.StringTag
import net.minecraft.network.chat.Component

object WrittenBookItemMeta : ItemStackMetaProvider<WrittenBookItem>(WrittenBookItem::class.java) {
  override fun getMeta(stack: ItemStack, item: WrittenBookItem): Map<String, *> {
    val nbt = stack.tag ?: return emptyMap<String, Any>()

    return mapOf(
      "generation" to WrittenBookItem.getGeneration(stack),
      "author" to nbt.getString(WrittenBookItem.TAG_AUTHOR),
      "pages" to nbt.getList(WrittenBookItem.TAG_PAGES, CompoundTag.TAG_STRING.toInt())
        ?.filterIsInstance<StringTag>()
        ?.map { Component.Serializer.fromJson(it.getAsString())?.string },
      "opened" to nbt.getBoolean(WrittenBookItem.TAG_RESOLVED)
    )
  }
}
