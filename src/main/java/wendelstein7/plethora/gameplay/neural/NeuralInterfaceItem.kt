package wendelstein7.plethora.gameplay.neural

import dan200.computercraft.api.ComputerCraftAPI
import dan200.computercraft.api.filesystem.Mount
import dan200.computercraft.api.media.IMedia
import dan200.computercraft.shared.ModRegistry.DataComponents.COMPUTER_ID
import dan200.computercraft.shared.config.ConfigSpec.computerSpaceLimit
import dan200.computercraft.shared.util.DataComponentUtil
import dan200.computercraft.shared.util.NonNegativeId
import wendelstein7.plethora.gameplay.BaseItem
import net.minecraft.core.HolderLookup
import net.minecraft.core.component.DataComponents.CUSTOM_NAME
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level

class NeuralInterfaceItem(settings: Properties) : BaseItem("neuralInterface", settings), IMedia {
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

  /**
   * Puts it on. In creative mode, Minecraft would also keep a helmet in your hand. That gives you two of the same computer,
   * so always move it instead, just like Trinkets does.
   */
  override fun use(level: Level, player: Player, hand: InteractionHand): InteractionResult {
    val stack = player.getItemInHand(hand)
    val result = super.use(level, player, hand)
    return if (result is InteractionResult.Success && result.heldItemTransformedTo() === stack) {
      result.heldItemTransformedTo(ItemStack.EMPTY)
    } else {
      result
    }
  }

  /** Runs the neural interface when worn as a helmet. Trinkets calls [tick] by itself. */
  override fun inventoryTick(stack: ItemStack, level: ServerLevel, owner: Entity, slot: EquipmentSlot?) {
    if (slot != EquipmentSlot.HEAD || owner !is LivingEntity) return
    val worn = NeuralHelpers.getSlot(owner).orElse(null) ?: return
    if (worn.get() === stack) tick(stack, worn, owner)
  }

  /** Called every tick while [entity] is wearing this. */
  fun tick(stack: ItemStack, slot: WornSlot, entity: LivingEntity) {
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

    if (dirty) {
      slot.setChanged()

      // Players are normally only sent changes to the screen they have open. The client needs to know which canvas to
      // draw though, so update the player's own inventory as well.
      if (entity is ServerPlayer && entity.containerMenu !== entity.inventoryMenu) entity.inventoryMenu.broadcastChanges()
    }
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
