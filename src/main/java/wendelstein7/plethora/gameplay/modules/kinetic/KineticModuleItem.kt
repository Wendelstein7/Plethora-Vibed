package wendelstein7.plethora.gameplay.modules.kinetic

import wendelstein7.plethora.Plethora.config
import wendelstein7.plethora.gameplay.modules.ModuleItem
import wendelstein7.plethora.gameplay.registry.PlethoraModules
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.InteractionHand
import net.minecraft.resources.Identifier
import net.minecraft.world.InteractionResult
import net.minecraft.world.item.ItemUseAnimation
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.Level

private const val MAX_TICKS = 72000
private const val USE_TICKS = 30

class KineticModuleItem(settings: Properties) : ModuleItem("kinetic", settings) {
  override fun getModule(): Identifier = PlethoraModules.KINETIC_M

  override fun getUseAnimation(stack: ItemStack) = ItemUseAnimation.BOW
  override fun getUseDuration(stack: ItemStack, entity: LivingEntity) = MAX_TICKS

  override fun use(world: Level, player: Player, hand: InteractionHand): InteractionResult {
    // TODO: Check module blacklist here

    player.startUsingItem(hand)
    return InteractionResult.CONSUME
  }

  override fun releaseUsing(stack: ItemStack, world: Level, player: LivingEntity, remainingUseTicks: Int): Boolean {
    if (world !is ServerLevel) return true
    // TODO: Check module blacklist here

    var ticks = (MAX_TICKS - remainingUseTicks).toFloat()
    if (ticks > USE_TICKS) ticks = USE_TICKS.toFloat()
    if (ticks < 0) ticks = 0f

    KineticMethods.launch(
      player, player.yRot, player.xRot,
      (ticks / USE_TICKS * config.kinetic.launchMax).toFloat()
    )
    return true
  }
}
