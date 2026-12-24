package wendelstein7.plethora.gameplay.data

import dan200.computercraft.api.pocket.IPocketUpgrade
import dan200.computercraft.api.turtle.ITurtleUpgrade
import wendelstein7.plethora.Plethora.ModId
import wendelstein7.plethora.api.module.ModuleHandlers
import wendelstein7.plethora.core.PocketUpgradeModule
import wendelstein7.plethora.core.TurtleUpgradeModule
import wendelstein7.plethora.gameplay.modules.kinetic.KineticTurtleUpgrade
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.Item

object UpgradeProviders {
  /** These items are not ours, but the upgrades are. */
  private fun id(item: Item) = ModId(BuiltInRegistries.ITEM.getKey(item).path)

  fun addTurtleUpgrades(upgrades: BootstrapContext<ITurtleUpgrade>) {
    for (item in listOf(
      ModItems.LASER_MODULE, ModItems.SCANNER_MODULE, ModItems.SENSOR_MODULE, ModItems.INTROSPECTION_MODULE
    )) {
      upgrades.register(ResourceKey.create(ITurtleUpgrade.REGISTRY, item.module), TurtleUpgradeModule(item))
    }

    upgrades.register(
      ResourceKey.create(ITurtleUpgrade.REGISTRY, ModItems.KINETIC_MODULE.module),
      KineticTurtleUpgrade(ModItems.KINETIC_MODULE)
    )

    for (item in ModuleHandlers.getRegisteredItems()) {
      upgrades.register(ResourceKey.create(ITurtleUpgrade.REGISTRY, id(item)), TurtleUpgradeModule(item))
    }
  }

  fun addPocketUpgrades(upgrades: BootstrapContext<IPocketUpgrade>) {
    for (item in listOf(
      ModItems.LASER_MODULE, ModItems.SCANNER_MODULE, ModItems.SENSOR_MODULE, ModItems.INTROSPECTION_MODULE,
      ModItems.KINETIC_MODULE, ModItems.KEYBOARD_MODULE
    )) {
      upgrades.register(ResourceKey.create(IPocketUpgrade.REGISTRY, item.module), PocketUpgradeModule(item))
    }

    for (item in ModuleHandlers.getRegisteredItems()) {
      upgrades.register(ResourceKey.create(IPocketUpgrade.REGISTRY, id(item)), PocketUpgradeModule(item))
    }
  }
}
