package wendelstein7.plethora.gameplay.client.turtle

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import dan200.computercraft.api.client.turtle.TurtleUpgradeModel
import dan200.computercraft.api.turtle.ITurtleUpgrade
import dan200.computercraft.api.turtle.TurtleSide
import dan200.computercraft.api.upgrades.UpgradeHandle
import wendelstein7.plethora.Plethora.ModId
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.item.ItemModelResolver
import net.minecraft.client.renderer.item.ItemStackRenderState
import net.minecraft.client.renderer.item.TrackingItemStackRenderState
import net.minecraft.client.renderer.special.SpecialModelRenderer
import net.minecraft.client.resources.model.ModelBaker
import net.minecraft.client.resources.model.ResolvableModel
import net.minecraft.client.resources.model.cuboid.ItemTransform
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import org.joml.Matrix4f
import org.joml.Vector3fc
import java.util.function.Consumer

/** Draws a module on the side of a turtle, a bit smaller than a normal item. */
class ModuleUpgradeModel(private val flipped: Boolean) : TurtleUpgradeModel {
  private val left = ModuleRenderer(getMatrix(-0.40625f))
  private val right = ModuleRenderer(getMatrix(0.40625f))

  private fun getMatrix(offset: Float): Matrix4f = Matrix4f()
    .translate(0.5f, 0.5f, 0.5f)
    .rotate(Axis.YP.rotationDegrees(90f))
    .translate(-0.025f, 0.1f, offset)
    .scale(0.8f)
    .rotate(Axis.YP.rotationDegrees(if (flipped) 180f else 0f))

  override fun renderForItem(
    upgrade: UpgradeHandle<ITurtleUpgrade>, side: TurtleSide, renderer: ItemStackRenderState,
    resolver: ItemModelResolver, transform: ItemTransform, seed: Int
  ) {
    renderer.appendModelIdentityElement(this)

    val item = TrackingItemStackRenderState()
    resolver.updateForTopItem(item, upgrade.item.create(), ItemDisplayContext.NONE, null, null, seed)
    if (item.isEmpty) return

    renderer.appendModelIdentityElement(item.modelIdentity)
    renderer.appendModelIdentityElement(side)
    renderer.appendModelIdentityElement(transform)

    val layer = renderer.newLayer()
    layer.setItemTransform(transform)
    layer.setupSpecialModel(if (side == TurtleSide.LEFT) left else right, item)
  }

  private class ModuleRenderer(private val matrix: Matrix4f) : SpecialModelRenderer<ItemStackRenderState> {
    override fun submit(
      item: ItemStackRenderState?, poseStack: PoseStack, collector: SubmitNodeCollector,
      light: Int, overlay: Int, foil: Boolean, outlineColor: Int
    ) {
      if (item == null) return
      poseStack.pushPose()
      poseStack.mulPose(matrix)
      item.submit(poseStack, collector, light, overlay, outlineColor)
      poseStack.popPose()
    }

    override fun getExtents(output: Consumer<Vector3fc>) {}
    override fun extractArgument(stack: ItemStack): ItemStackRenderState? = null
  }

  /** @param flipped Whether to turn the item around, such that its other side faces outwards. */
  data class Unbaked(val flipped: Boolean) : TurtleUpgradeModel.Unbaked {
    override fun type() = CODEC
    override fun bake(baker: ModelBaker) = ModuleUpgradeModel(flipped)
    override fun resolveDependencies(resolver: ResolvableModel.Resolver) {}
  }

  companion object {
    @JvmField
    val ID = ModId("module")

    @JvmField
    val CODEC: MapCodec<Unbaked> = RecordCodecBuilder.mapCodec { instance ->
      instance.group(
        Codec.BOOL.optionalFieldOf("flipped", false).forGetter(Unbaked::flipped)
      ).apply(instance, ::Unbaked)
    }
  }
}
