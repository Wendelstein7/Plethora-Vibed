package wendelstein7.plethora.gameplay.modules.glasses.objects.object2d

import wendelstein7.plethora.gameplay.modules.glasses.objects.ObjectRegistry.LINE_LOOP_2D
import wendelstein7.plethora.gameplay.modules.glasses.objects.Scalable
import wendelstein7.plethora.util.DirtyingProperty
import net.minecraft.network.FriendlyByteBuf
import javax.annotation.Nonnull

class LineLoop2d(
  id: Int,
  parent: Int
) : Polygon2d(id, parent, LINE_LOOP_2D), Scalable {
  /** Line thickness */
  override var scale by DirtyingProperty(1f)

  override fun writeInitial(@Nonnull buf: FriendlyByteBuf) {
    super.writeInitial(buf)
    buf.writeFloat(scale)
  }

  override fun readInitial(@Nonnull buf: FriendlyByteBuf) {
    super.readInitial(buf)
    scale = buf.readFloat()
  }
}
