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
class ModuleUpgradeModel(private val flipped: Boolean, private val shape: Shape) : TurtleUpgradeModel {
  /** What kind of model the item has, which decides on how it fits best. */
  enum class Shape { ITEM, BLOCK, PANEL }

  private val left = ModuleRenderer(getMatrix(-1f))
  private val right = ModuleRenderer(getMatrix(1f))

  /** Move an item to the [side] of a turtle, which is either -1 or 1. */
  private fun getMatrix(side: Float): Matrix4f {
    val matrix = Matrix4f().translate(0.5f, 0.5f, 0.5f).rotate(Axis.YP.rotationDegrees(90f))
    return when (shape) {
      Shape.ITEM -> matrix.translate(-0.025f, 0.1f, side * 0.40625f).scale(0.8f)
        .rotate(Axis.YP.rotationDegrees(if (flipped) 180f else 0f))
      Shape.BLOCK -> matrix.translate(-0.025f, 0f, side * 0.35f).scale(0.6f)
      // A block which is not that high, with its top facing outwards
      Shape.PANEL -> matrix.translate(-0.025f, 0f, side * 0.66f).scale(0.6f).rotate(Axis.XP.rotationDegrees(side * 90f))
    }
  }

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
  data class Unbaked(val flipped: Boolean, val shape: Shape) : TurtleUpgradeModel.Unbaked {
    override fun type() = CODEC
    override fun bake(baker: ModelBaker) = ModuleUpgradeModel(flipped, shape)
    override fun resolveDependencies(resolver: ResolvableModel.Resolver) {}
  }

  companion object {
    @JvmField
    val ID = ModId("module")

    @JvmField
    val CODEC: MapCodec<Unbaked> = RecordCodecBuilder.mapCodec { instance ->
      instance.group(
        Codec.BOOL.optionalFieldOf("flipped", false).forGetter(Unbaked::flipped),
        Codec.STRING.xmap({ Shape.valueOf(it.uppercase()) }, { it.name.lowercase() })
          .optionalFieldOf("shape", Shape.ITEM).forGetter(Unbaked::shape)
      ).apply(instance, ::Unbaked)
    }
  }
}
