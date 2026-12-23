package io.sc3.plethora.integration.vanilla.meta.entity

import dev.emi.trinkets.api.TrinketsApi
import io.sc3.plethora.api.meta.BaseMetaProvider
import io.sc3.plethora.api.method.ContextHelpers
import io.sc3.plethora.api.method.IPartialContext
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity

/**
 * A basic provider for living entities
 */
object LivingEntityMeta : BaseMetaProvider<LivingEntity>() {
  override fun getMeta(context: IPartialContext<LivingEntity>): Map<String, *> {
    return with (context.target) {
      mapOf(
        "armor" to mapOf(
          "boots"      to context.wrappedStack(EquipmentSlot.FEET),
          "leggings"   to context.wrappedStack(EquipmentSlot.LEGS),
          "chestplate" to context.wrappedStack(EquipmentSlot.CHEST),
          "helmet"     to context.wrappedStack(EquipmentSlot.HEAD),
        ),
        "trinkets" to TrinketsApi.getTrinketComponent(this).map {
          it.inventory.mapValues { (_, group) ->
            group.mapValues { (_, items) -> ContextHelpers.getInventoryItems(context, items) }
          }
        }.orElse(null),
        "heldItem"     to context.wrappedStack(EquipmentSlot.MAINHAND),
        "offhandItem"  to context.wrappedStack(EquipmentSlot.OFFHAND),

        "potionEffects" to activeEffectsMap.keys.map { it.displayName.string }.toList(),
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
        "isWet"          to isInWaterRainOrBubble,
        "isChild"        to isBaby,
        "isDead"         to isDeadOrDying,
        "isElytraFlying" to isFallFlying,
      )
    }
  }

  private fun IPartialContext<LivingEntity>.wrappedStack(slot: EquipmentSlot) =
    ContextHelpers.wrapStack(this, target.getItemBySlot(slot))
}
