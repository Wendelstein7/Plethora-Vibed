package wendelstein7.plethora.gameplay.client.render

import com.mojang.blaze3d.platform.Lighting
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.renderpearl.api.textures.GpuTextureView
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.RenderPassLayouts
import net.minecraft.client.renderer.StagedVertexBuffer
import net.minecraft.client.renderer.SubmitNodeStorage
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher
import net.minecraft.client.renderer.item.ItemStackRenderState
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.util.LightCoordsUtil
import java.util.Optional
import java.util.OptionalDouble

/**
 * Draws items and geometry to a texture, using the current projection and model-view matrices.
 *
 * With [depthTest], everything is tested against (and written to) the existing contents of [depth]. All items are drawn
 * before any geometry, so they can be seen through translucent geometry.
 *
 * Without it, everything is drawn in the order it was added. Items still need a depth buffer in order to look right, so
 * [depth] is cleared whenever we switch from geometry to items.
 *
 * Only one batch can be in use at a time. Call [flush] when done.
 */
class OverlayBatch(
  private val label: String,
  private val color: GpuTextureView,
  private val depth: GpuTextureView,
  private val depthTest: Boolean,
  /** The lighting to use for all items, or null to use the same lighting as items in a GUI. */
  private val lighting: Lighting.Entry?
) {
  private val poseStack = PoseStack()

  private class Run(val type: RenderType, val draw: StagedVertexBuffer.Draw)
  private val runs = mutableListOf<Run>()

  private var hasItems = false
  private var itemLighting: Lighting.Entry? = null

  /** Get a buffer to add vertices to. This is only valid until the next call to a method of this batch. */
  fun geometry(type: RenderType): VertexConsumer {
    if (hasItems && !depthTest) flush()

    var run = runs.lastOrNull()
    if (run == null || run.type !== type) {
      run = Run(type, vertexBuffer.appendDraw(type.format(), type.primitiveTopology()))
      runs.add(run)
    }
    return vertexBuffer.getVertexBuilder(run.draw)
  }

  /** Draw an item, after applying [transform] to the pose stack. */
  inline fun item(item: ItemStackRenderState, transform: PoseStack.() -> Unit) {
    val poseStack = beginItem(item)
    poseStack.pushPose()
    poseStack.transform()
    item.submit(poseStack, itemStorage, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0)
    poseStack.popPose()
  }

  @PublishedApi
  internal fun beginItem(item: ItemStackRenderState): PoseStack {
    val lighting = lighting
      ?: if (item.usesBlockLight()) Lighting.Entry.ITEMS_3D else Lighting.Entry.ITEMS_FLAT
    if ((runs.isNotEmpty() && !depthTest) || (hasItems && lighting != itemLighting)) flush()

    hasItems = true
    itemLighting = lighting
    return poseStack
  }

  fun flush() {
    if (hasItems) drawItems()
    if (runs.isNotEmpty()) drawGeometry()
  }

  private fun drawItems() {
    val gameRenderer = Minecraft.getInstance().gameRenderer
    itemLighting?.let { gameRenderer.lighting().setupFor(it) }

    gameRenderer.featureRenderDispatcher().prepareFrame(itemStorage).use { frame ->
      val clearDepth = if (depthTest) OptionalDouble.empty() else OptionalDouble.of(0.0)
      RenderSystem.getDevice().createCommandEncoder()
        .createRenderPass({ "$label items" }, RenderPassLayouts.COLOR_DEPTH, color, Optional.empty(), depth, clearDepth)
        .use { pass ->
          RenderSystem.bindDefaultUniforms(pass)
          FeatureRenderDispatcher.renderAllFeatures(pass, frame)
        }
    }

    hasItems = false
  }

  private fun drawGeometry() {
    vertexBuffer.upload()
    val draws = runs.mapNotNull { run -> vertexBuffer.getExecuteInfo(run.draw)?.let { run.type.prepare() to it } }

    if (draws.isNotEmpty()) {
      val layout = if (depthTest) RenderPassLayouts.COLOR_DEPTH else RenderPassLayouts.COLOR_ONLY
      RenderSystem.getDevice().createCommandEncoder()
        .createRenderPass(
          { "$label geometry" }, layout, color, Optional.empty(), if (depthTest) depth else null, OptionalDouble.empty()
        )
        .use { pass -> for ((type, info) in draws) type.drawFromBuffer(info, pass) }
    }

    vertexBuffer.endDraw()
    runs.clear()
  }

  companion object {
    @PublishedApi
    internal val itemStorage = SubmitNodeStorage()

    private val vertexBuffer by lazy { StagedVertexBuffer({ "Plethora overlay" }, 64 * 1024) }

    /** Must be called once at the end of every frame in which a batch was used. */
    fun endFrame() = vertexBuffer.endFrame()
  }
}
