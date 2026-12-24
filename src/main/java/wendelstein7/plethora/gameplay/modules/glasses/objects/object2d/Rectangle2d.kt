package wendelstein7.plethora.gameplay.modules.glasses.objects.object2d

import dan200.computercraft.api.lua.IArguments
import wendelstein7.plethora.api.method.ArgumentExt.getVec2d
import wendelstein7.plethora.api.method.BasicMethod
import wendelstein7.plethora.api.method.FutureMethodResult
import wendelstein7.plethora.api.method.IUnbakedContext
import wendelstein7.plethora.core.ContextHelpers.safeFromTarget
import wendelstein7.plethora.gameplay.modules.glasses.objects.ColourableObject
import wendelstein7.plethora.gameplay.modules.glasses.objects.ObjectRegistry.RECTANGLE_2D
import wendelstein7.plethora.util.ByteBufUtils
import wendelstein7.plethora.util.DirtyingProperty
import wendelstein7.plethora.util.Vec2d
import net.minecraft.network.FriendlyByteBuf

class Rectangle2d(
  id: Int,
  parent: Int
) : ColourableObject(id, parent, RECTANGLE_2D), Positionable2d {
  override var position by DirtyingProperty(Vec2d.ZERO!!)

  private var width: Double = 0.0
  private var height: Double = 0.0

  var size
    get() = Vec2d(width, height)
    set(value) {
      if (value != size) {
        width = value.x
        height = value.y
        setDirty()
      }
    }

  override fun writeInitial(buf: FriendlyByteBuf) {
    super.writeInitial(buf)
    ByteBufUtils.writeVec2d(buf, position)
    buf.writeDouble(width)
    buf.writeDouble(height)
  }

  override fun readInitial(buf: FriendlyByteBuf) {
    super.readInitial(buf)
    position = ByteBufUtils.readVec2d(buf)
    width = buf.readDouble()
    height = buf.readDouble()
  }


  companion object {
    val GET_SIZE = BasicMethod.of(
      "getSize", "function():number, number -- Get the width and height of this rectangle.",
      { unbaked, _ -> getSize(unbaked) }, false
    )
    private fun getSize(unbaked: IUnbakedContext<Rectangle2d>): FutureMethodResult {
      val rect = safeFromTarget(unbaked)
      return FutureMethodResult.result(rect.width, rect.height)
    }

    val SET_SIZE = BasicMethod.of(
      "setSize", "function(width:number, height:number) -- Set the size of this rectangle.",
      { unbaked, args -> setSize(unbaked, args) }, false
    )
    private fun setSize(unbaked: IUnbakedContext<Rectangle2d>, args: IArguments): FutureMethodResult {
      safeFromTarget(unbaked).size = args.getVec2d(0)
      return FutureMethodResult.empty()
    }
  }
}
