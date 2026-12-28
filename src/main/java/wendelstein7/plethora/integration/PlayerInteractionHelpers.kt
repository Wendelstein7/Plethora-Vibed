package wendelstein7.plethora.integration

import wendelstein7.plethora.api.method.FutureMethodResult
import net.fabricmc.fabric.api.entity.FakePlayer
import net.fabricmc.fabric.api.event.player.UseBlockCallback
import net.fabricmc.fabric.api.event.player.UseEntityCallback
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionHand
import wendelstein7.plethora.util.Tuple
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.phys.Vec3
import net.minecraft.world.item.trading.Merchant
import net.minecraft.world.level.Level
import net.minecraft.world.level.GameType

object PlayerInteractionHelpers {
  /**
   * Right click with an item.
   *
   * @param duration How long to hold the item for, if this is possible.
   * @param release  Called when it is time to let go of the item, with a function which does so. Players who only have their
   *                 items during a call have to get them back here.
   */
  fun use(
    player: ServerPlayer, baseHit: HitResult, hand: InteractionHand, duration: Int,
    release: (() -> Boolean) -> Boolean = { it() }
  ): FutureMethodResult {
    // Normally the game checks this before it gets here
    if (player.gameMode.gameModeForPlayer == GameType.SPECTATOR) return FutureMethodResult.result(false)

    val stack = player.getItemInHand(hand)
    val world = player.level()

    when (baseHit.type) {
      HitResult.Type.ENTITY -> {
        val hit = baseHit as EntityHitResult
        val target = hit.entity

        val pos = hit.location.subtract(target.position())

        // Allow other mods to prevent (or handle) this, in the same way as for a normal player.
        val result = UseEntityCallback.EVENT.invoker().interact(player, world, hand, target, hit)
        if (result.consumesAction()) return FutureMethodResult.result(true, "entity")
        if (result != InteractionResult.PASS) return FutureMethodResult.result(false)

        val consumed = player.interactOn(target, hand, pos).consumesAction()
        // Fake players can't open the screen, and so would never stop trading. Nobody else could trade in the meantime.
        if (player is FakePlayer && target is Merchant && target.tradingPlayer === player) target.tradingPlayer = null
        if (consumed) return FutureMethodResult.result(true, "entity")
      }

      HitResult.Type.BLOCK -> {
        // When right next to a block the hit direction gets inverted. Try both to see if one works.
        val hit = baseHit as BlockHitResult
        val pos = hit.blockPos
        val side = hit.direction
        val insideBlock = hit.isInside

        if (!world.isEmptyBlock(pos) && world.worldBorder.isWithinBounds(pos) && world.mayInteract(player, pos)) {
          var result = rightClickBlock(player, world, stack, hand, pos, side, hit.location, insideBlock)
          if (result.consumesAction()) return FutureMethodResult.result(true, "block")

          result = rightClickBlock(player, world, stack, hand, pos, side.opposite, hit.location, insideBlock)
          if (result.consumesAction()) return FutureMethodResult.result(true, "block")
        }
      }

      else -> {}
    }

    // TODO: if (stack.isEmpty() && baseHit.getType() == MISS) onEmptyClick
    if (!stack.isEmpty) {
      val result = player.gameMode.useItem(player, world, stack, hand)
      if (result.consumesAction()) {
        val active = player.useItem
        return if (!active.isEmpty) {
          FutureMethodResult.delayed(duration) {
            val released = release {
              // If we're still holding this item, it's still there, and we haven't started using something
              // else.
              if (
                player.getItemInHand(hand) == active && !active.isEmpty &&
                (player.useItem == active || player.useItem.isEmpty)
              ) {
                val remaining = active.getUseDuration(player) - duration
                // Fake players are not ticked, but some items (such as crossbows) do their work while they are held.
                if (player is FakePlayer) active.onUseTick(player.level(), player, remaining)
                // Then stop it!
                active.releaseUsing(player.level(), player, remaining)
                player.stopUsingItem()
                true
              } else {
                false
              }
            }
            if (released) FutureMethodResult.result(true, "item") else FutureMethodResult.result(false)
          }
        } else {
          FutureMethodResult.result(true, "item")
        }
      }
    }

    return FutureMethodResult.result(false)
  }

  /**
   * Modified version of [ServerPlayerInteractionManager.interactBlock] with creative checks and advancement
   * criteria removed.
   */
  private fun rightClickBlock(player: ServerPlayer, world: Level, stack: ItemStack, hand: InteractionHand,
                              pos: BlockPos, side: Direction, hitPos: Vec3, insideBlock: Boolean): InteractionResult {
    val blockState = world.getBlockState(pos)
    val hitResult = BlockHitResult(hitPos, side, pos, insideBlock)

    // Allow other mods to prevent (or handle) this, in the same way as for a normal player.
    val callbackResult = UseBlockCallback.EVENT.invoker().interact(player, world, hand, hitResult)
    if (callbackResult != InteractionResult.PASS) return callbackResult

    val bypass = (player.isSecondaryUseActive()
        && (!player.mainHandItem.isEmpty || !player.offhandItem.isEmpty))
    if (!bypass) {
      val itemResult = blockState.useItemOn(stack, world, player, hand, hitResult)
      if (itemResult.consumesAction()) return itemResult

      if (itemResult is InteractionResult.TryEmptyHandInteraction && hand == InteractionHand.MAIN_HAND) {
        val blockResult = blockState.useWithoutItem(world, player, hitResult)
        if (blockResult.consumesAction()) return blockResult
      }
    }

    return if (!stack.isEmpty && !player.cooldowns.isOnCooldown(stack)) {
      val itemUsageContext = UseOnContext(player, hand, hitResult)
      // Plethora: Removed isCreative check here
      stack.useOn(itemUsageContext)
    } else {
      InteractionResult.PASS
    }
  }

  /**
   * Attack an entity with a player
   *
   * @param player    The player who is attacking
   * @param hitEntity The entity which was attacked
   * @return If this entity could be attacked.
   */
  @JvmStatic
  fun attack(player: ServerPlayer, hitEntity: Entity?, hitResult: EntityHitResult): Tuple<Boolean, String> =
    if (hitEntity != null && player.gameMode.gameModeForPlayer != GameType.SPECTATOR) {
      // TODO: Use the original entity for the main attacker
      player.attack(hitEntity)
      Tuple(true, "entity")
    } else {
      Tuple(false, "Nothing to attack here")
    }
}
