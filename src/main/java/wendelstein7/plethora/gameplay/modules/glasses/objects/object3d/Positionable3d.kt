package wendelstein7.plethora.gameplay.modules.glasses.objects.object3d

import dan200.computercraft.api.lua.IArguments
import wendelstein7.plethora.api.method.ArgumentExt.getVec3d
import wendelstein7.plethora.api.method.BasicMethod
import wendelstein7.plethora.api.method.FutureMethodResult
import wendelstein7.plethora.api.method.IUnbakedContext
import wendelstein7.plethora.api.method.toResult
import wendelstein7.plethora.core.ContextHelpers.safeFromTarget
import net.minecraft.world.phys.Vec3

/**
 * An object which can be positioned in 3D.
 */
interface Positionable3d {
  var position: Vec3

  companion object {
    val GET_POSITION = BasicMethod.of(
      "getPosition", "function():number, number, number -- Get the position of this object.",
      { unbaked, _ -> getPosition(unbaked) }, false
    )
    private fun getPosition(unbaked: IUnbakedContext<Positionable3d>) =
      safeFromTarget(unbaked).position.toResult()

    val SET_POSITION = BasicMethod.of(
      "setPosition", "function(x:number, y:number, z:number) -- Set the position of this object.",
      { unbaked, args -> setPosition(unbaked, args) }, false
    )
    private fun setPosition(unbaked: IUnbakedContext<Positionable3d>, args: IArguments): FutureMethodResult {
      safeFromTarget(unbaked).position = args.getVec3d(0)
      return FutureMethodResult.empty()
    }
  }
}
