package wendelstein7.plethora.gameplay.data

import dan200.computercraft.api.pocket.IPocketUpgrade
import dan200.computercraft.api.turtle.ITurtleUpgrade
import wendelstein7.plethora.Plethora
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider
import net.minecraft.core.HolderLookup
import net.minecraft.core.Registry
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import java.util.concurrent.CompletableFuture

class DynamicRegistryProvider(
  out: FabricPackOutput,
  registriesFuture: CompletableFuture<HolderLookup.Provider>
) : FabricDynamicRegistryProvider(out, registriesFuture) {
  override fun getName() = "Plethora-Fabric dynamic registries"

  override fun configure(registries: HolderLookup.Provider, entries: Entries) {
    entries.addOurs(registries, Registries.DAMAGE_TYPE)
    entries.addOurs(registries, ITurtleUpgrade.REGISTRY)
    entries.addOurs(registries, IPocketUpgrade.REGISTRY)
  }

  private fun <T : Any> Entries.addOurs(registries: HolderLookup.Provider, key: ResourceKey<Registry<T>>) {
    registries.lookupOrThrow(key).listElements()
      .filter { it.key().identifier().namespace == Plethora.modId }
      .forEach { add(it) }
  }
}
