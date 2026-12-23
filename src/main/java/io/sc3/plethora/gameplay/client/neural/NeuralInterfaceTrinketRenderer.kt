package io.sc3.plethora.gameplay.client.neural

import dev.emi.trinkets.api.SlotReference
import dev.emi.trinkets.api.client.TrinketRenderer
import io.sc3.plethora.Plethora.ModId
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.model.EntityModel
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack

class NeuralInterfaceTrinketRenderer : TrinketRenderer {
  private val tex = ModId("textures/models/neural_interface.png")
  private val model by lazy { NeuralInterfaceModel() }

  override fun render(stack: ItemStack, slotReference: SlotReference, contextModel: EntityModel<out LivingEntity>,
                      matrices: PoseStack, vertexConsumers: MultiBufferSource, light: Int, entity: LivingEntity,
                      limbAngle: Float, limbDistance: Float, tickDelta: Float, animationProgress: Float, headYaw: Float,
                      headPitch: Float) {
    model.setupAnim(entity, limbAngle, limbDistance, animationProgress, headYaw, headPitch)
    model.prepareMobModel(entity, limbAngle, limbDistance, tickDelta)
    TrinketRenderer.followBodyRotations(entity, model)

    val consumer = vertexConsumers.getBuffer(model.renderType(tex))
    model.renderToBuffer(matrices, consumer, light, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f)
  }
}
