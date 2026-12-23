package io.sc3.plethora.gameplay.client.entity

import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.client.renderer.rendertype.RenderType
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.layers.RenderLayer
import net.minecraft.client.renderer.entity.RenderLayerParent
import net.minecraft.client.model.player.PlayerModel
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4f
import io.sc3.plethora.Plethora.ModId
import java.util.*
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

private const val SEGMENTS = 5
private const val TENTACLES = 6
private const val BASE_ANGLE = 25

// Dimensions of the one tentacle
private const val LENGTH = 0.3f
private const val WIDTH = 0.15f

private const val EASING_TICKS = 5.0
private const val OFFSET_SPEED = 0.1
private const val OFFSET_VARIANCE = 7.0

private val SQUID_UUID = UUID.fromString("d3156e4b-c712-4fd3-87b0-b24b8ca94209")

class SquidFeatureRenderer(
  ctx: RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>>
) : RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>>(ctx) {
  private val layer = RenderType.entitySolid(ModId("textures/misc/white.png"))

  private val lastAngles = DoubleArray(TENTACLES * SEGMENTS)
  private val offsets = DoubleArray(TENTACLES * SEGMENTS)

  private var tick = 0.0

  init {
    for (i in lastAngles.indices) {
      lastAngles[i] = BASE_ANGLE.toDouble()
      offsets[i] = Math.random() * Math.PI * 2
    }
  }

  override fun render(matrices: PoseStack, consumers: MultiBufferSource, light: Int,
                      player: AbstractClientPlayer, limbAngle: Float, limbDistance: Float, tickDelta: Float,
                      animationProgress: Float, headYaw: Float, headPitch: Float) {
    val profile = player.gameProfile ?: return
    if (profile.id != SQUID_UUID) return // TODO: config for fun render

    matrices.pushPose()
    if (player.isCrouching) {
      matrices.translate(0.0, 0.2, 0.0)
      matrices.mulPose(Axis.XP.rotationDegrees(90.0f / Math.PI.toFloat()))
    }

    matrices.mulPose(Axis.XP.rotationDegrees(90.0f))
    matrices.translate(0.0, 0.1, -0.3)

    val angle = if (player.hurtTime > 0) {
      val progress = player.hurtTime.toDouble() / player.hurtDuration.toDouble()
      BASE_ANGLE - (progress * (BASE_ANGLE - OFFSET_VARIANCE))
    } else {
      val velocity = Vec3(player.xOld, player.yOld, player.zOld)
        .distanceTo(player.position())
      val adjusted = 1 - exp(velocity * -2)
      BASE_ANGLE - adjusted * BASE_ANGLE
    }

    tick = (tick + tickDelta) % (Math.PI * 2 / OFFSET_SPEED)

    val consumer = consumers.getBuffer(layer)

    for (i in 0 until TENTACLES) {
      matrices.pushPose()

      matrices.mulPose(Axis.YP.rotationDegrees(360.0f / TENTACLES * i))
      matrices.translate(0.1, 0.0, 0.0)

      for (j in 0 until SEGMENTS) {
        // Offset each tentacle by a random amount
        val lastAngle = lastAngles[i * SEGMENTS + j]
        var thisAngle = angle + sin(offsets[i * SEGMENTS + j] + tick * OFFSET_SPEED) * OFFSET_VARIANCE

        // Angle each tentacle to get a "claw" effect
        thisAngle *= cos(j * (Math.PI / (SEGMENTS - 1)))

        // Provide some basic easing on the angle
        // Basically the middle segments have a high "delta"
        if (abs(lastAngle - thisAngle) > 1) {
          thisAngle = lastAngle - (lastAngle - thisAngle) / EASING_TICKS
        }

        lastAngles[i * SEGMENTS + j] = thisAngle

        matrices.mulPose(Axis.ZN.rotationDegrees(thisAngle.toFloat()))

        val matrix4f = matrices.last().pose()
        tentacle(consumer, matrix4f, light)

        matrices.translate(0.0, LENGTH - WIDTH / 2.0, 0.0)
      }

      matrices.popPose()
    }

    matrices.popPose()
  }

  private fun tentacle(consumer: VertexConsumer, matrix4f: Matrix4f, light: Int) {
    vertex(consumer, matrix4f, 0.0f, 0.0f, -WIDTH / 2, light)
    vertex(consumer, matrix4f, 0.0f, 0.0f, WIDTH / 2, light)
    vertex(consumer, matrix4f, 0.0f, LENGTH, WIDTH / 2, light)
    vertex(consumer, matrix4f, 0.0f, LENGTH, -WIDTH / 2, light)

    vertex(consumer, matrix4f, WIDTH, 0.0f, -WIDTH / 2, light)
    vertex(consumer, matrix4f, WIDTH, 0.0f, WIDTH / 2, light)
    vertex(consumer, matrix4f, 0.0f, 0.0f, WIDTH / 2, light)
    vertex(consumer, matrix4f, 0.0f, 0.0f, -WIDTH / 2, light)

    vertex(consumer, matrix4f, 0.0f, 0.0f, -WIDTH / 2, light)
    vertex(consumer, matrix4f, 0.0f, LENGTH, -WIDTH / 2, light)
    vertex(consumer, matrix4f, WIDTH, LENGTH, -WIDTH / 2, light)
    vertex(consumer, matrix4f, WIDTH, 0.0f, -WIDTH / 2, light)

    vertex(consumer, matrix4f, WIDTH, LENGTH, -WIDTH / 2, light)
    vertex(consumer, matrix4f, WIDTH, LENGTH, WIDTH / 2, light)
    vertex(consumer, matrix4f, WIDTH, 0.0f, WIDTH / 2, light)
    vertex(consumer, matrix4f, WIDTH, 0.0f, -WIDTH / 2, light)

    vertex(consumer, matrix4f, 0.0f, LENGTH, -WIDTH / 2, light)
    vertex(consumer, matrix4f, 0.0f, LENGTH, WIDTH / 2, light)
    vertex(consumer, matrix4f, WIDTH, LENGTH, WIDTH / 2, light)
    vertex(consumer, matrix4f, WIDTH, LENGTH, -WIDTH / 2, light)

    vertex(consumer, matrix4f, WIDTH, 0.0f, WIDTH / 2, light)
    vertex(consumer, matrix4f, WIDTH, LENGTH, WIDTH / 2, light)
    vertex(consumer, matrix4f, 0.0f, LENGTH, WIDTH / 2, light)
    vertex(consumer, matrix4f, 0.0f, 0.0f, WIDTH / 2, light)
  }

  private fun vertex(consumer: VertexConsumer, matrix4f: Matrix4f, x: Float, y: Float, z: Float,
                     light: Int, color: Float = 0.0f) {
    consumer // POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL
      .vertex(matrix4f, x, y, z)
      .color(color, 0.0f, 0.0f, 1.0f)
      .uv(0.0f, 0.0f)
      .overlayCoords(OverlayTexture.NO_OVERLAY)
      .uv2(light)
      .normal(0.0f, 0.0f, 1.0f)
      .endVertex()
  }
}
