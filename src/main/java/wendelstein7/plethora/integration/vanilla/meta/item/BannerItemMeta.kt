package wendelstein7.plethora.integration.vanilla.meta.item

import wendelstein7.plethora.api.meta.ItemStackMetaProvider
import net.minecraft.core.component.DataComponents.BANNER_PATTERNS
import net.minecraft.resources.Identifier
import net.minecraft.resources.Identifier.DEFAULT_NAMESPACE
import net.minecraft.world.item.BannerItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.entity.BannerPatternLayers

object BannerItemMeta : ItemStackMetaProvider<BannerItem>(
  BannerItem::class.java,
  description = "Provides the patterns on a banner."
) {
  /** Minecraft used to have short IDs for its patterns. Continue to expose them, so programs do not have to change. */
  private val shortIds = mapOf(
    "base" to "b",
    "square_bottom_left" to "bl",
    "square_bottom_right" to "br",
    "square_top_left" to "tl",
    "square_top_right" to "tr",
    "stripe_bottom" to "bs",
    "stripe_top" to "ts",
    "stripe_left" to "ls",
    "stripe_right" to "rs",
    "stripe_center" to "cs",
    "stripe_middle" to "ms",
    "stripe_downright" to "drs",
    "stripe_downleft" to "dls",
    "small_stripes" to "ss",
    "cross" to "cr",
    "straight_cross" to "sc",
    "triangle_bottom" to "bt",
    "triangle_top" to "tt",
    "triangles_bottom" to "bts",
    "triangles_top" to "tts",
    "diagonal_left" to "ld",
    "diagonal_up_right" to "rd",
    "diagonal_up_left" to "lud",
    "diagonal_right" to "rud",
    "circle" to "mc",
    "rhombus" to "mr",
    "half_vertical" to "vh",
    "half_horizontal" to "hh",
    "half_vertical_right" to "vhr",
    "half_horizontal_bottom" to "hhb",
    "border" to "bo",
    "curly_border" to "cbo",
    "gradient" to "gra",
    "gradient_up" to "gru",
    "bricks" to "bri",
    "globe" to "glb",
    "creeper" to "cre",
    "skull" to "sku",
    "flower" to "flo",
    "mojang" to "moj",
    "piglin" to "pig",
  )

  override fun getMeta(stack: ItemStack, item: BannerItem): Map<String, *> {
    val layers = stack.getOrDefault(BANNER_PATTERNS, BannerPatternLayers.EMPTY).layers()

    return mapOf("banner" to layers.take(6).map { layer ->
      val id = getId(layer.pattern().value().assetId())
      val color = layer.color().getName()

      mapOf(
        "id"     to id,
        "name"   to id, // TODO: This has changed
        "colour" to color,
        "color"  to color
      )
    })
  }

  private fun getId(id: Identifier): String =
    if (id.namespace == DEFAULT_NAMESPACE) shortIds[id.path] ?: id.path else id.toString()
}
