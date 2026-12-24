package wendelstein7.plethora.gameplay.client.block

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import wendelstein7.plethora.gameplay.manipulator.ManipulatorBlock
import wendelstein7.plethora.gameplay.manipulator.ManipulatorBlockEntity
import wendelstein7.plethora.gameplay.manipulator.ManipulatorType
import wendelstein7.plethora.util.MatrixHelpers
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState
import net.minecraft.client.renderer.feature.ModelFeatureRenderer
import net.minecraft.client.renderer.item.ItemStackRenderState
import net.minecraft.client.renderer.state.level.CameraRenderState
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.core.Direction
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.phys.Vec3

class ManipulatorRenderer(
  ctx: BlockEntityRendererProvider.Context
) : BlockEntityRenderer<ManipulatorBlockEntity, ManipulatorRenderer.State> {
  private val itemModelResolver = ctx.itemModelResolver()

  class State : BlockEntityRenderState() {
    var type = ManipulatorType.MARK_1
    var facing = Direction.DOWN
    var rotation = 0f
    var items = emptyList<ItemStackRenderState>()
  }

  override fun createRenderState() = State()

  override fun extractRenderState(
    manipulator: ManipulatorBlockEntity, state: State, partialTicks: Float, cameraPos: Vec3,
    breakProgress: ModelFeatureRenderer.CrumblingOverlay?
  ) {
    super.extractRenderState(manipulator, state, partialTicks, cameraPos, breakProgress)

    state.type = manipulator.manipulatorType
    state.facing = manipulator.facing
    state.rotation = ((manipulator.level?.gameTime ?: 0) % 360).toFloat() + partialTicks

    // Be sure to use the NONE mode here, GROUND and other modes imply a default translation and scale
    state.items = List(state.type.size()) { slot ->
      ItemStackRenderState().also {
        itemModelResolver.updateForTopItem(
          it, manipulator.getStack(slot), ItemDisplayContext.NONE, manipulator.level, null, slot
        )
      }
    }
  }

  override fun submit(state: State, matrices: PoseStack, collector: SubmitNodeCollector, camera: CameraRenderState) {
    matrices.pushPose()

    matrices.mulPose(MatrixHelpers.matrixFor(state.facing))
    matrices.translate(0.0, ManipulatorBlock.OFFSET, 0.0)

    val type = state.type
    val boxes = type.boxesFor(Direction.DOWN)
    state.items.forEachIndexed { i, item ->
      if (item.isEmpty) return@forEachIndexed
      val box = boxes[i]

      matrices.pushPose()
      matrices.translate(
        (box.minX + box.maxX) / 2.0f,
        type.scale.toDouble(),
        1 - (box.minZ + box.maxZ) / 2.0f
      )

      // Animated rotation
      matrices.rotateDegrees(Axis.YP, (state.rotation - 90) % 360)

      matrices.scale(type.scale, type.scale, type.scale)
      matrices.translate(0.0, -0.2, 0.0) // Items are already centred by their render state

      item.submit(matrices, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0)

      matrices.popPose()
    }

    matrices.popPose()
  }

  override fun getViewDistance() = 32
}
