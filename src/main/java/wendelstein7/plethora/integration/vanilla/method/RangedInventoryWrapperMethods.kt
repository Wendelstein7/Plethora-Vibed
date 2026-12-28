package wendelstein7.plethora.integration.vanilla.method

import dan200.computercraft.api.lua.IArguments
import dan200.computercraft.api.lua.LuaException
import wendelstein7.plethora.api.IWorldLocation
import wendelstein7.plethora.api.method.*
import wendelstein7.plethora.api.method.ArgumentExt.assertIntBetween
import wendelstein7.plethora.api.method.FutureMethodResult.result
import wendelstein7.plethora.gameplay.registry.PlethoraModules.INTROSPECTION_M
import wendelstein7.plethora.util.RangedInventoryWrapper
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.player.Inventory.INVENTORY_SIZE
import net.minecraft.world.item.ItemStack
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.item.ItemUseAnimation
import net.minecraft.core.Direction
import net.minecraft.world.phys.Vec3

object RangedInventoryWrapperMethods {
  val CONSUME = BasicMethod.of(
    "consume", "function(slot:integer):boolean -- Eat or drink an item. Returns whether this is possible.",
    ::consume
  )
  private fun consume(unbaked: IUnbakedContext<RangedInventoryWrapper<Player>>, args: IArguments): FutureMethodResult {
    val slot = args.assertIntBetween(0, 1, INVENTORY_SIZE, "Slot out of range (%s)")

    val (_, inventory, player) = unbaked.getInventory()

    // This already runs on the main thread. Don't wait any longer, as the player may leave in the meantime: we'd change
    // an inventory which was saved already, which duplicates items.
    // Check if the item is consumable
    return run {
      val stack = inventory.getItem(slot - 1)
      if (stack.isEmpty) return@run result(false)

      val action = stack.useAnimation
      if (action != ItemUseAnimation.EAT && action != ItemUseAnimation.DRINK) {
        return@run result(false)
      }

      // Consume the item
      val newStack = stack.finishUsingItem(player.level(), player)
      inventory.setItem(slot - 1, newStack)
      result(true)
    }
  }

  val DROP = BasicMethod.of(
    "drop", "function(slot:integer[, limit:integer[, direction:string]]):integer -- Drop an item on the ground. " +
              "Returns the number of items dropped.",
    ::drop
  )
  private fun drop(unbaked: IUnbakedContext<RangedInventoryWrapper<Player>>, args: IArguments): FutureMethodResult {
    val slot = args.assertIntBetween(0, 1, INVENTORY_SIZE, "Slot out of range (%s)")
    val limit = assertIntBetween(args.optInt(1, Int.MAX_VALUE), 1, Int.MAX_VALUE, "Limit out of range (%s)")
    val direction = args.optString(2, null)

    val (context, inventory, player) = unbaked.getInventory()

    // Like above, don't wait any longer. The player may be gone by then.
    return run {
      val stack = inventory.getItem(slot - 1)
      if (stack.isEmpty) return@run result(0)

      val location = context.getContext(ContextKeys.ORIGIN, IWorldLocation::class.java)

      val dir = when (direction) {
        "forward" -> player.direction
        "backward" -> player.direction.opposite
        null -> null
        else -> Direction.byName(direction)
          ?: throw LuaException("Invalid direction: $direction")
      }

      // Drop the item
      val dropStack = stack.split(limit)
      result(dropItem(location, dropStack, dir))
    }
  }

  private fun dropItem(location: IWorldLocation, stack: ItemStack, dir: Direction?): Int {
    if (stack.isEmpty) return 0

    val world = location.world
    var pos = location.loc
    dir?.let { pos = pos.add(it.unitVec3.scale(0.75)) }

    val entity = ItemEntity(world, pos.x, pos.y, pos.z, stack.copy())
    entity.deltaMovement = Vec3.ZERO
    entity.setDefaultPickUpDelay()
    (world as? ServerLevel)?.addFreshEntity(entity)

    return stack.count
  }

  private data class InventoryData(
    val context: IContext<RangedInventoryWrapper<Player>>,
    val inventory: RangedInventoryWrapper<Player>,
    val player: Player
  )
  private fun IUnbakedContext<RangedInventoryWrapper<Player>>.getInventory(): InventoryData {
    val context = bake()
    if (!context.modules.hasModule(INTROSPECTION_M))
      throw LuaException("No Introspection module installed")

    val inventory = context.target
    return InventoryData(context, inventory, inventory.entity)
  }
}
