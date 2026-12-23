package io.sc3.plethora.gameplay.overlay

import com.mojang.renderpearl.backend.opengl.GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA
import com.mojang.renderpearl.backend.opengl.GlStateManager.DestFactor.ZERO
import com.mojang.renderpearl.backend.opengl.GlStateManager.SourceFactor.ONE
import com.mojang.renderpearl.backend.opengl.GlStateManager.SourceFactor.SRC_ALPHA
import com.mojang.blaze3d.systems.RenderSystem
import io.sc3.plethora.Plethora.ModId
import com.mojang.blaze3d.vertex.BufferUploader
import net.minecraft.client.Camera
import net.minecraft.client.renderer.GameRenderer
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.renderpearl.api.vertex.VertexFormat.Mode.QUADS
import com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.resources.Identifier
import net.minecraft.util.Mth
import com.mojang.math.Axis
import org.joml.Matrix4f
import java.awt.Color

open class FlareOverlayRenderer {
  companion object {
    private val tex = ModId("textures/misc/flare.png")

    fun initFlareRenderer(matrices: PoseStack, camera: Camera) {
      RenderSystem.disableDepthTest()
      RenderSystem.disableCull()
      RenderSystem.enableBlend()
      RenderSystem.blendFuncSeparate(SRC_ALPHA, ONE_MINUS_SRC_ALPHA, ONE, ZERO)

      matrices.pushPose()

      matrices.translate(-camera.position.x, -camera.position.y, -camera.position.z)

      RenderSystem.setShader(GameRenderer::getPositionTexShader)
      RenderSystem.setShaderTexture(0, tex)
    }

    fun uninitFlareRenderer(matrices: PoseStack) {
      matrices.popPose()

      RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f)
      RenderSystem.defaultBlendFunc()
      RenderSystem.disableBlend()
      RenderSystem.enableDepthTest()
    }

    fun renderFlare(matrices: PoseStack, camera: Camera,
                    ticks: Float, x: Double, y: Double, z: Double, color: FlareColor, size: Float) {
      matrices.pushPose()

      // Set up the view
      matrices.translate(x, y, z)
      matrices.mulPose(Axis.YP.rotationDegrees(-camera.yRot))
      matrices.mulPose(Axis.XP.rotationDegrees(camera.xRot))

      // The size is function of ticks and the id: ensures slightly different sizes
      val renderSize = size * 0.2f + Mth.sin(ticks / 100.0f + color.offset) / 16.0f

      // Prepare to render
      val tessellator = Tesselator.getInstance()
      val matrix4f = matrices.last().pose()

      // Inner highlight
      RenderSystem.setShaderColor(color.r, color.g, color.b, 0.5f)
      renderQuad(tessellator, matrix4f, renderSize)

      // Outer aura
      RenderSystem.setShaderColor(color.r, color.g, color.b, 0.2f)
      renderQuad(tessellator, matrix4f, renderSize * 2)

      matrices.popPose()
    }

    private fun renderQuad(tessellator: Tesselator, matrix4f: Matrix4f, size: Float) {
      val buffer = tessellator.builder

      buffer.begin(QUADS, POSITION_TEX)
      buffer.vertex(matrix4f, -size, -size, 0f).uv(0f, 1f).endVertex()
      buffer.vertex(matrix4f, -size, +size, 0f).uv(1f, 1f).endVertex()
      buffer.vertex(matrix4f, +size, +size, 0f).uv(1f, 0f).endVertex()
      buffer.vertex(matrix4f, +size, -size, 0f).uv(0f, 0f).endVertex()
      BufferUploader.drawWithShader(buffer.end())
    }

    private fun getOffsetFromId(id: Int) =
      (id % (Math.PI * 2)).toFloat() // Generate an offset based off the hash code

    fun getFlareColorById(colourConfig: Map<String, String>, id: Identifier): FlareColor {
      val idString = id.toString()

      // Generate an offset based off the hash code
      val hashCode = id.hashCode()
      val offset = getOffsetFromId(hashCode)

      return if (colourConfig.containsKey(idString)) {
        // Get the colour from the config
        val raw = Color.decode(colourConfig[idString])
        FlareColor(raw.red / 255.0f, raw.green / 255.0f, raw.blue / 255.0f, offset)
      } else {
        // Choose a colour from the hash code
        // this isn't very fancy, but it generally works
        val raw = Color(Color.HSBtoRGB(
          Mth.sin(offset) / 2.0f + 0.5f,
          Mth.cos(offset) / 2.0f + 0.5f,
          1.0f
        ))

        FlareColor(raw.red / 255.0f, raw.green / 255.0f, raw.blue / 255.0f, offset)
      }
    }
  }

  data class FlareColor(val r: Float, val g: Float, val b: Float, val offset: Float)
}
