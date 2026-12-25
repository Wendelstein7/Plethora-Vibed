package wendelstein7.plethora.gameplay.modules.glasses.render

import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.renderpearl.api.pipeline.RenderPipeline
import it.unimi.dsi.fastutil.floats.FloatArrayList
import it.unimi.dsi.fastutil.ints.IntArrayList
import wendelstein7.plethora.gameplay.client.render.OverlayBatch
import wendelstein7.plethora.gameplay.client.render.OverlayRenderTypes
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.font.TextRenderable
import net.minecraft.client.gui.navigation.ScreenRectangle
import net.minecraft.client.gui.render.TextureSetup
import net.minecraft.client.renderer.item.ItemStackRenderState
import net.minecraft.client.renderer.state.gui.GuiElementRenderState
import net.minecraft.util.LightCoordsUtil
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import org.joml.Matrix3x2f
import org.joml.Matrix3x2fStack
import org.joml.Matrix4f
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

/** Something [Canvas2dRenderer] can draw on. Everything is transformed by [pose]. */
interface Surface {
  val pose: Matrix3x2fStack

  /** Draw some quads, given as the X and Y coordinates of each of their corners. Colours are ARGB. */
  fun quads(vertices: FloatArray, color: Int)

  /** Draw a line of text at the origin. */
  fun text(text: String, color: Int, shadow: Boolean)

  /** Draw a 16x16 item at the origin. */
  fun item(stack: ItemStack)
}

/**
 * Draws straight to the player's screen. Call [finish] at the end.
 *
 * Minecraft compares every new element with all previous ones, to find out which can be drawn together. This becomes very
 * slow with thousands of them, so we combine shapes and regularly start over.
 */
class GuiSurface(private val graphics: GuiGraphicsExtractor) : Surface {
  private val font = Minecraft.getInstance().font

  /** Shapes which have not been drawn yet: the position of each corner, and the colour of each quad. */
  private var vertices = FloatArrayList()
  private var colors = IntArrayList()
  private var bounds: ScreenRectangle? = null

  /** The number of elements in the current stratum. */
  private var elements = 0

  override val pose: Matrix3x2fStack = graphics.pose()

  override fun quads(vertices: FloatArray, color: Int) {
    val transformed = FloatArray(vertices.size)
    for (i in vertices.indices step 2) {
      transformed[i] = pose.m00() * vertices[i] + pose.m10() * vertices[i + 1] + pose.m20()
      transformed[i + 1] = pose.m01() * vertices[i] + pose.m11() * vertices[i + 1] + pose.m21()
    }

    val bounds = getBounds(transformed) ?: return
    this.bounds = this.bounds?.union(bounds) ?: bounds
    this.vertices.addElements(this.vertices.size, transformed)
    repeat(transformed.size / 8) { colors.add(color) }
  }

  override fun text(text: String, color: Int, shadow: Boolean) {
    startElement()
    graphics.text(font, text, 0, 0, color, shadow)
  }

  override fun item(stack: ItemStack) {
    startElement()
    graphics.item(stack, 0, 0)
  }

  /** Draw all shapes which are still waiting. */
  fun finish() {
    val bounds = bounds ?: return
    this.bounds = null
    countElement()
    graphics.guiRenderState.addGuiElement(QuadsRenderState(vertices, colors, bounds))
    vertices = FloatArrayList()
    colors = IntArrayList()
  }

  private fun startElement() {
    finish() // Those are below this element
    countElement()
  }

  private fun countElement() {
    if (elements++ < MAX_ELEMENTS) return
    elements = 1
    graphics.nextStratum()
  }

  private fun getBounds(vertices: FloatArray): ScreenRectangle? {
    var minX = Float.POSITIVE_INFINITY; var minY = Float.POSITIVE_INFINITY
    var maxX = Float.NEGATIVE_INFINITY; var maxY = Float.NEGATIVE_INFINITY
    for (i in vertices.indices step 2) {
      minX = minOf(minX, vertices[i]); maxX = maxOf(maxX, vertices[i])
      minY = minOf(minY, vertices[i + 1]); maxY = maxOf(maxY, vertices[i + 1])
    }

    // Clamp to the screen, which also prevents overflows
    val left = floor(minX).coerceIn(0f, graphics.guiWidth().toFloat()).toInt()
    val top = floor(minY).coerceIn(0f, graphics.guiHeight().toFloat()).toInt()
    val right = ceil(maxX).coerceIn(0f, graphics.guiWidth().toFloat()).toInt()
    val bottom = ceil(maxY).coerceIn(0f, graphics.guiHeight().toFloat()).toInt()
    return if (right > left && bottom > top) ScreenRectangle(left, top, right - left, bottom - top) else null
  }

  private fun ScreenRectangle.union(other: ScreenRectangle): ScreenRectangle {
    val left = min(left(), other.left()); val top = min(top(), other.top())
    return ScreenRectangle(left, top, max(right(), other.right()) - left, max(bottom(), other.bottom()) - top)
  }

  private class QuadsRenderState(
    private val vertices: FloatArrayList,
    private val colors: IntArrayList,
    private val bounds: ScreenRectangle
  ) : GuiElementRenderState {
    override fun buildVertices(consumer: VertexConsumer) {
      for (i in 0 until vertices.size / 2) {
        consumer.addVertexWith2DPose(IDENTITY, vertices.getFloat(i * 2), vertices.getFloat(i * 2 + 1))
          .setColor(colors.getInt(i / 4))
      }
    }

    override fun pipeline(): RenderPipeline = OverlayRenderTypes.GUI
    override fun textureSetup(): TextureSetup = TextureSetup.noTexture()
    override fun scissorArea(): ScreenRectangle? = null
    override fun bounds() = bounds
  }

  private companion object {
    /** Strata can't be drawn together, so this shouldn't be too low either. */
    const val MAX_ELEMENTS = 128

    val IDENTITY = Matrix3x2f()
  }
}

/** Draws to a texture. */
class BatchSurface(private val batch: OverlayBatch) : Surface {
  private val mc = Minecraft.getInstance()

  override val pose = Matrix3x2fStack(16)

  override fun quads(vertices: FloatArray, color: Int) {
    val buffer = batch.geometry(OverlayRenderTypes.quads(depthTest = false))
    for (i in vertices.indices step 2) {
      buffer.addVertexWith2DPose(pose, vertices[i], vertices[i + 1]).setColor(color)
    }
  }

  override fun text(text: String, color: Int, shadow: Boolean) {
    val matrix = Matrix4f().mul(pose)
    mc.font.prepareText(text, 0f, 0f, color, shadow, 0).visit(object : Font.GlyphVisitor {
      override fun acceptRenderable(renderable: TextRenderable) {
        val buffer = batch.geometry(renderable.renderType(Font.DisplayMode.SEE_THROUGH))
        renderable.render(matrix, buffer, LightCoordsUtil.FULL_BRIGHT, true)
      }
    })
  }

  override fun item(stack: ItemStack) {
    val state = ItemStackRenderState()
    mc.itemModelResolver.updateForTopItem(state, stack, ItemDisplayContext.GUI, mc.level, mc.player, 0)
    if (state.isEmpty) return

    batch.item(state) {
      mulPose(Matrix4f().mul(pose))
      translate(8f, 8f, 0f)
      scale(16f, -16f, 16f)
    }
  }
}
