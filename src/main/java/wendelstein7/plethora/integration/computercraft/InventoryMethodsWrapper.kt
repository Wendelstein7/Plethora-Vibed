package wendelstein7.plethora.integration.computercraft

import dan200.computercraft.api.lua.IArguments
import dan200.computercraft.api.peripheral.IComputerAccess
import dan200.computercraft.shared.peripheral.generic.methods.InventoryMethods
import wendelstein7.plethora.api.method.BasicMethod
import wendelstein7.plethora.api.method.FutureMethodResult
import wendelstein7.plethora.api.method.FutureMethodResult.result
import wendelstein7.plethora.api.method.IContext
import wendelstein7.plethora.api.method.IUnbakedContext
import wendelstein7.plethora.core.ContextHelpers
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage
import net.minecraft.world.Container

object InventoryMethodsWrapper {
  private lateinit var inventory: InventoryMethods

  @JvmStatic
  fun registerServerEvents() {
    ServerLifecycleEvents.SERVER_STARTING.register { inventory = InventoryMethods(it) }
  }

  val GET_SIZE = BasicMethod.of("size", "function():integer -- Get the number of slots in this inventory.", ::size)
  private fun size(unbaked: IUnbakedContext<Container>, args: IArguments): FutureMethodResult {
    val inv = unbaked.getInventory()
    return result(inv.getContainerSize())
  }

  val LIST = BasicMethod.of(
    "list", "function():table -- Get all items in this inventory, as a table with an entry for each slot which is " +
              "not empty.",
    ::list
  )
  private fun list(unbaked: IUnbakedContext<Container>, args: IArguments): FutureMethodResult {
    val inv = unbaked.getInventoryStorage()
    return result(inventory.list(inv))
  }

  val GET_ITEM_DETAIL = BasicMethod.of(
    "getItemDetail", "function(slot:integer):ItemDetails|nil -- Get detailed information about an item.", ::getItemDetail
  )
  private fun getItemDetail(unbaked: IUnbakedContext<Container>, args: IArguments): FutureMethodResult {
    val slot = args.getInt(0)
    val inv = unbaked.getInventoryStorage()
    return result(inventory.getItemDetail(inv, slot))
  }

  val GET_ITEM_LIMIT = BasicMethod.of(
    "getItemLimit", "function(slot:integer):integer -- Get the maximum number of items which fit in a slot.",
    ::getItemLimit
  )
  private fun getItemLimit(unbaked: IUnbakedContext<Container>, args: IArguments): FutureMethodResult {
    val slot = args.getInt(0)
    val inv = unbaked.getInventoryStorage()
    return result(inventory.getItemLimit(inv, slot))
  }

  val PUSH_ITEMS = BasicMethod.of(
    "pushItems", "function(toName:string, fromSlot:integer[, limit:integer[, toSlot:integer]]):integer " +
        "-- Move items to another inventory. Returns the number of items moved.",
    ::pushItems
  )
  private fun pushItems(unbaked: IUnbakedContext<Container>, args: IArguments): FutureMethodResult {
    val toName = args.getString(0)
    val fromSlot = args.getInt(1)
    val limit = args.optInt(2)
    val toSlot = args.optInt(3)
    val (_, inv, access) = getContext(unbaked)
    return result(inventory.pushItems(inv, access, toName, fromSlot, limit, toSlot))
  }

  val PULL_ITEMS = BasicMethod.of(
    "pullItems", "function(fromName:string, fromSlot:integer[, limit:integer[, toSlot:integer]]):integer " +
        "-- Move items from another inventory into this one. Returns the number of items moved.",
    ::pullItems
  )
  private fun pullItems(unbaked: IUnbakedContext<Container>, args: IArguments): FutureMethodResult {
    val fromName = args.getString(0)
    val fromSlot = args.getInt(1)
    val limit = args.optInt(2)
    val toSlot = args.optInt(3)
    val (_, inv, access) = getContext(unbaked)
    return result(inventory.pullItems(inv, access, fromName, fromSlot, limit, toSlot))
  }

  private fun ContainerStorage.wrapped(): InventoryMethods.StorageWrapper =
    InventoryMethods.StorageWrapper(this)

  private fun IUnbakedContext<Container>.getInventory(): Container =
    bake().target

  private fun IUnbakedContext<Container>.getInventoryStorage(): InventoryMethods.StorageWrapper =
    ContainerStorage.of(getInventory(), null).wrapped()

  private fun getContext(unbaked: IUnbakedContext<Container>): Context {
    val ctx = unbaked.bake()
    val access = ContextHelpers.fromContext(ctx, IComputerAccess::class.java)
    return Context(ctx, ContainerStorage.of(ctx.target, null).wrapped(), access)
  }

  private data class Context(
    val context: IContext<Container>,
    val inv: InventoryMethods.StorageWrapper,
    val access: IComputerAccess?
  )
}
