package wendelstein7.plethora.gameplay.client.entity

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import wendelstein7.plethora.Plethora.ModId
import wendelstein7.plethora.gameplay.modules.laser.LaserEntity
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.state.EntityRenderState
import net.minecraft.client.renderer.rendertype.RenderTypes
import net.minecraft.client.renderer.state.level.CameraRenderState
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.util.LightCoordsUtil
import org.joml.Matrix4f

private const val SCALE = 0.05625f

class LaserRenderer(ctx: EntityRendererProvider.Context) : EntityRenderer<LaserEntity, LaserRenderer.State>(ctx) {
  private val layer = RenderTypes.entityTranslucent(ModId("textures/misc/white.png"))

  class State : EntityRenderState() {
    var yRot = 0f
    var xRot = 0f
  }

  override fun createRenderState() = State()

  override fun extractRenderState(entity: LaserEntity, state: State, partialTicks: Float) {
    super.extractRenderState(entity, state, partialTicks)
    state.yRot = entity.getYRot(partialTicks)
    state.xRot = entity.getXRot(partialTicks)
  }

  override fun submit(state: State, poseStack: PoseStack, collector: SubmitNodeCollector, camera: CameraRenderState) {
    poseStack.pushPose()

    poseStack.rotateDegrees(Axis.YP, state.yRot - 90.0f)
    poseStack.rotateDegrees(Axis.ZP, state.xRot)

    poseStack.rotateDegrees(Axis.XP, 45.0f)
    poseStack.scale(SCALE, SCALE, SCALE)
    poseStack.translate(-4.0f, 0.0f, 0.0f)

    collector.submitCustomGeometry(poseStack, layer) { pose, consumer ->
      val matrix = Matrix4f(pose.pose())

      fun vertex(x: Float, y: Float, u: Float, v: Float, alpha: Float) {
        consumer.addVertex(matrix, x, y, 0f)
          .setColor(1f, 0f, 0f, alpha)
          .setUv(u, v)
          .setOverlay(OverlayTexture.NO_OVERLAY)
          .setLight(LightCoordsUtil.FULL_BRIGHT)
          .setNormal(0.0f, 0.0f, 1.0f)
      }

      // One strip of the beam, which fades from one edge to the other
      fun strip(y1: Float, alpha1: Float, y2: Float, alpha2: Float) {
        vertex(-9f, y1, 0f, 1f, alpha1)
        vertex(+9f, y1, 1f, 1f, alpha1)
        vertex(+9f, y2, 1f, 0f, alpha2)
        vertex(-9f, y2, 0f, 0f, alpha2)
      }

      for (i in 0 until 2) {
        matrix.rotateX((Math.PI / 2).toFloat())

        strip(-2f, 0.0f, -1.5f, 0.25f)
        strip(-1.5f, 0.25f, 0f, 0.8f)
        strip(0f, 0.8f, 1.5f, 0.25f)
        strip(1.5f, 0.25f, 2f, 0.0f)
      }
    }

    poseStack.popPose()
    super.submit(state, poseStack, collector, camera)
  }
}
