package wendelstein7.plethora.gameplay.modules.glasses.objects.object3d

import wendelstein7.plethora.gameplay.modules.glasses.objects.BaseObject
import wendelstein7.plethora.gameplay.modules.glasses.objects.ObjectGroup
import wendelstein7.plethora.gameplay.modules.glasses.objects.ObjectRegistry.FRAME_3D
import wendelstein7.plethora.util.ByteBufUtils
import wendelstein7.plethora.util.DirtyingProperty
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.world.phys.Vec3

class ObjectFrame3d(
  id: Int,
  parent: Int
) : BaseObject(id, parent, FRAME_3D), ObjectGroup.Frame2d, Positionable3d, Rotatable3d, DepthTestable {
  override var position by DirtyingProperty(Vec3.ZERO!!)
  override var rotation: Vec3? by DirtyingProperty(null)
  override var hasDepthTest by DirtyingProperty(true)

  /** Each frame needs a texture on the player's graphics card. */
  override val weight get() = 50

  override fun readInitial(buf: FriendlyByteBuf) {
    position = ByteBufUtils.readVec3d(buf)
    rotation = ByteBufUtils.readOptVec3d(buf)
    hasDepthTest = buf.readBoolean()
  }

  override fun writeInitial(buf: FriendlyByteBuf) {
    ByteBufUtils.writeVec3d(buf, position)
    ByteBufUtils.writeOptVec3d(buf, rotation)
    buf.writeBoolean(hasDepthTest)
  }

}
