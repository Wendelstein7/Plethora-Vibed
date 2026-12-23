package io.sc3.plethora.gameplay.modules.glasses.render

import io.sc3.plethora.gameplay.modules.glasses.canvas.CanvasClient
import io.sc3.plethora.gameplay.modules.glasses.objects.BaseObject
import io.sc3.plethora.gameplay.modules.glasses.objects.ColourableObject
import io.sc3.plethora.gameplay.modules.glasses.objects.object2d.Dot2d
import io.sc3.plethora.gameplay.modules.glasses.objects.object2d.Item2d
import io.sc3.plethora.gameplay.modules.glasses.objects.object2d.Line2d
import io.sc3.plethora.gameplay.modules.glasses.objects.object2d.LineLoop2d
import io.sc3.plethora.gameplay.modules.glasses.objects.object2d.MultiPoint2d
import io.sc3.plethora.gameplay.modules.glasses.objects.object2d.ObjectGroup2d
import io.sc3.plethora.gameplay.modules.glasses.objects.object2d.Polygon2d
import io.sc3.plethora.gameplay.modules.glasses.objects.object2d.Rectangle2d
import io.sc3.plethora.gameplay.modules.glasses.objects.object2d.Text2d
import io.sc3.plethora.gameplay.modules.glasses.objects.object2d.Text2d.Companion.TAB_WIDTH
import io.sc3.plethora.gameplay.modules.glasses.objects.object2d.Triangle2d
import io.sc3.plethora.util.Vec2d
import net.minecraft.client.Minecraft
import net.minecraft.world.item.ItemStack
import kotlin.math.hypot

/** The colour of this object as 0xAARRGGBB, rather than the 0xRRGGBBAA used by our Lua API. */
internal val ColourableObject.argb
  get() = Integer.rotateRight(colour, 8)

/** Draws the objects in a 2D group to a [Surface]. */
class Canvas2dRenderer(private val canvas: CanvasClient, private val surface: Surface) {
  private val pose = surface.pose

  fun drawChildren(id: Int) = canvas.forEachChild(id, ::draw)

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
      is Line2d -> lines(listOf(obj.getPoint(0), obj.getPoint(1)), obj.scale, obj.argb)
      is Triangle2d -> polygon(obj, obj.argb)
      is LineLoop2d -> {
        val points = obj.points()
        if (points.size >= 2) lines(points + points.first(), obj.scale, obj.argb)
      }
      is Polygon2d -> polygon(obj, obj.argb)
      is Text2d -> text(obj)
      is Item2d -> at(obj.position, obj.scale) { surface.item(ItemStack(obj.item)) }
      is ObjectGroup2d -> at(obj.position, 1f) { drawChildren(obj.id) }
      else -> {}
    }
  }

  private inline fun at(position: Vec2d, scale: Float, block: () -> Unit) {
    pose.pushMatrix()
    pose.translate(position.x.toFloat(), position.y.toFloat())
    pose.scale(scale)
    block()
    pose.popMatrix()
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

  /** Draw lines between consecutive points. */
  private fun lines(points: List<Vec2d>, width: Float, color: Int) {
    val vertices = FloatArray((points.size - 1) * 8)
    for (i in 0 until points.size - 1) {
      val start = points[i]; val end = points[i + 1]
      val dx = end.x - start.x; val dy = end.y - start.y
      val length = hypot(dx, dy)
      if (length == 0.0) continue

      // The offset from the middle of the line to its edge
      val x = -dy / length * width / 2; val y = dx / length * width / 2
      vertices[i * 8 + 0] = (start.x - x).toFloat(); vertices[i * 8 + 1] = (start.y - y).toFloat()
      vertices[i * 8 + 2] = (start.x + x).toFloat(); vertices[i * 8 + 3] = (start.y + y).toFloat()
      vertices[i * 8 + 4] = (end.x + x).toFloat(); vertices[i * 8 + 5] = (end.y + y).toFloat()
      vertices[i * 8 + 6] = (end.x - x).toFloat(); vertices[i * 8 + 7] = (end.y - y).toFloat()
    }
    quads(vertices, color)
  }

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
            pose.pushMatrix()
            pose.translate(x.toFloat(), i * obj.lineHeight.toFloat())
            surface.text(section, color, obj.dropShadow)
            pose.popMatrix()
            x += font.width(section)
          }

          // Round the X coordinate to the next tab stop.
          x = x / TAB_WIDTH * TAB_WIDTH + TAB_WIDTH
        }
      }
    }
  }

  private fun MultiPoint2d.points() = List(vertices, ::getPoint)
}
