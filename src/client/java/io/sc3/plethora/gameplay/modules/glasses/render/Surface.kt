package io.sc3.plethora.gameplay.modules.glasses.render

import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.renderpearl.api.pipeline.RenderPipeline
import io.sc3.plethora.gameplay.client.render.OverlayBatch
import io.sc3.plethora.gameplay.client.render.OverlayRenderTypes
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.font.TextRenderable
import net.minecraft.client.gui.navigation.ScreenRectangle
import net.minecraft.client.gui.render.TextureSetup
import net.minecraft.client.renderer.RenderPipelines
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

/** Draws straight to the player's screen. */
class GuiSurface(private val graphics: GuiGraphicsExtractor) : Surface {
  private val font = Minecraft.getInstance().font

  override val pose: Matrix3x2fStack = graphics.pose()

  override fun quads(vertices: FloatArray, color: Int) {
    val transformed = Matrix3x2f(pose)
    val bounds = getBounds(vertices, transformed) ?: return
    graphics.guiRenderState.addGuiElement(QuadsRenderState(transformed, vertices, color, bounds))
  }

  override fun text(text: String, color: Int, shadow: Boolean) = graphics.text(font, text, 0, 0, color, shadow)

  override fun item(stack: ItemStack) = graphics.item(stack, 0, 0)

  private fun getBounds(vertices: FloatArray, pose: Matrix3x2f): ScreenRectangle? {
    var minX = Float.POSITIVE_INFINITY; var minY = Float.POSITIVE_INFINITY
    var maxX = Float.NEGATIVE_INFINITY; var maxY = Float.NEGATIVE_INFINITY
    for (i in vertices.indices step 2) {
      val x = pose.m00() * vertices[i] + pose.m10() * vertices[i + 1] + pose.m20()
      val y = pose.m01() * vertices[i] + pose.m11() * vertices[i + 1] + pose.m21()
      minX = minOf(minX, x); maxX = maxOf(maxX, x)
      minY = minOf(minY, y); maxY = maxOf(maxY, y)
    }

    // Clamp to the screen, which also prevents overflows
    val left = floor(minX).coerceIn(0f, graphics.guiWidth().toFloat()).toInt()
    val top = floor(minY).coerceIn(0f, graphics.guiHeight().toFloat()).toInt()
    val right = ceil(maxX).coerceIn(0f, graphics.guiWidth().toFloat()).toInt()
    val bottom = ceil(maxY).coerceIn(0f, graphics.guiHeight().toFloat()).toInt()
    return if (right > left && bottom > top) ScreenRectangle(left, top, right - left, bottom - top) else null
  }

  private class QuadsRenderState(
    private val pose: Matrix3x2f,
    private val vertices: FloatArray,
    private val color: Int,
    private val bounds: ScreenRectangle
  ) : GuiElementRenderState {
    override fun buildVertices(consumer: VertexConsumer) {
      for (i in vertices.indices step 2) {
        consumer.addVertexWith2DPose(pose, vertices[i], vertices[i + 1]).setColor(color)
      }
    }

    override fun pipeline(): RenderPipeline = RenderPipelines.GUI
    override fun textureSetup(): TextureSetup = TextureSetup.noTexture()
    override fun scissorArea(): ScreenRectangle? = null
    override fun bounds() = bounds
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
