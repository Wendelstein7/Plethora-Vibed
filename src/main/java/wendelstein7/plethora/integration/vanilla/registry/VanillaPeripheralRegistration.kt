package wendelstein7.plethora.integration.vanilla.registry

import dan200.computercraft.api.ComputerCraftAPI
import wendelstein7.plethora.integration.vanilla.peripherals.BlockModulePeripheral
import wendelstein7.plethora.integration.vanilla.peripherals.BrewingStandGenericPeripheral
import wendelstein7.plethora.integration.vanilla.peripherals.FurnaceGenericPeripheral
import wendelstein7.plethora.integration.vanilla.peripherals.SignGenericPeripheral

object VanillaPeripheralRegistration {
  @JvmStatic
  fun registerPeripherals() {
    BlockModulePeripheral.register()
    ComputerCraftAPI.registerGenericSource(SignGenericPeripheral)
    ComputerCraftAPI.registerGenericSource(FurnaceGenericPeripheral)
    ComputerCraftAPI.registerGenericSource(BrewingStandGenericPeripheral)
  }
}
