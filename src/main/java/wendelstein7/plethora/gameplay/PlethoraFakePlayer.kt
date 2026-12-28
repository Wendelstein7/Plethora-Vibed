package wendelstein7.plethora.gameplay

import com.mojang.authlib.GameProfile
import wendelstein7.plethora.Plethora.modId
import wendelstein7.plethora.api.Constants.FAKEPLAYER_UUID
import wendelstein7.plethora.mixin.ServerPlayerInteractionManagerAccessor
import net.fabricmc.fabric.api.entity.FakePlayer
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.LiquidBlock
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityDimensions
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.ItemStack
import net.minecraft.world.entity.Pose
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK
import net.minecraft.server.level.ServerLevel
import net.minecraft.network.chat.HoverEvent
import net.minecraft.network.chat.Component
import wendelstein7.plethora.util.Tuple
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import java.lang.ref.WeakReference

class PlethoraFakePlayer(
  world: ServerLevel,
  ownerEntity: Entity?,
  profile: GameProfile?
) : FakePlayer(
  world,
  profile ?: PROFILE
) {
  private val owner: WeakReference<Entity>? = ownerEntity
    ?.also { customName = it.name }
    ?.let { WeakReference(it) }

  private var digPosition: BlockPos? = null
  private var digBlock: Block? = null

  private var currentDamage = -1
  private var currentDamageState = -1

  init {
    refreshDimensions() // Apply our eye height
    updateCooldown()
  }

  override fun createHoverEvent(): HoverEvent = owner?.get()
    ?.let { HoverEvent.ShowEntity(HoverEvent.EntityTooltipInfo(it.type, it.uuid, it.name)) }
    ?: HoverEvent.ShowText(Component.literal("PlethoraFakePlayer - No owner!"))

  override fun getViewXRot(tickDelta: Float): Float = xRot // No pitch lerping
  override fun getViewYRot(tickDelta: Float): Float = yRot // No yaw lerping, and don't use head yaw like livingEntity does
  override fun getEyeY() = y
  override fun getDefaultDimensions(pose: Pose): EntityDimensions =
    super.getDefaultDimensions(pose).withEyeHeight(0.0f)

  private var mainHandAttributes = ItemStack.EMPTY

  /** Apply the attributes (such as attack damage) of [stack], replacing those previously set by this method. */
  fun setMainHandAttributes(stack: ItemStack) {
    mainHandAttributes.forEachModifier(EquipmentSlot.MAINHAND) { attribute, modifier ->
      attributes.getInstance(attribute)?.removeModifier(modifier.id())
    }

    // Take a copy, as the stack may change (or break) when it is used.
    mainHandAttributes = stack.copy()

    mainHandAttributes.forEachModifier(EquipmentSlot.MAINHAND) { attribute, modifier ->
      attributes.getInstance(attribute)?.addOrUpdateTransientModifier(modifier)
    }
  }

  /** Fake players are not ticked, so skip the attack cooldown. Otherwise all attacks would only do a fraction of the damage. */
  fun updateCooldown() {
    attackStrengthTicker = 20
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

  fun dig(pos: BlockPos, side: Direction): Tuple<Boolean, String> {
    val world = level()
    val state = world.getBlockState(pos)
    val block = state.block

    val topY = world.maxY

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

          // Some blocks break at once. There may be another one in its place already, so leave that for the next time.
          if (world.getBlockState(pos).block !== block) {
            setState(null, null)
            break
          }

          // Other mods (or the spawn protection) don't let us start
          if (currentDamageState == -1) return Tuple(false, "Cannot break protected block")
        } else {
          currentDamage++

          val hardness = state.getDestroyProgress(this, world, pos) * (currentDamage + 1)
          val hardnessState = (hardness * 10).toInt()
          if (hardnessState != currentDamageState) {
            world.destroyBlockProgress(id, pos, hardnessState)
            currentDamageState = hardnessState
          }

          if (hardness >= 1) {
            // Most mods only check this once the block would break
            val broken = gameMode.destroyBlock(pos)
            setState(null, null)
            if (!broken) return Tuple(false, "Cannot break protected block")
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
