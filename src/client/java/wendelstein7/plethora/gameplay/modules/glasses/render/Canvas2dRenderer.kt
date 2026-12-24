package wendelstein7.plethora.gameplay.modules.glasses.render

import wendelstein7.plethora.gameplay.modules.glasses.canvas.CanvasClient
import wendelstein7.plethora.gameplay.modules.glasses.objects.BaseObject
import wendelstein7.plethora.gameplay.modules.glasses.objects.ColourableObject
import wendelstein7.plethora.gameplay.modules.glasses.objects.object2d.Dot2d
import wendelstein7.plethora.gameplay.modules.glasses.objects.object2d.Item2d
import wendelstein7.plethora.gameplay.modules.glasses.objects.object2d.Line2d
import wendelstein7.plethora.gameplay.modules.glasses.objects.object2d.LineLoop2d
import wendelstein7.plethora.gameplay.modules.glasses.objects.object2d.MultiPoint2d
import wendelstein7.plethora.gameplay.modules.glasses.objects.object2d.ObjectGroup2d
import wendelstein7.plethora.gameplay.modules.glasses.objects.object2d.Polygon2d
import wendelstein7.plethora.gameplay.modules.glasses.objects.object2d.Rectangle2d
import wendelstein7.plethora.gameplay.modules.glasses.objects.object2d.Text2d
import wendelstein7.plethora.gameplay.modules.glasses.objects.object2d.Text2d.Companion.TAB_WIDTH
import wendelstein7.plethora.gameplay.modules.glasses.objects.object2d.Triangle2d
import wendelstein7.plethora.util.Vec2d
import net.minecraft.client.Minecraft
import net.minecraft.world.item.ItemStack
import org.joml.Matrix3x2f
import kotlin.math.hypot

/** The colour of this object as 0xAARRGGBB, rather than the 0xRRGGBBAA used by our Lua API. */
internal val ColourableObject.argb
  get() = Integer.rotateRight(colour, 8)

/** Draws the objects in a 2D group to a [Surface]. */
class Canvas2dRenderer(private val canvas: CanvasClient, private val surface: Surface) {
  private val pose = surface.pose

  private var depth = 0

  fun drawChildren(id: Int) {
    if (depth >= MAX_DEPTH) return
    depth++
    canvas.forEachChild(id, ::draw)
    depth--
  }

  private fun draw(obj: BaseObject) {
    when (obj) {
      is Rectangle2d -> {
        val size = obj.size
        rectangle(obj.position.x, obj.position.y, size.x, size.y, obj.argb)
      }
      is Dot2d -> {
        val size = obj.scale.toDouble()
        rectangle(obj.position.x - size / 2, obj.position.y - size / 2, size, size, obj.argb)
      }
      is Line2d -> line(obj.getPoint(0), obj.getPoint(1), obj.scale, obj.argb)
      is Triangle2d -> polygon(obj, obj.argb)
      is LineLoop2d -> lineLoop(obj.points(), obj.scale, obj.argb)
      is Polygon2d -> polygon(obj, obj.argb)
      is Text2d -> text(obj)
      is Item2d -> at(obj.position, obj.scale) { surface.item(ItemStack(obj.item)) }
      is ObjectGroup2d -> at(obj.position, 1f) { drawChildren(obj.id) }
      else -> {}
    }
  }

  private inline fun at(position: Vec2d, scale: Float, block: () -> Unit) {
    // Minecraft's stack only has room for a few matrices, while groups can be nested a lot more. Remember the previous
    // one ourselves instead.
    val previous = Matrix3x2f(pose)
    pose.translate(position.x.toFloat(), position.y.toFloat())
    pose.scale(scale)
    block()
    pose.set(previous)
  }

  private fun rectangle(x: Double, y: Double, width: Double, height: Double, color: Int) {
    val minX = x.toFloat(); val minY = y.toFloat()
    val maxX = (x + width).toFloat(); val maxY = (y + height).toFloat()
    quads(floatArrayOf(minX, minY, minX, maxY, maxX, maxY, maxX, minY), color)
  }

  /** Draw a convex polygon, as a fan of triangles around its first point. */
  private fun polygon(obj: MultiPoint2d, color: Int) {
    val points = obj.points()
    if (points.size < 3) return

    val a = points[0]
    val vertices = FloatArray((points.size - 2) * 8)
    for (i in 1 until points.size - 1) {
      // We can only draw quads, so use one corner twice.
      listOf(a, points[i], points[i + 1], points[i + 1]).forEachIndexed { j, point ->
        vertices[(i - 1) * 8 + j * 2] = point.x.toFloat()
        vertices[(i - 1) * 8 + j * 2 + 1] = point.y.toFloat()
      }
    }
    quads(vertices, color)
  }

  private fun line(start: Vec2d, end: Vec2d, width: Float, color: Int) {
    val offset = normal(start, end) * (width / 2.0)
    if (start != end) quads(floats(start - offset, start + offset, end + offset, end - offset), color)
  }

  /**
   * Draw lines between consecutive points, and from the last point back to the first.
   *
   * Lines share their corners, so there are no gaps between thick lines, and translucent ones don't overlap.
   */
  private fun lineLoop(allPoints: List<Vec2d>, width: Float, color: Int) {
    val points = allPoints.filterIndexed { i, point -> point != allPoints[(i + 1) % allPoints.size] }
    if (points.size < 2) return
    if (points.size == 2) return line(points[0], points[1], width, color)

    val size = points.size
    val half = width / 2.0
    val normals = List(size) { normal(points[it], points[(it + 1) % size]) }

    // For each point, the offset from the middle of the line to its edge. This is null if the corner is so sharp that
    // it'd stick out too far, in which case we cut it off instead.
    val corners = List(size) { i ->
      val sum = normals[(i + size - 1) % size] + normals[i]
      val lengthSqr = sum.x * sum.x + sum.y * sum.y
      if (lengthSqr > MIN_CORNER) sum * (width / lengthSqr) else null
    }

    val vertices = ArrayList<Vec2d>(size * 4)
    for (i in 0 until size) {
      val start = points[i]; val end = points[(i + 1) % size]
      val straight = normals[i] * half
      val startOffset = corners[i] ?: straight; val endOffset = corners[(i + 1) % size] ?: straight
      vertices += listOf(start - startOffset, start + startOffset, end + endOffset, end - endOffset)

      if (corners[i] == null) {
        // Fill the gap on the outside of the corner
        val previous = normals[(i + size - 1) % size]
        val side = if (previous.x * normals[i].y - previous.y * normals[i].x > 0) -half else half
        vertices += listOf(start, start + previous * side, start + normals[i] * side, start)
      }
    }
    quads(floats(*vertices.toTypedArray()), color)
  }

  /** The direction perpendicular to a line, with a length of 1. */
  private fun normal(start: Vec2d, end: Vec2d): Vec2d {
    val dx = end.x - start.x; val dy = end.y - start.y
    val length = hypot(dx, dy)
    return if (length == 0.0) Vec2d.ZERO else Vec2d(-dy / length, dx / length)
  }

  private fun floats(vararg points: Vec2d) =
    FloatArray(points.size * 2) { i -> (if (i % 2 == 0) points[i / 2].x else points[i / 2].y).toFloat() }

  private fun quads(vertices: FloatArray, color: Int) {
    if (color ushr 24 != 0 && vertices.all { it.isFinite() }) surface.quads(vertices, color)
  }

  private fun text(obj: Text2d) {
    val color = obj.argb
    if (color ushr 24 == 0) return

    val font = Minecraft.getInstance().font
    at(obj.position, obj.scale) {
      obj.lines.forEachIndexed { i, line ->
        var x = 0
        for (section in line) {
          if (section.isNotEmpty()) {
            val previous = Matrix3x2f(pose)
            pose.translate(x.toFloat(), i * obj.lineHeight.toFloat())
            surface.text(section, color, obj.dropShadow)
            pose.set(previous)
            x += font.width(section)
          }

          // Round the X coordinate to the next tab stop.
          x = x / TAB_WIDTH * TAB_WIDTH + TAB_WIDTH
        }
      }
    }
  }

  private fun MultiPoint2d.points() = List(vertices, ::getPoint)

  private operator fun Vec2d.plus(other: Vec2d) = Vec2d(x + other.x, y + other.y)
  private operator fun Vec2d.minus(other: Vec2d) = Vec2d(x - other.x, y - other.y)
  private operator fun Vec2d.times(scale: Double) = Vec2d(x * scale, y * scale)

  companion object {
    /** Groups nested deeper than this are not drawn, as drawing too many would overflow the stack. */
    private const val MAX_DEPTH = 512

    /** Corners may stick out at most 4 times as far as the edge of the line, this is (2 / 4)². */
    private const val MIN_CORNER = 0.25
  }
}
