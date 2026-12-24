package wendelstein7.plethora.gameplay.client.entity

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.math.Axis
import wendelstein7.plethora.Plethora.ModId
import net.minecraft.client.Minecraft
import net.minecraft.client.model.player.PlayerModel
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.entity.RenderLayerParent
import net.minecraft.client.renderer.entity.layers.RenderLayer
import net.minecraft.client.renderer.entity.state.AvatarRenderState
import net.minecraft.client.renderer.rendertype.RenderTypes
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4fc
import java.util.UUID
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
  ctx: RenderLayerParent<AvatarRenderState, PlayerModel>
) : RenderLayer<AvatarRenderState, PlayerModel>(ctx) {
  private val layer = RenderTypes.entitySolid(ModId("textures/misc/white.png"))

  private val lastAngles = DoubleArray(TENTACLES * SEGMENTS) { BASE_ANGLE.toDouble() }
  private val offsets = DoubleArray(TENTACLES * SEGMENTS) { Math.random() * Math.PI * 2 }

  override fun submit(matrices: PoseStack, collector: SubmitNodeCollector, light: Int, state: AvatarRenderState,
                      yRot: Float, xRot: Float) {
    // TODO: config for fun render
    val player = Minecraft.getInstance().level?.getEntity(state.id) as? Player ?: return
    if (player.uuid != SQUID_UUID) return

    matrices.pushPose()
    if (player.isCrouching) {
      matrices.translate(0.0, 0.2, 0.0)
      matrices.rotateDegrees(Axis.XP, 90.0f / Math.PI.toFloat())
    }

    matrices.rotateDegrees(Axis.XP, 90.0f)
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

    val tick = state.ageInTicks.toDouble()

    for (i in 0 until TENTACLES) {
      matrices.pushPose()

      matrices.rotateDegrees(Axis.YP, 360.0f / TENTACLES * i)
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

        matrices.rotateDegrees(Axis.ZN, thisAngle.toFloat())

        collector.submitCustomGeometry(matrices, layer) { pose, consumer -> tentacle(consumer, pose.pose(), light) }

        matrices.translate(0.0, LENGTH - WIDTH / 2.0, 0.0)
      }

      matrices.popPose()
    }

    matrices.popPose()
  }

  private fun tentacle(consumer: VertexConsumer, matrix4f: Matrix4fc, light: Int) {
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

  private fun vertex(consumer: VertexConsumer, matrix4f: Matrix4fc, x: Float, y: Float, z: Float,
                     light: Int, color: Float = 0.0f) {
    consumer // POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL
      .addVertex(matrix4f, x, y, z)
      .setColor(color, 0.0f, 0.0f, 1.0f)
      .setUv(0.0f, 0.0f)
      .setOverlay(OverlayTexture.NO_OVERLAY)
      .setLight(light)
      .setNormal(0.0f, 0.0f, 1.0f)
  }
}
