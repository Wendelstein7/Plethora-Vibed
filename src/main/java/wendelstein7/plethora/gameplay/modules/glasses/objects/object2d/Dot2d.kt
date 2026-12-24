package wendelstein7.plethora.gameplay.modules.glasses.objects.object2d

import wendelstein7.plethora.gameplay.modules.glasses.objects.ColourableObject
import wendelstein7.plethora.gameplay.modules.glasses.objects.ObjectRegistry.DOT_2D
import wendelstein7.plethora.gameplay.modules.glasses.objects.Scalable
import wendelstein7.plethora.util.ByteBufUtils
import wendelstein7.plethora.util.DirtyingProperty
import wendelstein7.plethora.util.Vec2d
import net.minecraft.network.FriendlyByteBuf

class Dot2d(
  id: Int,
  parent: Int
) : ColourableObject(id, parent, DOT_2D), Positionable2d, Scalable {
  override var position by DirtyingProperty(Vec2d.ZERO!!)
  override var scale by DirtyingProperty(1f)

  override fun writeInitial(buf: FriendlyByteBuf) {
    super.writeInitial(buf)
    ByteBufUtils.writeVec2d(buf, position)
    buf.writeFloat(scale)
  }

  override fun readInitial(buf: FriendlyByteBuf) {
    super.readInitial(buf)
    position = ByteBufUtils.readVec2d(buf)
    scale = buf.readFloat()
  }
}
