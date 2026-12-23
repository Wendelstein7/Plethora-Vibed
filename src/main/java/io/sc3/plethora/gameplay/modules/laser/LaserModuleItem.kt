package io.sc3.plethora.gameplay.modules.laser

import dan200.computercraft.api.client.TransformedModel
import io.sc3.plethora.Plethora
import io.sc3.plethora.api.module.IModuleHandler
import io.sc3.plethora.gameplay.modules.ModuleItem
import io.sc3.plethora.gameplay.registry.PlethoraModules
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionHand
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.item.UseAnim
import com.mojang.math.Transformation
import com.mojang.math.Axis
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

  override fun getModule(): ResourceLocation = PlethoraModules.LASER_M

  override fun getUseAnimation(stack: ItemStack): UseAnim = UseAnim.BOW
  override fun getUseDuration(stack: ItemStack) = MAX_TICKS

  override fun use(world: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
    val stack = player.getItemInHand(hand)

    // TODO: Check module blacklist here
    player.startUsingItem(hand)
    return InteractionResultHolder(InteractionResult.SUCCESS, stack)
  }

  override fun releaseUsing(stack: ItemStack, world: Level, player: LivingEntity, remainingUseTicks: Int) {
    if (world.isClientSide) return
    // TODO: Check module blacklist here

    // Get the number of ticks the laser has been used for
    // We use a float, so we'll have to cast it later anyway
    var ticks = (MAX_TICKS - remainingUseTicks).toFloat()
    if (ticks > USE_TICKS) ticks = USE_TICKS.toFloat()
    if (ticks < 0) ticks = 0f

    val inaccuracy = ((USE_TICKS - ticks) / USE_TICKS * LASER_MAX_SPREAD).toDouble()
    val potency = ticks / USE_TICKS * (cfg.maximumPotency - cfg.minimumPotency) + cfg.minimumPotency

    world.addFreshEntity(LaserEntity(world, player, inaccuracy.toFloat(), potency.toFloat()))
  }

  override fun getModel(): TransformedModel {
    // Flip the laser so it points forwards on turtles
    return TransformedModel.of(defaultInstance, transform)
  }

  companion object {
    private val transform by lazy {
      val matrices = PoseStack()
      matrices.pushPose()
      matrices.translate(0.5, 0.5, 0.5)
      matrices.mulPose(Axis.YP.rotationDegrees(180f))
      matrices.translate(-0.5, -0.5, -0.5)

      Transformation(matrices.last().pose())
    }
  }
}
