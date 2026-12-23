package io.sc3.plethora.gameplay.client.entity

import net.minecraft.client.renderer.LightTexture
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.client.renderer.RenderType
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.resources.ResourceLocation
import com.mojang.math.Axis
import org.joml.Matrix4f
import io.sc3.plethora.Plethora.ModId
import io.sc3.plethora.gameplay.modules.laser.LaserEntity

private const val SCALE = 0.05625f

class LaserRenderer(ctx: EntityRendererProvider.Context?) : EntityRenderer<LaserEntity>(ctx) {
  private val layer = RenderType.entityTranslucent(ModId("textures/misc/white.png"))

  override fun render(entity: LaserEntity, yaw: Float, tickDelta: Float, matrices: PoseStack,
                      vertexConsumers: MultiBufferSource, light: Int) {
    matrices.pushPose()

    matrices.mulPose(Axis.YP.rotationDegrees(entity.yRotO + (entity.yRot - entity.yRotO) * tickDelta - 90.0f))
    matrices.mulPose(Axis.ZP.rotationDegrees(entity.xRotO + (entity.xRot - entity.xRotO) * tickDelta))

    matrices.mulPose(Axis.XP.rotationDegrees(45.0f))
    matrices.scale(SCALE, SCALE, SCALE)
    matrices.translate(-4.0, 0.0, 0.0)

    val consumer = vertexConsumers.getBuffer(layer)
    val matrix4f = matrices.last().pose()

    for (i in 0 until 2) {
      matrix4f.rotateX((Math.PI / 2).toFloat())

      vertex(consumer, matrix4f, -9f, -2f, 0f, 0f, 1f, 0.0f)
      vertex(consumer, matrix4f, +9f, -2f, 0f, 1f, 1f, 0.0f)
      vertex(consumer, matrix4f, +9f, -1.5f, 0f, 1f, 0f, 0.25f)
      vertex(consumer, matrix4f, -9f, -1.5f, 0f, 0f, 0f, 0.25f)

      vertex(consumer, matrix4f, -9f, -1.5f, 0f, 0f, 1f, 0.25f)
      vertex(consumer, matrix4f, +9f, -1.5f, 0f, 1f, 1f, 0.25f)
      vertex(consumer, matrix4f, +9f, +0f, 0f, 1f, 0f, 0.8f)
      vertex(consumer, matrix4f, -9f, +0f, 0f, 0f, 1f, 0.8f)

      vertex(consumer, matrix4f, -9f, +0f, 0f, 0f, 1f, 0.8f)
      vertex(consumer, matrix4f, +9f, +0f, 0f, 1f, 1f, 0.8f)
      vertex(consumer, matrix4f, +9f, +1.5f, 0f, 1f, 0f, 0.25f)
      vertex(consumer, matrix4f, -9f, +1.5f, 0f, 0f, 0f, 0.25f)

      vertex(consumer, matrix4f, -9f, +1.5f, 0f, 0f, 1f, 0.25f)
      vertex(consumer, matrix4f, +9f, +1.5f, 0f, 1f, 1f, 0.25f)
      vertex(consumer, matrix4f, +9f, +2f, 0f, 1f, 0f, 0.0f)
      vertex(consumer, matrix4f, -9f, +2f, 0f, 0f, 0f, 0.0f)
    }

    matrices.popPose()
  }

  override fun getTextureLocation(entity: LaserEntity): ResourceLocation? = null

  private fun vertex(consumer: VertexConsumer, matrix4f: Matrix4f, x: Float, y: Float, z: Float,
                     u: Float, v: Float, alpha: Float) {
    consumer
      .vertex(matrix4f, x, y, z)
      .color(1f, 0f, 0f, alpha)
      .uv(u, v)
      .overlayCoords(OverlayTexture.NO_OVERLAY)
      .uv2(LightTexture.FULL_BRIGHT)
      .normal(0.0f, 0.0f, 1.0f)
      .endVertex()
  }
}
