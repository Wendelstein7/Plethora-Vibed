package wendelstein7.plethora.integration.computercraft.registry

import dan200.computercraft.api.ComputerCraftAPI
import wendelstein7.plethora.api.meta.IMetaProvider
import wendelstein7.plethora.api.meta.IMetaRegistry
import wendelstein7.plethora.integration.computercraft.meta.item.*

object ComputerCraftMetaRegistration {
  @JvmStatic
  fun registerMetaProviders(registry: IMetaRegistry) {
    with (registry) {
      provider("computer", ComputerItemMeta())
      provider("media", MediaItemMeta())
      provider("pocket", PocketComputerItemMeta())
      provider("printout", PrintoutItemMeta())
      provider("turtle", TurtleItemMeta())
    }
  }

  private inline fun <reified T> IMetaRegistry.provider(name: String, provider: IMetaProvider<T>) {
    registerMetaProvider("${ComputerCraftAPI.MOD_ID}:$name", ComputerCraftAPI.MOD_ID, T::class.java, provider)
  }
}
