package wendelstein7.plethora.integration.computercraft

import dan200.computercraft.api.turtle.ITurtleAccess
import dan200.computercraft.shared.turtle.TurtleUtil
import dan200.computercraft.shared.util.DirectionUtil
import wendelstein7.plethora.api.IPlayerOwnable
import wendelstein7.plethora.gameplay.PlethoraFakePlayer
import net.minecraft.world.item.ItemStack
import net.minecraft.server.level.ServerLevel
import net.minecraft.core.Direction
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.shapes.CollisionContext
import wendelstein7.plethora.util.PlayerHelpers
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
    player.absSnapTo(
      pos.x + 0.5 + 0.51 * dir.stepX,
      pos.y + 0.5 + 0.51 * dir.stepY,
      pos.z + 0.5 + 0.51 * dir.stepZ,
      (if (dir.axis !== Direction.Axis.Y) dir else turtle.direction).toYRot(),
      if (dir.axis !== Direction.Axis.Y) 0f else DirectionUtil.toPitchAngle(dir)
    )
    player.setYHeadRot(player.yRot)

    player.isShiftKeyDown = false

    // Copy primary items into player inventory and empty the rest
    val playerInv = player.inventory
    playerInv.selectedSlot = 0

    val turtleInv = turtle.inventory
    val size = turtleInv.getContainerSize()
    for (i in 0 until playerInv.getContainerSize()) {
      playerInv.setItem(i, if (i < size) turtleInv.getItem(mapSlot(turtle, i)) else ItemStack.EMPTY)
    }

    playerInv.setChanged()

    // Add properties
    player.setMainHandAttributes(player.mainHandItem)
  }

  /**
   * Find the block or entity in front of the turtle, after its player was [loaded][load] in the same direction.
   *
   * A player looks straight ahead through the middle of the block, and so misses low or narrow ones, such as a lever on the
   * ground. Turtles can't look at these by themselves, so aim at the block in front if there is one.
   */
  @JvmStatic
  fun raycast(player: PlethoraFakePlayer, turtle: ITurtleAccess, dir: Direction): HitResult {
    val hit = PlayerHelpers.raycast(player, 1.5f)
    val pos = turtle.position.relative(dir)
    if (hit is EntityHitResult || hit is BlockHitResult && hit.type == HitResult.Type.BLOCK && hit.blockPos == pos) return hit

    val shape = turtle.level.getBlockState(pos).getShape(turtle.level, pos, CollisionContext.of(player))
    val eye = player.eyePosition
    // The centre of the whole shape may be empty, so use the closest part of it
    val target = shape.toAabbs().map { it.move(pos).center }.minByOrNull(eye::distanceToSqr) ?: return hit
    return shape.clip(eye, target, pos) ?: hit
  }

  @JvmStatic
  fun unload(player: PlethoraFakePlayer, turtle: ITurtleAccess) {
    // Remove properties
    player.setMainHandAttributes(ItemStack.EMPTY)

    // Copy primary items into turtle playerInv and then insert/drop the rest
    val playerInv = player.inventory
    val turtleInv = turtle.inventory
    val size = turtleInv.getContainerSize()
    for (i in 0 until size) {
      turtleInv.setItem(mapSlot(turtle, i), playerInv.getItem(i))
      playerInv.setItem(i, ItemStack.EMPTY)
    }

    for (i in size until playerInv.getContainerSize()) {
      TurtleUtil.storeItemOrDrop(turtle, playerInv.getItem(i))
      playerInv.setItem(i, ItemStack.EMPTY)
    }

    playerInv.setChanged()
    turtleInv.setChanged()
  }

  /**
   * Players may only hold the items in their first 9 slots, while turtles can select any of their 16 slots. To support
   * them all, the turtle's selected slot is swapped with the player's first slot.
   */
  private fun mapSlot(turtle: ITurtleAccess, slot: Int) = when (slot) {
    0 -> turtle.selectedSlot
    turtle.selectedSlot -> 0
    else -> slot
  }
}
