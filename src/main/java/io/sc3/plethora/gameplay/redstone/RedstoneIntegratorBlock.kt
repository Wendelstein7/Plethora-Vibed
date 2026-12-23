package io.sc3.plethora.gameplay.redstone

import dan200.computercraft.shared.common.IBundledRedstoneBlock
import io.sc3.plethora.gameplay.BaseBlockWithEntity
import io.sc3.plethora.gameplay.registry.Registration.ModBlockEntities.REDSTONE_INTEGRATOR
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level

class RedstoneIntegratorBlock(settings: Properties) : BaseBlockWithEntity(settings), IBundledRedstoneBlock {
  override fun getRenderShape(state: BlockState): RenderShape = RenderShape.MODEL

  override fun isSignalSource(state: BlockState) = true

  override fun getDirectSignal(state: BlockState, world: BlockGetter, pos: BlockPos, side: Direction) =
    getIntegrator(world, pos)?.getRedstoneOutput(side.opposite) ?: 0

  override fun getSignal(state: BlockState, world: BlockGetter, pos: BlockPos, direction: Direction) =
    getDirectSignal(state, world, pos, direction) // Weak same as strong

  override fun getBundledRedstoneOutput(world: Level, pos: BlockPos, side: Direction) =
    getIntegrator(world, pos)?.getBundledRedstoneOutput(side) ?: 0

  override fun neighborChanged(state: BlockState, world: Level, pos: BlockPos, block: Block, fromPos: BlockPos,
                              notify: Boolean) {
    super.neighborChanged(state, world, pos, block, fromPos, notify)
    getIntegrator(world, pos)?.updateInput()
  }

  override fun newBlockEntity(pos: BlockPos, state: BlockState): BlockEntity =
    RedstoneIntegratorBlockEntity(REDSTONE_INTEGRATOR, pos, state)

  private fun getIntegrator(world: BlockGetter, pos: BlockPos): RedstoneIntegratorBlockEntity? {
    val be = world.getBlockEntity(pos)
    return be as? RedstoneIntegratorBlockEntity
  }
}
