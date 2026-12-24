package wendelstein7.plethora.gameplay.modules.glasses.objects.object2d

import com.google.common.base.Objects
import wendelstein7.plethora.gameplay.modules.glasses.objects.ColourableObject
import wendelstein7.plethora.gameplay.modules.glasses.objects.ObjectRegistry.TRIANGLE_2D
import wendelstein7.plethora.util.ByteBufUtils
import wendelstein7.plethora.util.Vec2d
import wendelstein7.plethora.util.Vec2d.ZERO
import net.minecraft.network.FriendlyByteBuf
import java.util.*

class Triangle2d(
  id: Int,
  parent: Int
) : ColourableObject(id, parent, TRIANGLE_2D), MultiPoint2d {
  private val points = arrayOf(ZERO, ZERO, ZERO)

  init {
    Arrays.fill(points, ZERO)
  }

  override fun getPoint(idx: Int) = points[idx]

  override fun setVertex(idx: Int, point: Vec2d) {
    if (!Objects.equal(points[idx], point)) {
      points[idx] = point
      setDirty()
    }
  }

  override val vertices: Int
    get() = 3

  override fun writeInitial(buf: FriendlyByteBuf) {
    super.writeInitial(buf)
    for (point in points) ByteBufUtils.writeVec2d(buf, point)
  }

  override fun readInitial(buf: FriendlyByteBuf) {
    super.readInitial(buf)
    for (i in points.indices) points[i] = ByteBufUtils.readVec2d(buf)
  }
}
