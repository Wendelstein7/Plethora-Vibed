package wendelstein7.plethora.gameplay.client.neural

import com.mojang.blaze3d.vertex.PoseStack
import eu.pb4.trinkets.api.TrinketSlotAccess
import eu.pb4.trinkets.api.client.TrinketRenderer
import wendelstein7.plethora.Plethora.ModId
import net.minecraft.client.model.EntityModel
import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState
import net.minecraft.client.renderer.rendertype.RenderTypes
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.world.item.ItemStack

class NeuralInterfaceTrinketRenderer : TrinketRenderer {
  private val tex = ModId("textures/models/neural_interface.png")
  private val model by lazy(NeuralInterfaceModel::create)

  override fun submit(
    stack: ItemStack, slot: TrinketSlotAccess, contextModel: EntityModel<out LivingEntityRenderState>,
    poseStack: PoseStack, collector: SubmitNodeCollector, light: Int, state: LivingEntityRenderState,
    limbAngle: Float, limbDistance: Float
  ) {
    if (contextModel !is HumanoidModel<*>) return

    poseStack.pushPose()
    contextModel.root().translateAndRotate(poseStack)
    contextModel.head.translateAndRotate(poseStack)
    collector.submitModelPart(
      model, poseStack, RenderTypes.entityCutout(tex), light, OverlayTexture.NO_OVERLAY, null, -1, state.outlineColor
    )
    poseStack.popPose()
  }
}
