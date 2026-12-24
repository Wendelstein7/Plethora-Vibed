package wendelstein7.plethora.integration.vanilla.method

import dan200.computercraft.api.lua.IArguments
import wendelstein7.plethora.api.method.FutureMethodResult
import wendelstein7.plethora.api.method.FutureMethodResult.result
import wendelstein7.plethora.api.method.IContext
import wendelstein7.plethora.api.method.IUnbakedContext
import wendelstein7.plethora.api.module.IModuleContainer
import wendelstein7.plethora.api.module.SubtargetedModuleMethod
import wendelstein7.plethora.api.reference.ConstantReference
import wendelstein7.plethora.api.reference.Reference.entity
import wendelstein7.plethora.gameplay.modules.introspection.IntrospectionContextHelpers.getPlayerContext
import wendelstein7.plethora.gameplay.registry.PlethoraModules.INTROSPECTION_M
import wendelstein7.plethora.integration.EntityIdentifier
import wendelstein7.plethora.util.EquipmentInventoryWrapper
import wendelstein7.plethora.util.RangedInventoryWrapper
import net.minecraft.world.entity.player.Inventory.INVENTORY_SIZE
import net.minecraft.world.Container
import net.minecraft.world.entity.player.Player

object EntityIntrospectionMethods {
  val GET_INVENTORY = SubtargetedModuleMethod.of(
    "getInventory", INTROSPECTION_M, EntityIdentifier.Player::class.java,
    "function():Inventory -- Get your inventory, including the hotbar.",
    ::getInventory
  )
  private fun getInventory(unbaked: IUnbakedContext<IModuleContainer>, args: IArguments): FutureMethodResult {
    val ctx = getPlayerContext(unbaked)
    val player = ctx.player.getPlayer(ctx.server)
    val inventory = RangedInventoryWrapper(entity(player), 0, INVENTORY_SIZE) { it.inventory }
    return inventory.wrapped(ctx.context, player)
  }

  val GET_EQUIPMENT = SubtargetedModuleMethod.of(
    "getEquipment", INTROSPECTION_M, EntityIdentifier.Player::class.java,
    "function():Inventory -- Get the items you are holding and wearing.",
    ::getEquipment
  )
  private fun getEquipment(unbaked: IUnbakedContext<IModuleContainer>, args: IArguments): FutureMethodResult {
    val ctx = getPlayerContext(unbaked)
    val player = ctx.player.getPlayer(ctx.server)
    val equipment = EquipmentInventoryWrapper(entity(player))
    return equipment.wrapped(ctx.context, player)
  }

  val GET_ENDER_CHEST = SubtargetedModuleMethod.of(
    "getEnder", INTROSPECTION_M, EntityIdentifier.Player::class.java,
    "function():Inventory -- Get your ender chest.",
    ::getEnder
  )
  private fun getEnder(unbaked: IUnbakedContext<IModuleContainer>, args: IArguments): FutureMethodResult {
    val ctx = getPlayerContext(unbaked)
    val player = ctx.player.getPlayer(ctx.server)
    val inventory = RangedInventoryWrapper(entity(player), 0, 27) { it.enderChestInventory }
    return inventory.wrapped(ctx.context, player)
  }

  private fun Container.wrapped(ctx: IContext<*>, player: Player): FutureMethodResult {
    // All methods fail if the player is no longer there. Otherwise, items which are moved to them would be lost.
    val container = this
    val owner = entity(player)
    val reference = object : ConstantReference<Container> {
      override fun get() = container.also { owner.get() }
      override fun safeGet() = container.also { owner.safeGet() }
    }

    // Wrap the Container with Plethora's methods (see InventoryMethodsWrapper)
    val obj = ctx.makeChild(container, reference).getObject()
    return result(if (obj.methodNames.isEmpty()) null else obj)
  }
}
