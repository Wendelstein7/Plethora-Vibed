package io.sc3.plethora.gameplay.modules.glasses.objects.object2d

import io.sc3.plethora.gameplay.modules.glasses.canvas.CanvasClient
import io.sc3.plethora.gameplay.modules.glasses.objects.ColourableObject
import io.sc3.plethora.gameplay.modules.glasses.objects.ObjectRegistry.DOT_2D
import io.sc3.plethora.gameplay.modules.glasses.objects.Scalable
import io.sc3.plethora.util.ByteBufUtils
import io.sc3.plethora.util.DirtyingProperty
import io.sc3.plethora.util.Vec2d
import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.minecraft.client.gui.GuiGraphics
import com.mojang.blaze3d.vertex.BufferUploader
import com.mojang.blaze3d.vertex.Tesselator
import net.minecraft.client.renderer.MultiBufferSource
import com.mojang.blaze3d.vertex.VertexFormat
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import net.minecraft.network.FriendlyByteBuf

class Dot2d(
  id: Int,
  parent: Int
) : ColourableObject(id, parent, DOT_2D), Positionable2d, Scalable {
  override var position by DirtyingProperty(Vec2d.ZERO!!)
  override var scale by DirtyingProperty(1f)

  override fun writeInitial(buf: FriendlyByteBuf) {
    super.writeInitial(buf)
    ByteBufUtils.writeVec2d(buf, position)
    buf.writeFloat(scale)
  }

  override fun readInitial(buf: FriendlyByteBuf) {
    super.readInitial(buf)
    position = ByteBufUtils.readVec2d(buf)
    scale = buf.readFloat()
  }

  @Environment(EnvType.CLIENT)
  override fun draw(canvas: CanvasClient, ctx: GuiGraphics, consumers: MultiBufferSource?) {
    setupFlat()

    val x = position.x().toFloat(); val y = position.y().toFloat()
    val delta = scale / 2

    val matrices = ctx.pose()
    val buffer = Tesselator.getInstance().builder
    val matrix = matrices.last().pose()

    buffer.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR)

    buffer.vertex(matrix, x - delta, y - delta, 0f).color(red, green, blue, alpha).endVertex()
    buffer.vertex(matrix, x - delta, y + delta, 0f).color(red, green, blue, alpha).endVertex()
    buffer.vertex(matrix, x + delta, y + delta, 0f).color(red, green, blue, alpha).endVertex()

    buffer.vertex(matrix, x - delta, y - delta, 0f).color(red, green, blue, alpha).endVertex()
    buffer.vertex(matrix, x + delta, y + delta, 0f).color(red, green, blue, alpha).endVertex()
    buffer.vertex(matrix, x + delta, y - delta, 0f).color(red, green, blue, alpha).endVertex()

    BufferUploader.drawWithShader(buffer.end())
  }
}
