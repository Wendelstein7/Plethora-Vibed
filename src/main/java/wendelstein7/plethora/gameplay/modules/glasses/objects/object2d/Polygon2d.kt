package wendelstein7.plethora.gameplay.modules.glasses.objects.object2d

import com.google.common.base.Objects
import wendelstein7.plethora.gameplay.modules.glasses.objects.ColourableObject
import wendelstein7.plethora.gameplay.modules.glasses.objects.ObjectRegistry.POLYGON_2D
import wendelstein7.plethora.util.ByteBufUtils
import wendelstein7.plethora.util.Vec2d
import net.minecraft.network.FriendlyByteBuf
import wendelstein7.plethora.util.ext.readList
import wendelstein7.plethora.util.ext.writeList
import javax.annotation.Nonnull

open class Polygon2d(
  id: Int,
  parent: Int,
  type: Byte = POLYGON_2D
) : ColourableObject(id, parent, type), MultiPointResizable2d {
  protected var points = mutableListOf<Vec2d>()

  override fun setVertex(idx: Int, point: Vec2d) {
    if (!Objects.equal(points[idx], point)) {
      points[idx] = point
      setDirty()
    }
  }

  override val vertices: Int
    get() = points.size

  override fun getPoint(idx: Int): Vec2d = points[idx]

  override fun addPoint(idx: Int, @Nonnull point: Vec2d) {
    if (idx == points.size) {
      points.add(point)
    } else {
      points.add(idx, point)
    }
    setDirty()
  }

  override fun removePoint(idx: Int) {
    points.removeAt(idx)
    setDirty()
  }

  override fun writeInitial(buf: FriendlyByteBuf) {
    super.writeInitial(buf)
    buf.writeList(points) { ByteBufUtils.writeVec2d(buf, it) }
  }

  override fun readInitial(buf: FriendlyByteBuf) {
    super.readInitial(buf)
    points = buf.readList(MAX_SIZE) { ByteBufUtils.readVec2d(buf) }
  }
}
