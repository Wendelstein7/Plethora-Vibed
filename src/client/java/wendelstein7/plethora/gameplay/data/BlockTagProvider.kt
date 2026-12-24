package wendelstein7.plethora.gameplay.data

import dan200.computercraft.api.ComputerCraftTags
import wendelstein7.plethora.gameplay.PlethoraBlockTags.BLOCK_SCANNER_ORES
import wendelstein7.plethora.gameplay.PlethoraBlockTags.LASER_DONT_DROP
import wendelstein7.plethora.gameplay.registry.Registration.ModBlocks
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.tags.BlockTags
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import java.util.concurrent.CompletableFuture

class BlockTagProvider(
  out: FabricPackOutput,
  future: CompletableFuture<HolderLookup.Provider>
) : FabricTagsProvider<Block>(out, Registries.BLOCK, future) {
  override fun addTags(registries: HolderLookup.Provider) {
    val pickaxe = builder(BlockTags.MINEABLE_WITH_PICKAXE)
    listOf(ModBlocks.MANIPULATOR_MARK_1, ModBlocks.MANIPULATOR_MARK_2, ModBlocks.REDSTONE_INTEGRATOR)
      .forEach { pickaxe.add(it.builtInRegistryHolder().key()) }

    builder(BLOCK_SCANNER_ORES)
      .addOptionalTag(ConventionalBlockTags.ORES)
      // .add(Blocks.ANCIENT_DEBRIS)

    val dontDrop = builder(LASER_DONT_DROP)
    listOf(Blocks.SUNFLOWER, Blocks.LILAC, Blocks.PEONY, Blocks.ROSE_BUSH, Blocks.PITCHER_PLANT)
      .forEach { dontDrop.add(it.builtInRegistryHolder().key()) }
    dontDrop
      // These drop themselves when broken, so dropping them again would duplicate them.
      .addOptionalTag(ComputerCraftTags.Blocks.COMPUTER)
      .addOptionalTag(ComputerCraftTags.Blocks.TURTLE)
  }
}
