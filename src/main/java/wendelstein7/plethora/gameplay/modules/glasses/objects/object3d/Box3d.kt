package wendelstein7.plethora.gameplay.modules.glasses.objects.object3d

import dan200.computercraft.api.lua.IArguments
import wendelstein7.plethora.api.method.ArgumentExt.getVec3d
import wendelstein7.plethora.api.method.BasicMethod
import wendelstein7.plethora.api.method.FutureMethodResult
import wendelstein7.plethora.api.method.IUnbakedContext
import wendelstein7.plethora.api.method.toResult
import wendelstein7.plethora.core.ContextHelpers.safeFromTarget
import wendelstein7.plethora.gameplay.modules.glasses.objects.ColourableObject
import wendelstein7.plethora.gameplay.modules.glasses.objects.ObjectRegistry.BOX_3D
import wendelstein7.plethora.util.ByteBufUtils
import wendelstein7.plethora.util.DirtyingProperty
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.world.phys.Vec3

class Box3d(
  id: Int,
  parent: Int
) : ColourableObject(id, parent, BOX_3D), Positionable3d, DepthTestable {
  override var position by DirtyingProperty(Vec3.ZERO!!)
  override var hasDepthTest by DirtyingProperty(true)

  private var width: Double = 0.0
  private var height: Double = 0.0
  private var depth: Double = 0.0

  var size
    get() = Vec3(width, height, depth)
    set(value) {
      if (value != size) {
        width = value.x
        height = value.y
        depth = value.z
        setDirty()
      }
    }

  override fun readInitial(buf: FriendlyByteBuf) {
    super.readInitial(buf)
    position = ByteBufUtils.readVec3d(buf)
    width = buf.readDouble()
    height = buf.readDouble()
    depth = buf.readDouble()
    hasDepthTest = buf.readBoolean()
  }

  override fun writeInitial(buf: FriendlyByteBuf) {
    super.writeInitial(buf)
    ByteBufUtils.writeVec3d(buf, position)
    buf.writeDouble(width)
    buf.writeDouble(height)
    buf.writeDouble(depth)
    buf.writeBoolean(hasDepthTest)
  }


  companion object {
    val GET_SIZE = BasicMethod.of(
      "getSize", "function():number, number, number -- Get the width, height and depth of this box.",
      { unbaked, _ -> getSize(unbaked) }, false
    )
    private fun getSize(unbaked: IUnbakedContext<Box3d>): FutureMethodResult =
      safeFromTarget(unbaked).size.toResult()

    val SET_SIZE = BasicMethod.of(
      "setSize", "function(width:number, height:number, depth:number) -- Set the size of this box.",
      { unbaked, args -> setSize(unbaked, args) }, false
    )
    private fun setSize(unbaked: IUnbakedContext<Box3d>, args: IArguments): FutureMethodResult {
      val vec = args.getVec3d(0)
      safeFromTarget(unbaked).size = vec
      return FutureMethodResult.empty()
    }
  }
}
