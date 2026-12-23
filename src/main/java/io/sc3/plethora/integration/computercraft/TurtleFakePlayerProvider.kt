package io.sc3.plethora.integration.computercraft

import dan200.computercraft.api.turtle.ITurtleAccess
import dan200.computercraft.shared.turtle.TurtleUtil
import dan200.computercraft.shared.util.DirectionUtil
import io.sc3.plethora.api.IPlayerOwnable
import io.sc3.plethora.gameplay.PlethoraFakePlayer
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.ItemStack
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.InteractionHand
import net.minecraft.core.Direction
import java.util.*

object TurtleFakePlayerProvider {
  private val registeredPlayers = WeakHashMap<ITurtleAccess, PlethoraFakePlayer>()

  @JvmStatic
  fun getPlayer(entity: ITurtleAccess, ownable: IPlayerOwnable?): PlethoraFakePlayer =
    registeredPlayers.computeIfAbsent(entity) {
      PlethoraFakePlayer(entity.level as ServerLevel, null, ownable?.owningProfile)
    }

  @JvmStatic
  fun load(player: PlethoraFakePlayer, turtle: ITurtleAccess, dir: Direction) {
    player.setServerLevel(turtle.level as ServerLevel)

    val pos = turtle.position
    player.absMoveTo(
      pos.x + 0.5 + 0.51 * dir.stepX,
      pos.y + 0.5 + 0.51 * dir.stepY,
      pos.z + 0.5 + 0.51 * dir.stepZ,
      (if (dir.axis !== Direction.Axis.Y) dir else turtle.direction).toYRot(),
      if (dir.axis !== Direction.Axis.Y) 0f else DirectionUtil.toPitchAngle(dir)
    )
    player.setYHeadRot(player.yRot)

    player.isShiftKeyDown = false

    val playerInv = player.inventory
    playerInv.selected = 0

    // Copy primary items into player inventory and empty the rest
    val turtleInv = turtle.inventory
    val size = turtleInv.getContainerSize()
    val largerSize = playerInv.getContainerSize()
    playerInv.selected = turtle.selectedSlot
    for (i in 0 until size) {
      playerInv.setItem(i, turtleInv.getItem(i))
    }
    for (i in size until largerSize) {
      playerInv.setItem(i, ItemStack.EMPTY)
    }

    playerInv.setChanged()

    // Add properties
    val activeStack = player.getItemInHand(InteractionHand.MAIN_HAND)
    if (!activeStack.isEmpty) {
      player.attributes.addTransientAttributeModifiers(activeStack.getAttributeModifiers(EquipmentSlot.MAINHAND))
    }
  }

  @JvmStatic
  fun unload(player: PlethoraFakePlayer, turtle: ITurtleAccess) {
    val playerInv = player.inventory
    playerInv.selected = 0

    // Remove properties
    val activeStack = player.getItemInHand(InteractionHand.MAIN_HAND)
    if (!activeStack.isEmpty) {
      player.attributes.removeAttributeModifiers(activeStack.getAttributeModifiers(EquipmentSlot.MAINHAND))
    }

    // Copy primary items into turtle playerInv and then insert/drop the rest
    val turtleInv = turtle.inventory
    val size = turtleInv.getContainerSize()
    val largerSize = playerInv.getContainerSize()
    playerInv.selected = turtle.selectedSlot
    for (i in 0 until size) {
      turtleInv.setItem(i, playerInv.getItem(i))
      playerInv.setItem(i, ItemStack.EMPTY)
    }

    for (i in size until largerSize) {
      TurtleUtil.storeItemOrDrop(turtle, playerInv.getItem(i))
      playerInv.setItem(i, ItemStack.EMPTY)
    }

    playerInv.setChanged()
    turtleInv.setChanged()
  }
}
