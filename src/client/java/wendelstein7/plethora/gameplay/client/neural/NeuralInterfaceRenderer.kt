package wendelstein7.plethora.gameplay.client.neural

import com.mojang.blaze3d.vertex.PoseStack
import wendelstein7.plethora.Plethora.ModId
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer
import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.entity.state.HumanoidRenderState
import net.minecraft.client.renderer.rendertype.RenderTypes
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack

/** Draws a worn neural interface, both as a helmet and (using [TrinketsClientIntegration]) as a trinket. */
object NeuralInterfaceRenderer : ArmorRenderer {
  private val tex = ModId("textures/models/neural_interface.png")
  private val model by lazy(NeuralInterfaceModel::create)

  override fun render(
    poseStack: PoseStack, collector: SubmitNodeCollector, stack: ItemStack, state: HumanoidRenderState,
    slot: EquipmentSlot, light: Int, contextModel: HumanoidModel<HumanoidRenderState>
  ) {
    if (slot == EquipmentSlot.HEAD) submit(poseStack, collector, light, state.outlineColor, contextModel)
  }

  /** Items without a model for armour are normally drawn on top of the head, like a block. */
  override fun shouldRenderDefaultHeadItem(entity: LivingEntity, stack: ItemStack) = false

  fun submit(poseStack: PoseStack, collector: SubmitNodeCollector, light: Int, outlineColor: Int, contextModel: HumanoidModel<*>) {
    poseStack.pushPose()
    contextModel.root().translateAndRotate(poseStack)
    contextModel.head.translateAndRotate(poseStack)
    collector.submitModelPart(
      model, poseStack, RenderTypes.entityCutout(tex), light, OverlayTexture.NO_OVERLAY, null, -1, outlineColor
    )
    poseStack.popPose()
  }
}
