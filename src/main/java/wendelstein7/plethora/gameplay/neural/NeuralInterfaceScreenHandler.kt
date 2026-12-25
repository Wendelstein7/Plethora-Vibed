package wendelstein7.plethora.gameplay.neural

import dan200.computercraft.shared.computer.core.ComputerFamily.ADVANCED
import dan200.computercraft.shared.computer.core.ServerComputer
import dan200.computercraft.shared.computer.inventory.AbstractComputerMenu
import dan200.computercraft.shared.network.container.ComputerContainerData
import wendelstein7.plethora.gameplay.neural.NeuralHelpers.INV_SIZE
import wendelstein7.plethora.gameplay.registry.Registration.ModScreens.NEURAL_INTERFACE_HANDLER_TYPE
import wendelstein7.plethora.util.Vec2i
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.player.Inventory
import net.minecraft.core.HolderLookup
import net.minecraft.world.Container
import net.minecraft.world.SimpleContainer
import net.minecraft.world.item.ItemStack
import net.minecraft.world.inventory.Slot
import java.util.function.Predicate

class NeuralInterfaceScreenHandler private constructor(
  syncId: Int,
  playerInv: Inventory,
  neuralInv: Container,
  canUse: Predicate<Player>,
  computer: ServerComputer?,
  data: ComputerContainerData?,
) : AbstractComputerMenu(
  NEURAL_INTERFACE_HANDLER_TYPE, syncId, canUse, ADVANCED, computer, data
) {
  /** The screen only shows one of these at a time, as they have the same positions. */
  val peripheralSlots: List<NeuralSlot>
  val moduleSlots: List<NeuralSlot>

  init {
    peripheralSlots = addSlots(neuralInv, 0, NeuralHelpers.PERIPHERAL_SIZE)
    moduleSlots = addSlots(neuralInv, NeuralHelpers.PERIPHERAL_SIZE, NeuralHelpers.MODULE_SIZE)

    for (y in 0 until 3) {
      for (x in 0 until 9) {
        addSlot(Slot(playerInv, x + y * 9 + 9, MAIN_START_X + x * S, START_Y + 1 + y * S, Slot.Section.INVENTORY))
      }
    }

    for (x in 0 until 9) {
      addSlot(Slot(playerInv, x, MAIN_START_X + x * S, START_Y + 54 + 5, Slot.Section.HOTBAR))
    }
  }

  private fun addSlots(inv: Container, offset: Int, length: Int): List<NeuralSlot> =
    (0 until length).map { NeuralSlot(inv, offset + it, slotPositions[it].x(), slotPositions[it].y()) }.onEach(::addSlot)

  override fun quickMoveStack(player: Player, index: Int): ItemStack {
    val slot = slots[index]
    if (!slot.hasItem()) return ItemStack.EMPTY

    val existing = slot.item
    val result = existing.copy()

    if (index < INV_SIZE) {
      // One of our neural slots, insert into the player's inventory
      if (!moveItemStackTo(existing, INV_SIZE, INV_SIZE + 36, true)) return ItemStack.EMPTY
      slot.onQuickCraft(existing, result)
    } else {
      // One of the player's inventory slots, insert into the neural inventory. Try each slot one at a time, so we don't
      // insert a whole stack (insertItem seems to prefer stacking even with Slot.getMaxItemCount set to 1)
      for (i in 0 until INV_SIZE) {
        val other = slots[i]
        if (other is NeuralSlot && !other.hasItem() && other.mayPlace(existing)) {
          // Manually insert one item
          other.setByPlayer(existing.split(1))
          other.setChanged()
          break
        }
      }
    }

    if (existing.isEmpty) {
      slot.setByPlayer(ItemStack.EMPTY)
    } else {
      slot.setChanged()
    }

    if (existing.count == result.count) return ItemStack.EMPTY

    slot.onTake(player, existing)
    return result
  }

  /**
   * The inventory on the client, which is filled by the server. It has to accept the same items, as they would otherwise
   * be visible in a slot for a moment, until the server puts them back.
   */
  private class ClientInventory(private val registries: HolderLookup.Provider) : SimpleContainer(INV_SIZE) {
    override fun canPlaceItem(slot: Int, stack: ItemStack) = NeuralHelpers.isItemValid(registries, slot, stack)
    override fun getMaxStackSize() = 1
  }

  companion object {
    /** The width of the border around the terminal. */
    const val BORDER = 8
    const val START_Y = 134

    private const val MAIN_START_X = BORDER + SIDEBAR_WIDTH
    const val NEURAL_START_X = 185 + SIDEBAR_WIDTH

    // Slot size
    const val S = 18

    // Pixel coordinates for the slots
    val slotPositions = arrayOf(
      Vec2i(NEURAL_START_X + 1 + S, START_Y + 1 + 2 * S),
      Vec2i(NEURAL_START_X + 1 + S, START_Y + 1),

      // Center
      Vec2i(NEURAL_START_X + 1 + S, START_Y + 1 + S),

      Vec2i(NEURAL_START_X + 1 + 2 * S, START_Y + 1 + S),
      Vec2i(NEURAL_START_X + 1, START_Y + 1 + S)
    )

    val swapBtn = Vec2i(NEURAL_START_X + 1 + 2 * S, START_Y + 1 + 2 * S)

    @JvmStatic
    fun of(syncId: Int, playerInv: Inventory, parent: LivingEntity, stack: ItemStack, computer: ServerComputer) =
      NeuralInterfaceScreenHandler(
        syncId, playerInv, NeuralInterfaceInventory(stack, playerInv.player.registryAccess()),
        { it.isAlive && parent.isAlive && NeuralHelpers.getStack(parent).map { it === stack }.orElse(false) },
        computer, null
      )

    @JvmStatic
    fun of(syncId: Int, playerInv: Inventory, data: ComputerContainerData) =
      NeuralInterfaceScreenHandler(syncId, playerInv, ClientInventory(playerInv.player.registryAccess()), { true }, null, data)
  }
}
