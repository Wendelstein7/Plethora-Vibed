package wendelstein7.plethora.gameplay.modules.glasses.objects.object3d

import dan200.computercraft.api.lua.IArguments
import wendelstein7.plethora.api.method.BasicMethod
import wendelstein7.plethora.api.method.FutureMethodResult
import wendelstein7.plethora.api.method.IUnbakedContext
import wendelstein7.plethora.core.ContextHelpers.safeFromTarget

interface DepthTestable {
  var hasDepthTest: Boolean

  companion object {
    val IS_DEPTH_TESTED = BasicMethod.of(
      "isDepthTested", "function():boolean -- Check whether blocks can hide this object.",
      { unbaked, _ -> isDepthTested(unbaked) }, false
    )
    private fun isDepthTested(unbaked: IUnbakedContext<DepthTestable>) =
      FutureMethodResult.result(safeFromTarget(unbaked).hasDepthTest)

    val SET_DEPTH_TESTED = BasicMethod.of(
      "setDepthTested", "function(depthTested:boolean) -- Choose whether blocks can hide this object. Use `false` to " +
                          "see it through walls.",
      { unbaked, args -> setDepthTested(unbaked, args) }, false
    )
    private fun setDepthTested(unbaked: IUnbakedContext<DepthTestable>, args: IArguments): FutureMethodResult {
      safeFromTarget(unbaked).hasDepthTest = args.getBoolean(0)
      return FutureMethodResult.empty()
    }
  }
}
