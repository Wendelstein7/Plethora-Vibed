package wendelstein7.plethora.integration.vanilla.meta.item

import wendelstein7.plethora.api.meta.BasicMetaProvider
import net.minecraft.core.component.DataComponents
import net.minecraft.tags.ItemTags
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.ItemStack

object ItemMaterialMeta : BasicMetaProvider<ItemStack>(
  description = "Provides the material of tools and armour."
) {
  /** The items which repair a tool are the only trace of its material. */
  private val toolMaterials = mapOf(
    ItemTags.WOODEN_TOOL_MATERIALS    to "wood",
    ItemTags.STONE_TOOL_MATERIALS     to "stone",
    ItemTags.COPPER_TOOL_MATERIALS    to "copper",
    ItemTags.IRON_TOOL_MATERIALS      to "iron",
    ItemTags.GOLD_TOOL_MATERIALS      to "gold",
    ItemTags.DIAMOND_TOOL_MATERIALS   to "diamond",
    ItemTags.NETHERITE_TOOL_MATERIALS to "netherite",
  )

  override fun getMeta(target: ItemStack): Map<String, *> {
    val name = getArmorMaterial(target) ?: getToolMaterial(target)
    return if (name != null) mapOf("material" to name) else emptyMap<String, Any>()
  }

  private fun getToolMaterial(stack: ItemStack): String? {
    if (!stack.has(DataComponents.TOOL)) return null
    val repairable = stack.get(DataComponents.REPAIRABLE) ?: return null
    return repairable.items().unwrapKey().map { toolMaterials[it] }.orElse(null) ?: "unknown"
  }

  private fun getArmorMaterial(stack: ItemStack): String? {
    if (getArmorSlot(stack) == null) return null
    val asset = stack.get(DataComponents.EQUIPPABLE)?.assetId()?.orElse(null) ?: return null
    return when (val name = asset.identifier().path) {
      "turtle_scute" -> "turtle"
      else -> name
    }
  }

  /** Get the slot of a piece of armour. This excludes other equippable items, such as elytra, shields and pumpkins. */
  internal fun getArmorSlot(stack: ItemStack): EquipmentSlot? {
    val equippable = stack.get(DataComponents.EQUIPPABLE) ?: return null
    return equippable.slot().takeIf {
      it.type == EquipmentSlot.Type.HUMANOID_ARMOR && equippable.assetId().isPresent &&
        !stack.has(DataComponents.GLIDER)
    }
  }
}
