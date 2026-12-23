package io.sc3.plethora.gameplay.modules.glasses.objects.object2d

import dan200.computercraft.api.lua.IArguments
import io.sc3.plethora.api.method.ArgumentExt.getVec2d
import io.sc3.plethora.api.method.BasicMethod
import io.sc3.plethora.api.method.FutureMethodResult
import io.sc3.plethora.api.method.IUnbakedContext
import io.sc3.plethora.core.ContextHelpers.safeFromTarget
import io.sc3.plethora.gameplay.modules.glasses.canvas.CanvasClient
import io.sc3.plethora.gameplay.modules.glasses.objects.ColourableObject
import io.sc3.plethora.gameplay.modules.glasses.objects.ObjectRegistry.RECTANGLE_2D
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

class Rectangle2d(
  id: Int,
  parent: Int
) : ColourableObject(id, parent, RECTANGLE_2D), Positionable2d {
  override var position by DirtyingProperty(Vec2d.ZERO!!)

  private var width: Double = 0.0
  private var height: Double = 0.0

  var size
    get() = Vec2d(width, height)
    set(value) {
      if (value != size) {
        width = value.x
        height = value.y
        setDirty()
      }
    }

  override fun writeInitial(buf: FriendlyByteBuf) {
    super.writeInitial(buf)
    ByteBufUtils.writeVec2d(buf, position)
    buf.writeDouble(width)
    buf.writeDouble(height)
  }

  override fun readInitial(buf: FriendlyByteBuf) {
    super.readInitial(buf)
    position = ByteBufUtils.readVec2d(buf)
    width = buf.readDouble()
    height = buf.readDouble()
  }

  @Environment(EnvType.CLIENT)
  override fun draw(canvas: CanvasClient, ctx: GuiGraphics, consumers: MultiBufferSource?) {
    setupFlat()

    val minX = position.x().toFloat(); val minY = position.y().toFloat()
    val maxX = (minX + width).toFloat(); val maxY = (minY + height).toFloat()

    val matrices = ctx.pose()
    val buffer = Tesselator.getInstance().builder
    val matrix = matrices.last().pose()

    buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR)
    buffer.vertex(matrix, minX, minY, 0.0f).color(red, green, blue, alpha).endVertex()
    buffer.vertex(matrix, minX, maxY, 0.0f).color(red, green, blue, alpha).endVertex()
    buffer.vertex(matrix, maxX, maxY, 0.0f).color(red, green, blue, alpha).endVertex()
    buffer.vertex(matrix, maxX, minY, 0.0f).color(red, green, blue, alpha).endVertex()
    BufferUploader.drawWithShader(buffer.end())
  }

  companion object {
    val GET_SIZE = BasicMethod.of(
      "getSize", "function():number, number -- Get the size of this rectangle.",
      { unbaked, _ -> getSize(unbaked) }, false
    )
    private fun getSize(unbaked: IUnbakedContext<Rectangle2d>): FutureMethodResult {
      val rect = safeFromTarget(unbaked)
      return FutureMethodResult.result(rect.width, rect.height)
    }

    val SET_SIZE = BasicMethod.of(
      "setSize", "function(number, number) -- Set the size of this rectangle.",
      { unbaked, args -> setSize(unbaked, args) }, false
    )
    private fun setSize(unbaked: IUnbakedContext<Rectangle2d>, args: IArguments): FutureMethodResult {
      safeFromTarget(unbaked).size = args.getVec2d(0)
      return FutureMethodResult.empty()
    }
  }
}
