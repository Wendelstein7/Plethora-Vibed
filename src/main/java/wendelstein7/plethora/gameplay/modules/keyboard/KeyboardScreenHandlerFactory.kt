package wendelstein7.plethora.gameplay.modules.keyboard

import dan200.computercraft.shared.computer.blocks.AbstractComputerBlockEntity
import dan200.computercraft.shared.computer.core.ServerComputer
import dan200.computercraft.shared.computer.core.ServerContext
import dan200.computercraft.shared.computer.inventory.ComputerMenuWithoutInventory
import wendelstein7.plethora.gameplay.registry.Registration.ModScreens.KEYBOARD_HANDLER_TYPE
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.MenuProvider
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.server.level.ServerLevel
import net.minecraft.network.chat.Component
import net.minecraft.world.InteractionHand

class KeyboardScreenHandlerFactory(
  private val computer: ServerComputer,
  private val name: Component,
  private val item: KeyboardModuleItem,
  private val hand: InteractionHand
) : MenuProvider {

  override fun getDisplayName() = name

  override fun createMenu(syncId: Int, inv: Inventory, player: Player): AbstractContainerMenu =
    ComputerMenuWithoutInventory(KEYBOARD_HANDLER_TYPE, syncId, inv, ::canUse, computer)

  private fun canUse(player: Player): Boolean {
    if (!player.isAlive) return false

    val stack = player.getItemInHand(hand)
    if (stack.item != item) return false

    val world = player.level() as? ServerLevel ?: return false
    val registry = ServerContext.get(world.server).registry()

    // Ensure the computer still exists
    val newComputer = registry.get(computer.instanceUUID)
    if (newComputer != computer) return false

    // Find the computer in the world, and perform the same canUseKeyboard check on its (new?) block entity. This allows
    // for binding keyboards to moving turtles
    val blockEntity = world.getBlockEntity(newComputer.position) as? AbstractComputerBlockEntity ?: return false
    return KeyboardModuleItem.canUseKeyboard(world, player, blockEntity.blockPos, blockEntity)
  }
}
