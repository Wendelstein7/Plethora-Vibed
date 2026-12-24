package wendelstein7.plethora.gameplay.modules.glasses.objects.object3d

import dan200.computercraft.api.lua.IArguments
import wendelstein7.plethora.api.method.ArgumentExt.getVec3dNullable
import wendelstein7.plethora.api.method.BasicMethod
import wendelstein7.plethora.api.method.FutureMethodResult
import wendelstein7.plethora.api.method.IUnbakedContext
import wendelstein7.plethora.api.method.toResult
import wendelstein7.plethora.core.ContextHelpers.safeFromTarget
import net.minecraft.world.phys.Vec3

interface Rotatable3d {
  var rotation: Vec3?


  companion object {
    val GET_ROTATION = BasicMethod.of(
      "getRotation", "function():number|nil, number|nil, number|nil -- Get the rotation of this object in degrees, " +
                       "or nil if it always faces the player.",
      { unbaked, _ -> getRotation(unbaked) }, false
    )
    private fun getRotation(unbaked: IUnbakedContext<Rotatable3d>) =
      safeFromTarget(unbaked).rotation.toResult()

    val SET_ROTATION = BasicMethod.of(
      "setRotation", "function([x:number, y:number, z:number]) -- Set the rotation of this object in degrees. " +
                       "Without arguments it always faces the player.",
      { unbaked, args -> setRotation(unbaked, args) }, false
    )
    private fun setRotation(unbaked: IUnbakedContext<Rotatable3d>, args: IArguments): FutureMethodResult {
      safeFromTarget(unbaked).rotation = args.getVec3dNullable(0)
      return FutureMethodResult.empty()
    }
  }
}
