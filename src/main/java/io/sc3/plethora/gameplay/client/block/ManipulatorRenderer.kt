package io.sc3.plethora.gameplay.client.block

import io.sc3.plethora.api.module.IModuleHandler
import io.sc3.plethora.gameplay.manipulator.ManipulatorBlock
import io.sc3.plethora.gameplay.manipulator.ManipulatorBlockEntity
import io.sc3.plethora.util.MatrixHelpers
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.world.item.ItemDisplayContext
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.core.Direction
import com.mojang.math.Axis

class ManipulatorRenderer : BlockEntityRenderer<ManipulatorBlockEntity> {
  private val mc by lazy { Minecraft.getInstance() }
  private val itemRenderer by mc::itemRenderer
  private val missingModel by lazy { mc.modelManager.missingModel }

  override fun render(manipulator: ManipulatorBlockEntity, tickDelta: Float, matrices: PoseStack,
                      vertexConsumers: MultiBufferSource, light: Int, overlay: Int) {
    matrices.pushPose()

    matrices.mulPoseMatrix(MatrixHelpers.matrixFor(manipulator.facing))
    matrices.translate(0.0, ManipulatorBlock.OFFSET, 0.0)

    val type = manipulator.manipulatorType
    val rotation = ((manipulator.level?.gameTime ?: 0) % 360).toFloat() + tickDelta

    val size = type.size()
    val boxes = type.boxesFor(Direction.DOWN)
    for (i in 0 until size) {
      val stack = manipulator.getStack(i)
      if (stack.isEmpty) continue
      val item = stack.item

      val box = boxes[i]

      matrices.pushPose()
      matrices.translate(
        (box.minX + box.maxX) / 2.0f,
        type.scale.toDouble(),
        1 - (box.minZ + box.maxZ) / 2.0f
      )

      // Animated rotation
      matrices.mulPose(Axis.YP.rotationDegrees((rotation - 90) % 360))

      val model = if (item is IModuleHandler) {
        item.model.model
      } else {
        missingModel
      }

      matrices.scale(type.scale, type.scale, type.scale)
      matrices.translate(0.0, -0.2, 0.0) // ItemRenderer already translates by -0.5f, -0.5f, -0.5f

      // Be sure to use the NONE mode here, GROUND and other modes imply a default translation and scale
      itemRenderer.render(stack, ItemDisplayContext.NONE, false, matrices, vertexConsumers, light,
        overlay, model)

      matrices.popPose()
    }

    matrices.popPose()
  }

  override fun getViewDistance() = 32
}
