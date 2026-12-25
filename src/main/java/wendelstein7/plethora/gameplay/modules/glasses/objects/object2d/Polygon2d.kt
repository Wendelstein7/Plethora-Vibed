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
  /** This is replaced rather than modified, as it may be sent to the client while a program changes it. */
  @Volatile
  private var points = listOf<Vec2d>()

  override val weight get() = weightOf(points.size)

  override fun setVertex(idx: Int, point: Vec2d) {
    if (!Objects.equal(points[idx], point)) {
      points = points.toMutableList().also { it[idx] = point }
      setDirty()
    }
  }

  override val vertices: Int
    get() = points.size

  override fun getPoint(idx: Int): Vec2d = points[idx]

  override fun addPoint(idx: Int, @Nonnull point: Vec2d) {
    points = points.toMutableList().also { it.add(idx, point) }
    setDirty()
  }

  override fun removePoint(idx: Int) {
    points = points.toMutableList().also { it.removeAt(idx) }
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
