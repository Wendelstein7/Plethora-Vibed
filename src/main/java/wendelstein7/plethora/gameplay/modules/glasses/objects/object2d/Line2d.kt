package wendelstein7.plethora.gameplay.modules.glasses.objects.object2d

import com.google.common.base.Objects
import wendelstein7.plethora.gameplay.modules.glasses.objects.ColourableObject
import wendelstein7.plethora.gameplay.modules.glasses.objects.ObjectRegistry.LINE_2D
import wendelstein7.plethora.gameplay.modules.glasses.objects.Scalable
import wendelstein7.plethora.util.ByteBufUtils
import wendelstein7.plethora.util.DirtyingProperty
import wendelstein7.plethora.util.Vec2d
import net.minecraft.network.FriendlyByteBuf
import javax.annotation.Nonnull

class Line2d(
  id: Int,
  parent: Int
) : ColourableObject(id, parent, LINE_2D), Scalable, MultiPoint2d {
  private var start = Vec2d.ZERO
  private var end = Vec2d.ZERO

  /** Line thickness */
  override var scale by DirtyingProperty(1f)

  @Nonnull
  override fun getPoint(idx: Int): Vec2d = if (idx == 0) start else end

  override fun setVertex(idx: Int, @Nonnull point: Vec2d) {
    if (idx == 0) {
      if (!Objects.equal(start, point)) {
        start = point
        setDirty()
      }
    } else {
      if (!Objects.equal(end, point)) {
        end = point
        setDirty()
      }
    }
  }

  override val vertices: Int
    get() = 2

  override fun writeInitial(@Nonnull buf: FriendlyByteBuf) {
    super.writeInitial(buf)
    ByteBufUtils.writeVec2d(buf, start)
    ByteBufUtils.writeVec2d(buf, end)
    buf.writeFloat(scale)
  }

  override fun readInitial(@Nonnull buf: FriendlyByteBuf) {
    super.readInitial(buf)
    start = ByteBufUtils.readVec2d(buf)
    end = ByteBufUtils.readVec2d(buf)
    scale = buf.readFloat()
  }
}
