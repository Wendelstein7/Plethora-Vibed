package wendelstein7.plethora.gameplay.redstone

import dan200.computercraft.shared.common.IBundledRedstoneBlock
import wendelstein7.plethora.gameplay.BaseBlockWithEntity
import wendelstein7.plethora.gameplay.registry.Registration.ModBlockEntities.REDSTONE_INTEGRATOR
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.redstone.Orientation

class RedstoneIntegratorBlock(settings: Properties) : BaseBlockWithEntity(settings), IBundledRedstoneBlock {
  override fun isSignalSource(state: BlockState) = true

  override fun getDirectSignal(state: BlockState, world: BlockGetter, pos: BlockPos, side: Direction) =
    getIntegrator(world, pos)?.getRedstoneOutput(side.opposite) ?: 0

  override fun getSignal(state: BlockState, world: BlockGetter, pos: BlockPos, direction: Direction) =
    getDirectSignal(state, world, pos, direction) // Weak same as strong

  override fun getBundledRedstoneOutput(world: Level, pos: BlockPos, side: Direction) =
    getIntegrator(world, pos)?.getBundledRedstoneOutput(side) ?: 0

  override fun neighborChanged(state: BlockState, world: Level, pos: BlockPos, block: Block, orientation: Orientation?,
                               notify: Boolean) {
    super.neighborChanged(state, world, pos, block, orientation, notify)
    getIntegrator(world, pos)?.updateInput()
  }

  override fun affectNeighborsAfterRemoval(state: BlockState, world: ServerLevel, pos: BlockPos, movedByPiston: Boolean) {
    // We also power blocks through those next to us, which would otherwise never notice that we're gone.
    for (dir in Direction.entries) world.updateNeighborsAt(pos.relative(dir), this)
  }

  override fun newBlockEntity(pos: BlockPos, state: BlockState): BlockEntity =
    RedstoneIntegratorBlockEntity(REDSTONE_INTEGRATOR, pos, state)

  private fun getIntegrator(world: BlockGetter, pos: BlockPos): RedstoneIntegratorBlockEntity? {
    val be = world.getBlockEntity(pos)
    return be as? RedstoneIntegratorBlockEntity
  }
}
