package io.sc3.plethora.gameplay

import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.network.chat.Component
import net.minecraft.world.level.Level
import io.sc3.library.Tooltips.addDescLines
import io.sc3.plethora.Plethora.modId

abstract class BaseItem(protected val itemName: String, settings: Properties) : Item(settings) {
  override fun getDescriptionId() = "item.$modId.$itemName"

  override fun appendHoverText(stack: ItemStack, world: Level?, tooltip: MutableList<Component>, context: TooltipFlag) {
    super.appendHoverText(stack, world, tooltip, context)
    addDescLines(tooltip, getDescriptionId(stack))
  }
}
