package io.sc3.plethora.gameplay.neural

import dan200.computercraft.api.ComputerCraftAPI
import dan200.computercraft.api.filesystem.Mount
import dan200.computercraft.api.media.IMedia
import dan200.computercraft.shared.computer.items.IComputerItem
import dan200.computercraft.shared.config.Config.computerSpaceLimit
import dev.emi.trinkets.api.SlotReference
import dev.emi.trinkets.api.TrinketItem
import io.sc3.library.Tooltips.addDescLines
import io.sc3.plethora.Plethora.modId
import io.sc3.plethora.gameplay.neural.NeuralComputerHandler.COMPUTER_ID
import io.sc3.plethora.gameplay.neural.NeuralComputerHandler.DIRTY
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.server.level.ServerLevel
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Component.translatable
import net.minecraft.ChatFormatting.GRAY
import net.minecraft.world.level.Level
import javax.annotation.Nonnull

class NeuralInterfaceItem(settings: Properties?) : TrinketItem(settings), IComputerItem, IMedia {
  override fun getDescriptionId() = "item.$modId.neuralInterface"

  override fun appendHoverText(stack: ItemStack, world: Level?, tooltip: MutableList<Component>, context: TooltipFlag) {
    super.appendHoverText(stack, world, tooltip, context)
    addDescLines(tooltip, getDescriptionId(stack))

    if (context.isAdvanced) {
      val nbt = stack.tag
      if (nbt != null && nbt.contains(COMPUTER_ID)) {
        tooltip.add(translatable("gui.plethora.tooltip.computer_id", getComputerID(stack))
          .withStyle(GRAY))
      }
    }
  }

  override fun getComputerID(@Nonnull stack: ItemStack): Int {
    val nbt = stack.tag
    return if (nbt != null && nbt.contains(COMPUTER_ID)) nbt.getInt(COMPUTER_ID) else -1
  }

  override fun getLabel(@Nonnull stack: ItemStack): String? =
    if (stack.hasCustomHoverName()) stack.hoverName.string else null

  override fun setLabel(@Nonnull stack: ItemStack, label: String?): Boolean {
    if (label == null) {
      stack.resetHoverName()
    } else {
      stack.setHoverName(Component.nullToEmpty(label))
    }
    return true
  }

  override fun createDataMount(@Nonnull stack: ItemStack, @Nonnull world: ServerLevel): Mount? {
    val id = getComputerID(stack)
    return if (id < 0) {
      null
    } else {
      ComputerCraftAPI.createSaveDirMount(world.server, "computer/$id", computerSpaceLimit.toLong())
    }
  }

  override fun changeItem(stack: ItemStack, newItem: Item): ItemStack =
    if (newItem === this) stack.copy() else ItemStack.EMPTY

  override fun tick(stack: ItemStack, slot: SlotReference, entity: LivingEntity) {
    onUpdate(stack, slot, entity, true)
  }

  companion object {
    private fun onUpdate(stack: ItemStack, slot: SlotReference?, player: LivingEntity, forceActive: Boolean) {
      if (!player.commandSenderWorld.isClientSide) {
        val nbt = stack.orCreateTag

        // Fetch computer
        val neural = if (forceActive) {
          NeuralComputerHandler.getServer(stack, player, slot!!).also { it.keepAlive() }
        } else {
          NeuralComputerHandler.tryGetServer(stack, player) ?: return
        }

        var dirty = false

        // Sync computer ID
        val newId = neural.id
        if (!nbt.contains(COMPUTER_ID) || nbt.getInt(COMPUTER_ID) != newId) {
          nbt.putInt(COMPUTER_ID, newId)
          dirty = true
        }

        // Sync Label
        val newLabel = neural.label
        val label = if (stack.hasCustomHoverName()) stack.hoverName.string else null
        if (newLabel != label) {
          if (newLabel == null || newLabel.isEmpty()) {
            stack.resetHoverName()
          } else {
            stack.setHoverName(Component.nullToEmpty(newLabel))
          }
          dirty = true
        }

        // Sync and update peripherals
        val dirtyStatus = nbt.getShort(DIRTY)
        if (dirtyStatus.toInt() != 0) {
          nbt.putShort(DIRTY, 0.toShort())
          dirty = true
        }

        if (neural.update(player, stack, dirtyStatus.toInt())) {
          dirty = true
        }

        if (dirty && slot != null) {
          slot.inventory().setChanged()
        }
      }
    }
  }
}
