package wendelstein7.plethora.gameplay.data

import wendelstein7.plethora.gameplay.registry.Registration.ModBlocks
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider
import net.minecraft.core.HolderLookup
import java.util.concurrent.CompletableFuture

class BlockLootTableProvider(
  out: FabricPackOutput,
  registries: CompletableFuture<HolderLookup.Provider>
) : FabricBlockLootSubProvider(out, registries) {
  override fun generate() {
    dropSelf(ModBlocks.MANIPULATOR_MARK_1)
    dropSelf(ModBlocks.MANIPULATOR_MARK_2)
    dropSelf(ModBlocks.REDSTONE_INTEGRATOR)
  }
}
