package wendelstein7.plethora.integration.computercraft.method

import dan200.computercraft.api.lua.IArguments
import dan200.computercraft.api.turtle.ITurtleAccess
import wendelstein7.plethora.api.IPlayerOwnable
import wendelstein7.plethora.api.method.ContextKeys.ORIGIN
import wendelstein7.plethora.api.method.FutureMethodResult
import wendelstein7.plethora.api.method.IContext
import wendelstein7.plethora.api.method.IUnbakedContext
import wendelstein7.plethora.api.module.IModuleContainer
import wendelstein7.plethora.api.module.SubtargetedModuleMethod
import wendelstein7.plethora.core.ContextHelpers
import wendelstein7.plethora.gameplay.registry.PlethoraModules.KINETIC_M
import wendelstein7.plethora.integration.PlayerInteractionHelpers
import wendelstein7.plethora.integration.computercraft.TurtleFakePlayerProvider
import net.minecraft.world.InteractionHand
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult

object TurtleKineticMethods {
  val USE = SubtargetedModuleMethod.of(
    "use", KINETIC_M, ITurtleAccess::class.java,
    "function([duration:integer]):boolean, string|nil -- Right click with the item in the selected slot. " +
      "Returns whether this did something, and what it was used on.",
    ::use
  )
  private fun use(unbaked: IUnbakedContext<IModuleContainer>, args: IArguments): FutureMethodResult {
    val (_, turtle, ownable) = getContext(unbaked)
    val fakePlayer = TurtleFakePlayerProvider.getPlayer(turtle, ownable)

    val duration = args.optInt(0, 0)

    // Sync the turtle's inventory with the fake player
    TurtleFakePlayerProvider.load(fakePlayer, turtle, turtle.direction)

    return try {
      val hit = TurtleFakePlayerProvider.raycast(fakePlayer, turtle, turtle.direction)
      PlayerInteractionHelpers.use(fakePlayer, hit, InteractionHand.MAIN_HAND, duration) { release ->
        // The turtle got its items back in the meantime, and may have turned, moved or been broken.
        if (turtle.isRemoved) return@use false
        TurtleFakePlayerProvider.load(fakePlayer, turtle, turtle.direction)
        try {
          release()
        } finally {
          TurtleFakePlayerProvider.unload(fakePlayer, turtle)
        }
      }
    } finally {
      TurtleFakePlayerProvider.unload(fakePlayer, turtle)
      fakePlayer.updateCooldown()
    }
  }

  val SWING = SubtargetedModuleMethod.of(
    "swing", KINETIC_M, ITurtleAccess::class.java,
    "function():boolean, string|nil -- Left click with the item in the selected slot. Returns whether this did " +
      "something, and what it was used on."
  ) { unbaked, _ -> swing(unbaked) }
  private fun swing(unbaked: IUnbakedContext<IModuleContainer>): FutureMethodResult {
    val (_, turtle, ownable) = getContext(unbaked)
    val fakePlayer = TurtleFakePlayerProvider.getPlayer(turtle, ownable)

    // Sync the turtle's inventory with the fake player
    TurtleFakePlayerProvider.load(fakePlayer, turtle, turtle.direction)

    return try {
      val baseHit = TurtleFakePlayerProvider.raycast(fakePlayer, turtle, turtle.direction)
      when (baseHit.type) {
        HitResult.Type.ENTITY -> {
          val hit = baseHit as EntityHitResult
          val result = PlayerInteractionHelpers.attack(fakePlayer, hit.entity, hit)
          FutureMethodResult.result(result.a, result.b)
        }

        HitResult.Type.BLOCK -> {
          val hit = baseHit as BlockHitResult
          val result = fakePlayer.dig(hit.blockPos, hit.direction)
          FutureMethodResult.result(result.a, result.b)
        }

        else -> {
          FutureMethodResult.result(false, "Nothing to do here")
        }
      }
    } finally {
      fakePlayer.stopUsingItem()
      TurtleFakePlayerProvider.unload(fakePlayer, turtle)
      fakePlayer.updateCooldown()
    }
  }

  fun getContext(unbaked: IUnbakedContext<IModuleContainer>): TurtleKineticMethodContext {
    val ctx = unbaked.bake()
    val turtle = ContextHelpers.fromSubtarget(ctx, ITurtleAccess::class.java, ORIGIN)
    val ownable = ContextHelpers.fromContext(ctx, IPlayerOwnable::class.java, ORIGIN)
    return TurtleKineticMethodContext(ctx, turtle, ownable)
  }

  data class TurtleKineticMethodContext(
    val context: IContext<IModuleContainer>,
    val turtle: ITurtleAccess,
    val ownable: IPlayerOwnable?
  )
}
