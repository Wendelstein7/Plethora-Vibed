package io.sc3.plethora.gameplay.modules.glasses.objects.object3d

import com.mojang.blaze3d.platform.GlConst
import com.mojang.blaze3d.platform.GlStateManager
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.VertexSorting
import io.sc3.plethora.Plethora
import io.sc3.plethora.gameplay.modules.glasses.canvas.CanvasClient
import io.sc3.plethora.gameplay.modules.glasses.canvas.CanvasHandler.HEIGHT
import io.sc3.plethora.gameplay.modules.glasses.canvas.CanvasHandler.WIDTH
import io.sc3.plethora.gameplay.modules.glasses.objects.BaseObject
import io.sc3.plethora.gameplay.modules.glasses.objects.ObjectGroup
import io.sc3.plethora.gameplay.modules.glasses.objects.ObjectRegistry.FRAME_3D
import io.sc3.plethora.util.ByteBufUtils
import io.sc3.plethora.util.DirtyingProperty
import net.minecraft.client.Minecraft
import com.mojang.blaze3d.pipeline.TextureTarget
import net.minecraft.client.gui.GuiGraphics
import com.mojang.blaze3d.vertex.BufferUploader
import net.minecraft.client.renderer.GameRenderer
import com.mojang.blaze3d.vertex.Tesselator
import net.minecraft.client.renderer.MultiBufferSource
import com.mojang.blaze3d.vertex.VertexFormat
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4f

private const val SCALE = 1 / 64.0f

class ObjectFrame3d(
  id: Int,
  parent: Int
) : BaseObject(id, parent, FRAME_3D), ObjectGroup.Frame2d, Positionable3d, Rotatable3d, DepthTestable {
  override var position by DirtyingProperty(Vec3.ZERO!!)
  override var rotation: Vec3? by DirtyingProperty(null)
  override var hasDepthTest by DirtyingProperty(true)

  override fun readInitial(buf: FriendlyByteBuf) {
    position = ByteBufUtils.readVec3d(buf)
    rotation = ByteBufUtils.readOptVec3d(buf)
    hasDepthTest = buf.readBoolean()
  }

  override fun writeInitial(buf: FriendlyByteBuf) {
    ByteBufUtils.writeVec3d(buf, position)
    ByteBufUtils.writeOptVec3d(buf, rotation)
    buf.writeBoolean(hasDepthTest)
  }

  override fun draw(canvas: CanvasClient, ctx: GuiGraphics, consumers: MultiBufferSource?) {
    val children = canvas.getChildren(id) ?: return

    val mc = Minecraft.getInstance()
    val w = WIDTH.toFloat(); val h = HEIGHT.toFloat()

    val currentBuffer = GlStateManager.getBoundFramebuffer()
    val currentFog = RenderSystem.getShaderFogEnd()
    val currentFogColor = RenderSystem.getShaderFogColor()
    RenderSystem.setShaderFogEnd(2000.0f)
    RenderSystem.setShaderFogColor(0.0f, 0.0f, 0.0f, 0.0f)

    // ==============================

    RenderSystem.backupProjectionMatrix()

    val matrix4f = Matrix4f().setOrtho(0.0f, WIDTH.toFloat(), HEIGHT.toFloat(), 0.0f, 100.0f, 300.0f)
    RenderSystem.setProjectionMatrix(matrix4f, VertexSorting.ORTHOGRAPHIC_Z)

    val matrixStack = PoseStack()
    matrixStack.setIdentity()
    matrixStack.translate(0.0, 0.0, -100.0)

    RenderSystem.colorMask(true, true, true, true)
    framebuffer.setClearColor(0.0f, 0.0f, 0.0f, 0.0f)
    framebuffer.clear(Minecraft.ON_OSX)
    framebuffer.bindWrite(true)

    RenderSystem.disableDepthTest()
    val innerCtx = GuiGraphics(mc, matrixStack, mc.renderBuffers().bufferSource())
    canvas.drawChildren(children.iterator(), innerCtx, consumers)

    RenderSystem.viewport(0, 0, mc.window.width, mc.window.height)
    RenderSystem.restoreProjectionMatrix()
    framebuffer.unbindWrite()
    GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, currentBuffer)

    // ===============================

    val matrices = ctx.pose()
    matrices.pushPose()

    matrices.translate(position.x, position.y, position.z)
    matrices.scale(SCALE, -SCALE, SCALE)
    applyRotation(ctx, false)

    if (hasDepthTest) {
      RenderSystem.enableDepthTest()
    } else {
      RenderSystem.disableDepthTest()
    }

    val buffer = Tesselator.getInstance().builder
    val matrix = matrices.last().pose()

    RenderSystem.setShader { GameRenderer.getPositionTexShader() }
    RenderSystem.setShaderTexture(0, framebuffer.colorTextureId)
    RenderSystem.enableBlend()

    buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR)
    buffer.vertex(matrix, 0.0f, h, 0.0f).uv(0.0f, 0.0f).color(1.0f, 1.0f, 1.0f, 0.2f).endVertex()
    buffer.vertex(matrix, w, h, 0.0f).uv(1.0f, 0.0f).color(1.0f, 1.0f, 1.0f, 0.2f).endVertex()
    buffer.vertex(matrix, w, 0.0f, 0.0f).uv(1.0f, 1.0f).color(1.0f, 1.0f, 1.0f, 0.2f).endVertex()
    buffer.vertex(matrix, 0.0f, 0.0f, 0.0f).uv(0.0f, 1.0f).color(1.0f, 1.0f, 1.0f, 0.2f).endVertex()
    BufferUploader.drawWithShader(buffer.end())

    RenderSystem.setShaderFogEnd(currentFog)
    RenderSystem.setShaderFogColor(currentFogColor[0], currentFogColor[1], currentFogColor[2], currentFogColor[3])

    matrices.popPose()
  }

  companion object {
    val framebuffer by lazy {
      Plethora.log.debug("Creating ObjectFrame3d framebuffer with size $WIDTH x $HEIGHT")
      TextureTarget(WIDTH, HEIGHT, true, true)
    }
  }
}
