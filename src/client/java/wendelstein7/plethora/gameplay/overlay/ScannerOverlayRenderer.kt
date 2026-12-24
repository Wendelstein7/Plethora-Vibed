package wendelstein7.plethora.gameplay.overlay

import wendelstein7.plethora.Plethora
import wendelstein7.plethora.gameplay.PlethoraBlockTags.BLOCK_SCANNER_ORES
import wendelstein7.plethora.gameplay.client.render.Flare
import wendelstein7.plethora.gameplay.client.render.FlareColor
import wendelstein7.plethora.gameplay.modules.LevelableModuleItem
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags.NETHERITE_SCRAP_ORES
import net.minecraft.client.player.LocalPlayer
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.phys.Vec3

private const val SCAN_INTERVAL = 10L

object ScannerOverlayRenderer {
  private val blockColorCache = mutableMapOf<Block, FlareColor>()

  // This is kept after leaving a world, so it must not hold on to the level itself
  private data class ScanKey(val dimension: ResourceKey<Level>, val pos: BlockPos, val range: Int, val time: Long)

  private var lastScan: ScanKey? = null
  private val scanResults = mutableListOf<BlockResult>()

  fun collect(player: LocalPlayer, stack: ItemStack, ticks: Float, flares: MutableList<Flare>) {
    val level = player.level()
    val range = LevelableModuleItem.getEffectiveRange(stack)

    // Scan again every few ticks, or when the player moves
    val scan = ScanKey(level.dimension(), player.blockPosition(), range, level.gameTime / SCAN_INTERVAL)
    if (scan != lastScan) {
      scanBlocks(level, scan.pos, range)
      lastScan = scan
    }

    for (result in scanResults) flares.add(Flare(result.pos, result.color, ticks))
  }

  private fun scanBlocks(level: Level, pos: BlockPos, range: Int) {
    // TODO: Move this to a scanning module class
    scanResults.clear()

    for (blockPos in BlockPos.betweenClosed(pos.offset(-range, -range, -range), pos.offset(range, range, range))) {
      val state = level.getBlockState(blockPos)
      // Ancient debris is part of the common ores tag nowadays. It has never been shown, so don't give it away now.
      if (!state.isAir && state.`is`(BLOCK_SCANNER_ORES) && !state.`is`(NETHERITE_SCRAP_ORES)) {
        scanResults.add(BlockResult(Vec3.atCenterOf(blockPos), getFlareColorByBlock(state.block)))
      }
    }
  }

  private fun getFlareColorByBlock(block: Block) = blockColorCache.getOrPut(block) {
    FlareColor.byId(Plethora.config.scanner.oreColours, BuiltInRegistries.BLOCK.getKey(block))
  }

  fun clearCache() {
    blockColorCache.clear()
    scanResults.clear()
    lastScan = null
  }

  private class BlockResult(val pos: Vec3, val color: FlareColor)
}
