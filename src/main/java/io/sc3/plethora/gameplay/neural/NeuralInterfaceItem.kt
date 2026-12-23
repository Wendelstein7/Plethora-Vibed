package io.sc3.plethora.gameplay.neural

import dan200.computercraft.api.ComputerCraftAPI
import dan200.computercraft.api.filesystem.Mount
import dan200.computercraft.api.media.IMedia
import dan200.computercraft.shared.ModRegistry.DataComponents.COMPUTER_ID
import dan200.computercraft.shared.config.ConfigSpec.computerSpaceLimit
import dan200.computercraft.shared.util.DataComponentUtil
import dan200.computercraft.shared.util.NonNegativeId
import eu.pb4.trinkets.api.TrinketSlotAccess
import eu.pb4.trinkets.api.callback.TrinketCallback
import io.sc3.plethora.gameplay.BaseItem
import net.minecraft.ChatFormatting.GRAY
import net.minecraft.core.HolderLookup
import net.minecraft.core.component.DataComponents.CUSTOM_NAME
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Component.translatable
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.component.TooltipDisplay
import java.util.function.Consumer

class NeuralInterfaceItem(settings: Properties) : BaseItem("neuralInterface", settings), IMedia, TrinketCallback {
  @Deprecated("Deprecated in Java")
  override fun appendHoverText(stack: ItemStack, context: TooltipContext, display: TooltipDisplay,
                               tooltip: Consumer<Component>, flag: TooltipFlag) {
    @Suppress("DEPRECATION")
    super.appendHoverText(stack, context, display, tooltip, flag)

    if (flag.isAdvanced) {
      val id = getComputerID(stack)
      if (id >= 0) tooltip.accept(translatable("gui.plethora.tooltip.computer_id", id).withStyle(GRAY))
    }
  }

  override fun getLabel(registries: HolderLookup.Provider, stack: ItemStack): String? =
    DataComponentUtil.getCustomName(stack)

  override fun setLabel(stack: ItemStack, label: String?): Boolean {
    setCustomName(stack, label)
    return true
  }

  override fun createDataMount(stack: ItemStack, world: ServerLevel): Mount? {
    val id = getComputerID(stack)
    return if (id < 0) {
      null
    } else {
      ComputerCraftAPI.createSaveDirMount(world.server, "computer/$id", computerSpaceLimit.get().toLong())
    }
  }

  /** Put on the neural interface when right-clicking with it. */
  override fun canEquipFromUse(stack: ItemStack, entity: LivingEntity) = true

  override fun tick(stack: ItemStack, slot: TrinketSlotAccess, entity: LivingEntity) {
    if (entity.level().isClientSide) return

    // Fetch computer
    val neural = NeuralComputerHandler.getServer(stack, entity, slot)
    neural.keepAlive()

    var dirty = false

    // Sync computer ID
    if (getComputerID(stack) != neural.id) {
      stack.set(COMPUTER_ID.get(), NonNegativeId.Computer(neural.id))
      dirty = true
    }

    // Sync Label
    val newLabel = neural.label?.ifEmpty { null }
    if (newLabel != DataComponentUtil.getCustomName(stack)) {
      setCustomName(stack, newLabel)
      dirty = true
    }

    // Sync and update peripherals
    if (neural.update(entity, stack)) dirty = true

    if (dirty) slot.inventory().setChanged()
  }

  companion object {
    @JvmStatic
    fun getComputerID(stack: ItemStack): Int = NonNegativeId.getId(stack.get(COMPUTER_ID.get()))

    private fun setCustomName(stack: ItemStack, name: String?) {
      if (name == null) {
        stack.remove(CUSTOM_NAME)
      } else {
        stack.set(CUSTOM_NAME, Component.literal(name))
      }
    }
  }
}
