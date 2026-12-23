package io.sc3.plethora.integration.vanilla.meta.item

import io.sc3.plethora.api.meta.ItemStackMetaProvider
import net.minecraft.world.level.block.entity.BannerPattern
import net.minecraft.world.item.BannerItem
import net.minecraft.world.item.ItemStack
import net.minecraft.nbt.Tag
import net.minecraft.core.registries.BuiltInRegistries.BANNER_PATTERN
import net.minecraft.world.item.DyeColor

object BannerItemMeta : ItemStackMetaProvider<BannerItem>(BannerItem::class.java) {
  override fun getMeta(stack: ItemStack, item: BannerItem): Map<String, *> {
    val nbt = stack.getTagElement("BlockEntityTag")
    val banner = if (nbt != null && nbt.contains("Patterns")) {
      val list = nbt.getList("Patterns", Tag.TAG_COMPOUND.toInt())

      val out = mutableListOf<Map<String, Any>>()
      for (i in 0 until list.size.coerceAtMost(6)) {
        val patternNbt = list.getCompound(i)
        val color = DyeColor.byId(patternNbt.getInt("Color"))
        val pattern = getPatternById(patternNbt.getString("Pattern"))
        if (pattern != null) {
          out.add(mapOf(
            "id" to pattern.hashname,
            "name" to pattern.hashname, // TODO: This has changed
            "colour" to color.getName(),
            "color" to color.getName()
          ))
        }
      }
      out
    } else {
      emptyList()
    }

    return mapOf("banner" to banner)
  }

  private fun getPatternById(id: String): BannerPattern? =
    BANNER_PATTERN.find { it.hashname == id }
}
