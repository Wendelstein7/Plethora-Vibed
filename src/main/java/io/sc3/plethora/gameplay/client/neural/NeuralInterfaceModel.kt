package io.sc3.plethora.gameplay.client.neural

import net.minecraft.client.model.geom.builders.CubeDeformation
import net.minecraft.client.model.geom.builders.CubeListBuilder.create
import net.minecraft.client.model.geom.PartPose.offset
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.model.geom.PartNames.HEAD
import net.minecraft.world.entity.LivingEntity
import net.minecraft.resources.ResourceLocation

class NeuralInterfaceModel(
  renderLayerFactory: (ResourceLocation) -> RenderType = RenderType::entityCutout,
) : HumanoidModel<LivingEntity>(createModelData().bakeRoot(), renderLayerFactory) {
  init {
    setAllVisible(false)
    head.visible = true
  }

  companion object {
    private fun createModelData(): LayerDefinition {
      val modelData = createMesh(CubeDeformation.NONE, 0.0f)
      val root = modelData.root

      val main = root.addOrReplaceChild(
        HEAD,
        create().texOffs(0, 0).addBox(-0.1f, -5.0f, -5.1f, 5.0f, 3.0f, 1.0f),
        offset(0.0f, 0.0f, 0.0f)
      )

      main.addOrReplaceChild(
        "neural_normal_side",
        create().texOffs(5, 0).addBox(3.9f, -5.0f, -4.1f, 1.0f, 2.0f, 7.0f),
        offset(0.0f, 0.0f, 0.0f)
      )

      return LayerDefinition.create(modelData, 22, 9)
    }
  }
}
