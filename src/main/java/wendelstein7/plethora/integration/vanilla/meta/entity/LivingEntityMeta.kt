package wendelstein7.plethora.integration.vanilla.meta.entity

import wendelstein7.plethora.api.meta.BaseMetaProvider
import wendelstein7.plethora.api.method.ContextHelpers
import wendelstein7.plethora.api.method.IPartialContext
import wendelstein7.plethora.integration.trinkets.TrinketsIntegration
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity

/**
 * A basic provider for living entities
 */
object LivingEntityMeta : BaseMetaProvider<LivingEntity>(
  description = "Provides the health, equipment and condition of mobs and players."
) {
  override fun getMeta(context: IPartialContext<LivingEntity>): Map<String, *> {
    return with (context.target) {
      mapOf(
        "armor" to mapOf(
          "boots"      to context.wrappedStack(EquipmentSlot.FEET),
          "leggings"   to context.wrappedStack(EquipmentSlot.LEGS),
          "chestplate" to context.wrappedStack(EquipmentSlot.CHEST),
          "helmet"     to context.wrappedStack(EquipmentSlot.HEAD),
        ),
        "trinkets" to TrinketsIntegration.getInventories(this).mapValues { (_, group) ->
          group.mapValues { (_, items) -> ContextHelpers.getInventoryItems(context, items) }
        },
        "heldItem"     to context.wrappedStack(EquipmentSlot.MAINHAND),
        "offhandItem"  to context.wrappedStack(EquipmentSlot.OFFHAND),

        "potionEffects" to activeEffectsMap.keys.map { it.value().displayName.string },
        "absorption"    to absorptionAmount,
        "health"        to health,
        "maxHealth"     to maxHealth,

        "isAirborne"     to !onGround(),
        "isBurning"      to isOnFire,
        "isAlive"        to isAlive,
        "isInWater"      to isInWater,
        "isOnLadder"     to onClimbable(),
        "isSleeping"     to isSleeping,
        "isRiding"       to isPassenger(),
        "isSneaking"     to isShiftKeyDown,
        "isSprinting"    to isSprinting,
        "isWet"          to isInWaterOrRain,
        "isChild"        to isBaby,
        "isDead"         to isDeadOrDying,
        "isElytraFlying" to isFallFlying,
      )
    }
  }

  private fun IPartialContext<LivingEntity>.wrappedStack(slot: EquipmentSlot) =
    ContextHelpers.wrapStack(this, target.getItemBySlot(slot))
}
