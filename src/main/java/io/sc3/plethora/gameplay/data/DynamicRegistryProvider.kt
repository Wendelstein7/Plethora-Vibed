package io.sc3.plethora.gameplay.data

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider
import net.minecraft.core.registries.Registries
import net.minecraft.core.HolderLookup
import java.util.concurrent.CompletableFuture

class DynamicRegistryProvider(
  out: FabricDataOutput,
  registriesFuture: CompletableFuture<HolderLookup.Provider>
) : FabricDynamicRegistryProvider(out, registriesFuture) {
  override fun getName() = "Plethora-Fabric dynamic registries"

  override fun configure(registries: HolderLookup.Provider, entries: Entries) {
    entries.addAll(registries.lookupOrThrow(Registries.DAMAGE_TYPE))
  }
}
