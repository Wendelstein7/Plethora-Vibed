package wendelstein7.plethora.util

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
import net.minecraft.core.HolderLookup

/**
 * The registries of the current server, for places which have no world (or other source of registries) to hand.
 */
object ServerRegistries {
  @Volatile
  private var registries: HolderLookup.Provider? = null

  @JvmStatic
  fun get(): HolderLookup.Provider =
    registries ?: throw IllegalStateException("There is no server running")

  @JvmStatic
  fun registerServerEvents() {
    ServerLifecycleEvents.SERVER_STARTING.register { registries = it.registryAccess() }
    ServerLifecycleEvents.SERVER_STOPPED.register { registries = null }
  }
}
