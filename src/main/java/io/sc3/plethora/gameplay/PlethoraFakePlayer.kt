package io.sc3.plethora.gameplay

import com.mojang.authlib.GameProfile
import io.sc3.plethora.Plethora.modId
import io.sc3.plethora.api.Constants.FAKEPLAYER_UUID
import io.sc3.plethora.mixin.EntityAccessor
import io.sc3.plethora.mixin.ServerPlayerInteractionManagerAccessor
import net.fabricmc.fabric.api.entity.FakePlayer
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.LiquidBlock
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityDimensions
import net.minecraft.world.entity.Pose
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK
import net.minecraft.server.level.ServerLevel
import net.minecraft.network.chat.HoverEvent
import net.minecraft.network.chat.HoverEvent.Action.SHOW_ENTITY
import net.minecraft.network.chat.HoverEvent.Action.SHOW_TEXT
import net.minecraft.network.chat.Component
import net.minecraft.util.Tuple
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import java.lang.ref.WeakReference

class PlethoraFakePlayer(
  world: ServerLevel,
  ownerEntity: Entity?,
  profile: GameProfile?
) : FakePlayer(
  world,
  if (profile != null && profile.isComplete) profile else PROFILE
) {
  private val owner: WeakReference<Entity>? = ownerEntity
    ?.also { customName = it.name }
    ?.let { WeakReference(it) }

  private var digPosition: BlockPos? = null
  private var digBlock: Block? = null

  private var currentDamage = -1
  private var currentDamageState = -1

  init {
    (this as EntityAccessor).setStandingEyeHeight(0.0f)
  }

  override fun createHoverEvent(): HoverEvent = owner?.get()
    ?.let { HoverEvent(SHOW_ENTITY, HoverEvent.EntityTooltipInfo(it.type, it.uuid, it.name)) }
    ?: HoverEvent(SHOW_TEXT, Component.nullToEmpty("PlethoraFakePlayer - No owner!"))

  override fun getViewXRot(tickDelta: Float): Float = xRot // No pitch lerping
  override fun getViewYRot(tickDelta: Float): Float = yRot // No yaw lerping, and don't use head yaw like livingEntity does
  override fun getEyeY() = y
  override fun getEyeHeight(pose: Pose) = 0.0f
  override fun getStandingEyeHeight(pose: Pose, dimensions: EntityDimensions) = 0.0f

  fun updateCooldown() {
    swingTime = 20
  }

  private fun setState(block: Block?, pos: BlockPos?) {
    val spim = gameMode as ServerPlayerInteractionManagerAccessor
    spim.setMining(false)
    spim.blockBreakingProgress = -1

    digPosition = pos
    digBlock = block
    currentDamage = -1
    currentDamageState = -1
  }

  fun dig(pos: BlockPos, side: Direction?): Tuple<Boolean, String> {
    val world = commandSenderWorld
    val state = world.getBlockState(pos)
    val block = state.block

    val topY = world.maxBuildHeight

    if (block !== digBlock || pos != digPosition) setState(block, pos)

    if (!world.isEmptyBlock(pos) && block !is LiquidBlock) {
      if (block === Blocks.BEDROCK || state.getDestroySpeed(world, pos) <= -1) {
        return Tuple(false, "Unbreakable block detected")
      }

      val spim = gameMode as ServerPlayerInteractionManagerAccessor
      for (i in 0..9) {
        if (currentDamageState == -1) {
          // TODO: block breaking is now sequenced. may need to increment the sequence each time
          gameMode.handleBlockBreakAction(pos, START_DESTROY_BLOCK, side, topY, 0)
          currentDamageState = spim.blockBreakingProgress
        } else {
          currentDamage++

          val hardness = state.getDestroyProgress(this, world, pos) * (currentDamage + 1)
          val hardnessState = (hardness * 10).toInt()
          if (hardnessState != currentDamageState) {
            world.destroyBlockProgress(id, pos, hardnessState)
            currentDamageState = hardnessState
          }

          if (hardness >= 1) {
            gameMode.destroyBlock(pos)
            setState(null, null)
            break
          }
        }
      }

      return Tuple(true, "block")
    }

    return Tuple(false, "Nothing to dig here")
  }

  companion object {
    val PROFILE = GameProfile(FAKEPLAYER_UUID, "[$modId]")
  }
}
