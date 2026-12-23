package io.sc3.plethora.gameplay.data

import io.sc3.plethora.gameplay.PlethoraBlockTags.BLOCK_SCANNER_ORES
import io.sc3.plethora.gameplay.PlethoraBlockTags.LASER_DONT_DROP
import io.sc3.plethora.gameplay.registry.Registration.ModBlocks
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider
import net.fabricmc.fabric.api.tag.convention.v1.ConventionalBlockTags
import net.minecraft.world.level.block.Block
import net.minecraft.core.registries.Registries
import net.minecraft.core.HolderLookup
import net.minecraft.tags.BlockTags
import java.util.concurrent.CompletableFuture

class BlockTagProvider(
  out: FabricDataOutput,
  future: CompletableFuture<HolderLookup.Provider>
) : FabricTagProvider<Block>(out, Registries.BLOCK, future) {
  override fun addTags(arg: HolderLookup.Provider) {
    getOrCreateTagBuilder(BlockTags.MINEABLE_WITH_PICKAXE).add(
      ModBlocks.MANIPULATOR_MARK_1,
      ModBlocks.MANIPULATOR_MARK_2,
      ModBlocks.REDSTONE_INTEGRATOR,
    )

    getOrCreateTagBuilder(BLOCK_SCANNER_ORES)
      .addOptionalTag(ConventionalBlockTags.ORES)
      // .add(Blocks.ANCIENT_DEBRIS)

    getOrCreateTagBuilder(LASER_DONT_DROP)
      .addOptionalTag(BlockTags.TALL_FLOWERS)
  }
}

