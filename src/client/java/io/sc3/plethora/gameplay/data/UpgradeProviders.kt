package io.sc3.plethora.gameplay.data

import dan200.computercraft.api.pocket.IPocketUpgrade
import dan200.computercraft.api.turtle.ITurtleUpgrade
import io.sc3.plethora.core.PocketUpgradeModule
import io.sc3.plethora.core.TurtleUpgradeModule
import io.sc3.plethora.gameplay.modules.kinetic.KineticTurtleUpgrade
import io.sc3.plethora.gameplay.registry.Registration.ModItems
import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.resources.ResourceKey

object UpgradeProviders {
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
  }

  fun addPocketUpgrades(upgrades: BootstrapContext<IPocketUpgrade>) {
    for (item in listOf(
      ModItems.LASER_MODULE, ModItems.SCANNER_MODULE, ModItems.SENSOR_MODULE, ModItems.INTROSPECTION_MODULE,
      ModItems.KINETIC_MODULE, ModItems.KEYBOARD_MODULE
    )) {
      upgrades.register(ResourceKey.create(IPocketUpgrade.REGISTRY, item.module), PocketUpgradeModule(item))
    }
  }
}
