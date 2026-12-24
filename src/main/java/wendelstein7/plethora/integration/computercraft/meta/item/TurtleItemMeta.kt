package wendelstein7.plethora.integration.computercraft.meta.item

import dan200.computercraft.api.turtle.TurtleSide
import dan200.computercraft.shared.ModRegistry
import dan200.computercraft.shared.turtle.items.TurtleItem
import wendelstein7.plethora.api.meta.ItemStackMetaProvider
import net.minecraft.core.component.DataComponents.DYED_COLOR
import net.minecraft.world.item.ItemStack

class TurtleItemMeta : ItemStackMetaProvider<TurtleItem>(
  TurtleItem::class.java, "turtle",
  description = "Provides the fuel, colour and upgrades of a turtle."
) {
  override fun getMeta(stack: ItemStack, item: TurtleItem): Map<String, *> {
    val out: MutableMap<String, Any?> = HashMap()

    stack.get(DYED_COLOR)?.let {
      out["color"] = it.rgb()
      out["colour"] = it.rgb()
    }

    out["fuel"] = stack.getOrDefault(ModRegistry.DataComponents.FUEL.get(), 0)
    out["left"] = getUpgrade(stack, TurtleSide.LEFT)
    out["right"] = getUpgrade(stack, TurtleSide.RIGHT)
    return out
  }

  private fun getUpgrade(stack: ItemStack, side: TurtleSide): Map<String, String>? {
    val upgrade = TurtleItem.getUpgradeWithData(stack, side) ?: return null
    return getUpgradeMeta(upgrade).also { it["type"] = upgrade.upgrade.upgradeType.toString() }
  }
}
