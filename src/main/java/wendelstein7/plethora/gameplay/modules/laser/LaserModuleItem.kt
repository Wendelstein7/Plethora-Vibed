package wendelstein7.plethora.gameplay.modules.laser

import wendelstein7.plethora.Plethora
import wendelstein7.plethora.api.module.IModuleHandler
import wendelstein7.plethora.gameplay.modules.ModuleItem
import wendelstein7.plethora.gameplay.registry.PlethoraModules
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionHand
import net.minecraft.resources.Identifier
import net.minecraft.world.item.ItemUseAnimation
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.Level

private const val MAX_TICKS = 72000
private const val USE_TICKS = 30

/**
 * We multiply the gaussian by this number.
 * This is the change in velocity for each axis after normalisation.
 *
 * @see net.minecraft.world.entity.projectile.Projectile.setVelocity
 */
private const val LASER_MAX_SPREAD = (0.1 / 0.0075).toFloat()

class LaserModuleItem(settings: Properties) : ModuleItem("laser", settings), IModuleHandler {
  private val cfg
    get() = Plethora.config.laser

  override fun getModule(): Identifier = PlethoraModules.LASER_M

  override fun getUseAnimation(stack: ItemStack): ItemUseAnimation = ItemUseAnimation.BOW
  override fun getUseDuration(stack: ItemStack, entity: LivingEntity) = MAX_TICKS

  override fun use(world: Level, player: Player, hand: InteractionHand): InteractionResult {
    // TODO: Check module blacklist here
    player.startUsingItem(hand)
    return InteractionResult.CONSUME
  }

  override fun releaseUsing(stack: ItemStack, world: Level, player: LivingEntity, remainingUseTicks: Int): Boolean {
    if (world !is ServerLevel) return true
    // TODO: Check module blacklist here

    // Get the number of ticks the laser has been used for
    // We use a float, so we'll have to cast it later anyway
    var ticks = (MAX_TICKS - remainingUseTicks).toFloat()
    if (ticks > USE_TICKS) ticks = USE_TICKS.toFloat()
    if (ticks < 0) ticks = 0f

    val inaccuracy = ((USE_TICKS - ticks) / USE_TICKS * LASER_MAX_SPREAD).toDouble()
    val potency = ticks / USE_TICKS * (cfg.maximumPotency - cfg.minimumPotency) + cfg.minimumPotency

    world.addFreshEntity(LaserEntity(world, player, inaccuracy.toFloat(), potency.toFloat()))
    return true
  }
}
