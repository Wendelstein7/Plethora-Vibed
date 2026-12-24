package wendelstein7.plethora.gameplay.client.neural

import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition

/** The model of a worn neural interface, relative to the wearer's head. */
object NeuralInterfaceModel {
  fun create(): ModelPart {
    val mesh = MeshDefinition()

    val main = mesh.root.addOrReplaceChild(
      "neural_interface",
      CubeListBuilder.create().texOffs(0, 0).addBox(-0.1f, -5.0f, -5.1f, 5.0f, 3.0f, 1.0f),
      PartPose.ZERO
    )

    main.addOrReplaceChild(
      "side",
      CubeListBuilder.create().texOffs(5, 0).addBox(3.9f, -5.0f, -4.1f, 1.0f, 2.0f, 7.0f),
      PartPose.ZERO
    )

    return LayerDefinition.create(mesh, 22, 9).bakeRoot()
  }
}
