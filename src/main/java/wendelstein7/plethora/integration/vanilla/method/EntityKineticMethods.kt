package wendelstein7.plethora.integration.vanilla.method

import dan200.computercraft.api.lua.IArguments
import wendelstein7.plethora.api.method.ArgumentExt.optHand
import wendelstein7.plethora.api.method.FutureMethodResult
import wendelstein7.plethora.api.method.IUnbakedContext
import wendelstein7.plethora.api.module.IModuleContainer
import wendelstein7.plethora.api.module.SubtargetedModuleMethod
import wendelstein7.plethora.gameplay.modules.kinetic.KineticMethods
import wendelstein7.plethora.gameplay.registry.PlethoraModules.KINETIC_M
import wendelstein7.plethora.integration.PlayerInteractionHelpers
import wendelstein7.plethora.util.Helpers.normaliseAngle
import wendelstein7.plethora.util.PlayerHelpers
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.PositionMoveRotation
import net.minecraft.world.entity.Relative
import net.minecraft.world.phys.Vec3
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.util.Mth
import java.util.*

object EntityKineticMethods {
  /** Everything apart from the rotation is relative, and so is left as-is. */
  private val LOOK_FLAGS = EnumSet.of(
    Relative.X, Relative.Y, Relative.Z, Relative.DELTA_X, Relative.DELTA_Y, Relative.DELTA_Z
  )

  val LOOK = SubtargetedModuleMethod.of(
    "look", KINETIC_M, LivingEntity::class.java,
    "function(yaw:number, pitch:number) -- Look in a direction.", ::look
  )
  private fun look(unbaked: IUnbakedContext<IModuleContainer>, args: IArguments): FutureMethodResult {
    val entity = KineticMethods.getContext(unbaked).entity

    val yaw = normaliseAngle(args.getFiniteDouble(0)).toFloat()
    val pitch = Mth.clamp(normaliseAngle(args.getFiniteDouble(1)), -90.0, 90.0).toFloat()

    if (entity is ServerPlayer) {
      entity.connection.teleport(PositionMoveRotation(Vec3.ZERO, Vec3.ZERO, yaw, pitch), LOOK_FLAGS)
      // Methods such as use() go by the direction of the head. This would otherwise only follow once the client responds.
      entity.setYHeadRot(yaw)
    } else {
      entity.yRot = yaw
      entity.setYBodyRot(yaw)
      entity.setYHeadRot(yaw)
      entity.xRot = pitch
    }

    return FutureMethodResult.empty()
  }

  val USE = SubtargetedModuleMethod.of(
    "use", KINETIC_M, LivingEntity::class.java,
    "function([duration:integer[, hand:string]]):boolean, string|nil -- Right click with the item you are holding. " +
      "Returns whether this did something, and what it was used on.",
    ::use
  )
  private fun use(unbaked: IUnbakedContext<IModuleContainer>, args: IArguments): FutureMethodResult {
    val ctx = KineticMethods.getContext(unbaked)
    val playerCtx = KineticMethods.getPlayer(ctx)
    val player = playerCtx.player
    val fakePlayer = playerCtx.fakePlayer

    val duration = args.optInt(0, 0)
    val hand = args.optHand(1)

    return try {
      val hit = PlayerHelpers.raycast(player)
      PlayerInteractionHelpers.use(player, hit, hand, duration)
    } finally {
      player.stopUsingItem()
      fakePlayer?.updateCooldown()
    }
  }

  val SWING = SubtargetedModuleMethod.of(
    "swing", KINETIC_M, LivingEntity::class.java,
    "function():boolean, string|nil -- Left click with the item in your main hand. Returns whether this did " +
      "something, and what it was used on."
  ) { unbaked, _ -> swing(unbaked) }
  private fun swing(unbaked: IUnbakedContext<IModuleContainer>): FutureMethodResult {
    val ctx = KineticMethods.getContext(unbaked)
    val playerCtx = KineticMethods.getPlayer(ctx)
    val player = playerCtx.player
    val fakePlayer = playerCtx.fakePlayer

    return try {
      val baseHit = PlayerHelpers.raycast(player)
      when (baseHit.type) {
        HitResult.Type.ENTITY -> {
          val hit = baseHit as EntityHitResult
          val result = PlayerInteractionHelpers.attack(player, hit.entity, hit)
          FutureMethodResult.result(result.a, result.b)
        }
        HitResult.Type.BLOCK -> {
          val hit = baseHit as BlockHitResult
          if (fakePlayer != null) {
            val result = fakePlayer.dig(hit.blockPos, hit.direction)
            FutureMethodResult.result(result.a, result.b)
          } else {
            FutureMethodResult.result(false, "Nothing to do here")
          }
        }
        else -> FutureMethodResult.result(false, "Nothing to do here")
      }
    } finally {
      player.stopUsingItem()
      fakePlayer?.updateCooldown()
    }
  }
}
