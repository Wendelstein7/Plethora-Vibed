package wendelstein7.plethora.gameplay.redstone

import dan200.computercraft.api.peripheral.IComputerAccess
import dan200.computercraft.impl.BundledRedstone
import wendelstein7.plethora.Plethora.log
import wendelstein7.plethora.gameplay.BaseBlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.RedstoneWireBlock
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.level.Level
import java.util.*
import java.util.concurrent.ConcurrentHashMap
import javax.annotation.Nonnull
import kotlin.math.max

class RedstoneIntegratorBlockEntity(
  type: BlockEntityType<*>,
  pos: BlockPos,
  state: BlockState
) : BaseBlockEntity(type, pos, state) {
  val inputs = ByteArray(6)
  val outputs = ByteArray(6)
  val bundledInputs = IntArray(6)
  val bundledOutputs = IntArray(6)

  /** Outputs are set from the computer thread, at any point during a tick. */
  @Volatile
  private var outputDirty = false
  private var inputDirty = false

  val computers: MutableSet<IComputerAccess> = Collections.newSetFromMap(ConcurrentHashMap())
  val peripheral = RedstoneIntegratorPeripheral(this)

  fun updateInput() {
    val world = level ?: return
    if (world.isClientSide() || isRemoved || !world.hasChunkAt(worldPosition)) return

    var changed = false
    Direction.entries.forEach { dir ->
      val offset = worldPosition.relative(dir)
      val offsetSide = dir.opposite
      val dirIdx = dir.ordinal

      val newInput = getRedstoneInput(world, offset, offsetSide).toByte()
      if (newInput != inputs[dirIdx]) {
        inputs[dirIdx] = newInput
        changed = true
      }

      val newBundled = BundledRedstone.getOutput(world, offset, offsetSide) and 0xFFFF
      if (bundledInputs[dirIdx] != newBundled) {
        bundledInputs[dirIdx] = newBundled
        changed = true
      }
    }

    if (changed) enqueueInputTick()
  }

  fun updateOnce() {
    val world = level ?: return
    if (world.isClientSide() || isRemoved || !world.hasChunkAt(worldPosition)) return

    if (outputDirty) {
      // Clear this first, in case the outputs change again while we're updating our neighbours.
      outputDirty = false
      for (dir in Direction.entries) {
        propagateRedstoneOutput(world, worldPosition, dir)
      }

      // Our own signal can come back to us through solid blocks. These won't tell us when it changes.
      updateInput()
    }

    if (inputDirty) {
      val computers = computers.iterator()
      while (computers.hasNext()) {
        val computer = computers.next()
        try {
          computer.queueEvent("redstone", computer.attachmentName)
        } catch (e: RuntimeException) {
          log.error("Could not queue redstone event", e)
          computers.remove()
        }
      }
      inputDirty = false
    }
  }

  fun enqueueInputTick() {
    if (!inputDirty) {
      inputDirty = true
      RedstoneIntegratorTicker.enqueueTick(this)
    }
  }

  fun enqueueOutputTick() {
    outputDirty = true
    RedstoneIntegratorTicker.enqueueTick(this)
  }

  override fun onChunkLoaded() {
    super.onChunkLoaded()

    // Update the output to ensure all redstone is turned off.
    enqueueOutputTick()
  }

  fun getRedstoneOutput(side: Direction): Int {
    return outputs[side.ordinal].toInt()
  }

  fun getBundledRedstoneOutput(@Nonnull side: Direction): Int {
    return bundledOutputs[side.ordinal]
  }

  companion object {
    /**
     * Gets the redstone input for an adjacent block
     *
     * @param world The world we exist in
     * @param pos   The position of the neighbour
     * @param side  The side we are reading from
     * @return The effective redstone power
     * @see net.minecraft.world.level.block.DiodeBlock.getInputLevel
     */
    private fun getRedstoneInput(world: Level, pos: BlockPos, side: Direction): Int {
      val power = world.getSignal(pos, side)
      if (power >= 15) return power

      val neighbour = world.getBlockState(pos)
      return if (neighbour.block === Blocks.REDSTONE_WIRE) {
        max(power, neighbour.getValue(RedstoneWireBlock.POWER))
      } else {
        power
      }
    }

    /**
     * Propagate ordinary output
     *
     * @param world The world we exist in
     * @param pos   Our position
     * @param side  The side to propagate to
     * @see net.minecraft.world.level.block.DiodeBlock.updateTarget
     */
    private fun propagateRedstoneOutput(world: Level, pos: BlockPos, side: Direction) {
      val block = world.getBlockState(pos)
      val neighbourPos = pos.relative(side)
      world.neighborChanged(neighbourPos, block.block, null)
      world.updateNeighborsAtExceptFromFacing(neighbourPos, block.block, side.opposite, null)
    }
  }
}
