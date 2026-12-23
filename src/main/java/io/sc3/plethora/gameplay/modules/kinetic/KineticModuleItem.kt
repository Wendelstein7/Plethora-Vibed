package io.sc3.plethora.gameplay.modules.kinetic

import io.sc3.plethora.Plethora.config
import io.sc3.plethora.gameplay.modules.ModuleItem
import io.sc3.plethora.gameplay.registry.PlethoraModules
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.InteractionHand
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.item.UseAnim
import net.minecraft.world.level.Level

private const val MAX_TICKS = 72000
private const val USE_TICKS = 30

class KineticModuleItem(settings: Properties) : ModuleItem("kinetic", settings) {
  override fun getModule(): ResourceLocation = PlethoraModules.KINETIC_M

  override fun getUseAnimation(stack: ItemStack) = UseAnim.BOW
  override fun getUseDuration(stack: ItemStack) = MAX_TICKS

  override fun use(world: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
    val stack = player.getItemInHand(hand)

    // TODO: Check module blacklist here

    player.startUsingItem(hand)
    return InteractionResultHolder.success(stack)
  }

  override fun releaseUsing(stack: ItemStack, world: Level, player: LivingEntity, remainingUseTicks: Int) {
    if (world.isClientSide) return
    // TODO: Check module blacklist here

    var ticks = (MAX_TICKS - remainingUseTicks).toFloat()
    if (ticks > USE_TICKS) ticks = USE_TICKS.toFloat()
    if (ticks < 0) ticks = 0f

    KineticMethods.launch(
      player, player.yRot, player.xRot,
      (ticks / USE_TICKS * config.kinetic.launchMax).toFloat()
    )
  }
}
