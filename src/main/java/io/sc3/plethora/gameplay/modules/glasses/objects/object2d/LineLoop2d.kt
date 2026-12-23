package io.sc3.plethora.gameplay.modules.glasses.objects.object2d

import com.mojang.blaze3d.systems.RenderSystem
import io.sc3.plethora.gameplay.modules.glasses.canvas.CanvasClient
import io.sc3.plethora.gameplay.modules.glasses.objects.ObjectRegistry.LINE_LOOP_2D
import io.sc3.plethora.gameplay.modules.glasses.objects.Scalable
import io.sc3.plethora.util.DirtyingProperty
import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.minecraft.client.gui.GuiGraphics
import com.mojang.blaze3d.vertex.BufferUploader
import net.minecraft.client.renderer.GameRenderer
import com.mojang.blaze3d.vertex.Tesselator
import net.minecraft.client.renderer.MultiBufferSource
import com.mojang.blaze3d.vertex.VertexFormat
import com.mojang.blaze3d.vertex.DefaultVertexFormat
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

  @Environment(EnvType.CLIENT)
  override fun draw(canvas: CanvasClient, ctx: GuiGraphics, consumers: MultiBufferSource?) {
    if (points.size < 2) return

    setupFlat()
    RenderSystem.lineWidth(scale)

    val matrices = ctx.pose()
    val buffer = Tesselator.getInstance().builder
    val matrix = matrices.last().pose()
    val normal = matrices.last().normal()

    RenderSystem.setShader(GameRenderer::getRendertypeLinesShader)
    buffer.begin(VertexFormat.Mode.LINE_STRIP, DefaultVertexFormat.POSITION_COLOR_NORMAL)

    for (point in points) {
      buffer
        .vertex(matrix, point.x.toFloat(), point.y.toFloat(), 0f)
        .color(red, green, blue, alpha)
        .normal(normal, 0f, 1f, 0f).endVertex()
    }

    // No OpenGL LINE_LOOP anymore, so close the loop manually
    val first = points[0]
    buffer
      .vertex(matrix, first.x.toFloat(), first.y.toFloat(), 0f)
      .color(red, green, blue, alpha)
      .normal(normal, 0f, 1f, 0f).endVertex()

    BufferUploader.drawWithShader(buffer.end())
    RenderSystem.lineWidth(1f)
  }
}
