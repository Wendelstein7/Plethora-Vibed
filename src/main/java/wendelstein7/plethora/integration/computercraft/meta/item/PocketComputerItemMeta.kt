package wendelstein7.plethora.integration.computercraft.meta.item

import dan200.computercraft.shared.pocket.core.PocketSide
import dan200.computercraft.shared.pocket.items.PocketComputerItem
import wendelstein7.plethora.api.meta.ItemStackMetaProvider
import net.minecraft.core.component.DataComponents.DYED_COLOR
import net.minecraft.world.item.ItemStack

class PocketComputerItemMeta : ItemStackMetaProvider<PocketComputerItem>(
  PocketComputerItem::class.java, "pocket",
  description = "Provides the colour and upgrades of a pocket computer."
) {
  override fun getMeta(stack: ItemStack, item: PocketComputerItem): Map<String, *> {
    val out: MutableMap<String, Any?> = HashMap()

    stack.get(DYED_COLOR)?.let {
      out["color"] = it.rgb()
      out["colour"] = it.rgb()
    }

    out["back"] = PocketComputerItem.getUpgradeWithData(stack, PocketSide.BACK)?.let(::getUpgradeMeta)
    out["top"] = PocketComputerItem.getUpgradeWithData(stack, PocketSide.TOP)?.let(::getUpgradeMeta)
    return out
  }
}
