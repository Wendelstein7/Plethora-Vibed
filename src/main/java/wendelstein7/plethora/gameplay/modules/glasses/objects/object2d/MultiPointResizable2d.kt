package wendelstein7.plethora.gameplay.modules.glasses.objects.object2d

import dan200.computercraft.api.lua.IArguments
import dan200.computercraft.api.lua.LuaException
import wendelstein7.plethora.api.method.ArgumentExt.assertIntBetween
import wendelstein7.plethora.api.method.ArgumentExt.getVec2d
import wendelstein7.plethora.api.method.ArgumentExt.getVec2dTable
import wendelstein7.plethora.api.method.BasicMethod
import wendelstein7.plethora.api.method.FutureMethodResult
import wendelstein7.plethora.api.method.IUnbakedContext
import wendelstein7.plethora.core.ContextHelpers.safeFromTarget
import wendelstein7.plethora.gameplay.modules.glasses.GlassesMethodsHelpers.getContext
import wendelstein7.plethora.gameplay.modules.glasses.objects.BaseObject
import wendelstein7.plethora.gameplay.modules.glasses.objects.BaseObject.Companion.weightOf
import wendelstein7.plethora.util.Vec2d

const val MAX_SIZE = 255

interface MultiPointResizable2d : MultiPoint2d {
  fun removePoint(idx: Int)
  fun addPoint(idx: Int, point: Vec2d)

  fun addPointsFromArgs(args: IArguments, optArgCount: Int = 0): Int {
    var i = 0
    while (i < args.count()) {
      val arg = args[i]
      if (i >= args.count() - optArgCount && arg is Number) {
        break
      } else {
        if (i >= MAX_SIZE) throw LuaException("Too many vertices")
        addPoint(i, args.getVec2dTable(i))
      }
      i++
    }
    return i
  }

  companion object {
    val GET_POINT_COUNT = BasicMethod.of(
      "getPointCount", "function():integer -- Get the number of points.",
      { unbaked, _ -> getPointCount(unbaked) }, false
    )
    private fun getPointCount(unbaked: IUnbakedContext<MultiPointResizable2d>) =
      FutureMethodResult.result(safeFromTarget(unbaked).vertices)

    val REMOVE_POINT = BasicMethod.of(
      "removePoint", "function(index:integer) -- Remove one of the points.",
      { unbaked, args -> removePoint(unbaked, args) }, false
    )
    private fun removePoint(unbaked: IUnbakedContext<MultiPointResizable2d>, args: IArguments): FutureMethodResult {
      val ctx = getContext(unbaked, MultiPointResizable2d::class.java)
      val obj = ctx.target
      val idx = args.assertIntBetween(0, 1, obj.vertices, "Index out of range (%s)")
      ctx.canvas.resize(obj as BaseObject, weightOf(obj.vertices - 1))
      obj.removePoint(idx - 1)
      return FutureMethodResult.empty()
    }

    val INSERT_POINT = BasicMethod.of(
      "insertPoint", "function([index:integer, ]x:number, y:number) -- Add a point, at the end unless an index is " +
                       "given.",
      { unbaked, args -> insertPoint(unbaked, args) }, false
    )
    private fun insertPoint(unbaked: IUnbakedContext<MultiPointResizable2d>, args: IArguments): FutureMethodResult {
      val ctx = getContext(unbaked, MultiPointResizable2d::class.java)
      val obj = ctx.target
      if (obj.vertices >= MAX_SIZE) throw LuaException("Too many vertices")

      val idx: Int
      val pos: Vec2d
      if (args.count() >= 3) {
        idx = args.assertIntBetween(0, 1, obj.vertices, "Index out of range (%s)")
        pos = args.getVec2d(1)
      } else {
        // Add it after the last vertex
        idx = obj.vertices + 1
        pos = args.getVec2d(0)
      }

      ctx.canvas.resize(obj as BaseObject, weightOf(obj.vertices + 1))
      obj.addPoint(idx - 1, pos)
      return FutureMethodResult.empty()
    }
  }
}
