package wendelstein7.plethora.gameplay

import wendelstein7.plethora.util.Tooltips.addDescLines
import net.minecraft.network.chat.Component
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.component.TooltipDisplay
import java.util.function.Consumer

/** The item's description ID is set through [Item.Properties.overrideDescription] when it is registered. */
abstract class BaseItem(protected val itemName: String, settings: Properties) : Item(settings) {
  @Deprecated("Deprecated in Java")
  override fun appendHoverText(stack: ItemStack, context: TooltipContext, display: TooltipDisplay,
                               tooltip: Consumer<Component>, flag: TooltipFlag) {
    @Suppress("DEPRECATION")
    super.appendHoverText(stack, context, display, tooltip, flag)
    addDescLines(tooltip, descriptionId)
  }
}
