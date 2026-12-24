package wendelstein7.plethora.gameplay.client.render

import com.mojang.renderpearl.api.pipeline.BlendFunction
import com.mojang.renderpearl.api.pipeline.ColorTargetState
import com.mojang.renderpearl.api.pipeline.DepthStencilState
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology
import com.mojang.renderpearl.api.pipeline.RenderPipeline
import wendelstein7.plethora.Plethora.ModId
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.client.renderer.rendertype.RenderSetup
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.resources.Identifier
import java.util.Optional

/**
 * Render types for things which are drawn on top of the finished level by [OverlayBatch].
 *
 * The types without a depth test must be drawn in a pass without a depth buffer, which [OverlayBatch] takes care of.
 */
object OverlayRenderTypes {
  /** The same as Minecraft's GUI pipeline, but draws shapes no matter which way round their points are. */
  val GUI: RenderPipeline = pipeline("canvas_gui", RenderPipelines.GUI_SNIPPET) {}

  private val quads = type("overlay_quads", pipeline("overlay_quads", RenderPipelines.DEBUG_FILLED_SNIPPET) {
    withDepthStencilState(Optional.empty())
  })

  private val quadsDepthTested = type("overlay_quads_depth", pipeline("overlay_quads_depth", RenderPipelines.DEBUG_FILLED_SNIPPET) {
    withDepthStencilState(DepthStencilState.DEFAULT)
  })

  private val flarePipeline = pipeline("overlay_flare", RenderPipelines.GUI_TEXTURED_SNIPPET) {}

  // The contents of a frame are already blended with its (transparent) background, so the alpha is premultiplied.
  private val framePipeline = pipeline("overlay_frame", RenderPipelines.GUI_TEXTURED_SNIPPET) {
    withColorTargetState(ColorTargetState(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA))
  }
  private val framePipelineDepthTested = pipeline("overlay_frame_depth", RenderPipelines.GUI_TEXTURED_SNIPPET) {
    withColorTargetState(ColorTargetState(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA))
    withDepthStencilState(DepthStencilState.DEFAULT)
  }

  /** Pipelines have to be registered before the first resource reload. */
  fun init() {}

  /** Coloured, translucent quads. */
  fun quads(depthTest: Boolean): RenderType = if (depthTest) quadsDepthTested else quads

  fun flare(texture: Identifier): RenderType = textured("overlay_flare", flarePipeline, texture)

  fun frame(texture: Identifier, depthTest: Boolean): RenderType =
    if (depthTest) textured("overlay_frame_depth", framePipelineDepthTested, texture)
    else textured("overlay_frame", framePipeline, texture)

  private fun pipeline(name: String, snippet: RenderPipeline.Snippet, configure: RenderPipeline.Builder.() -> Unit) =
    RenderPipelines.register(
      RenderPipeline.builder(snippet)
        .withLocation(ModId("pipeline/$name"))
        .withPrimitiveTopology(PrimitiveTopology.QUADS)
        .withCull(false)
        .apply(configure)
        .build()
    )

  private fun type(name: String, pipeline: RenderPipeline) =
    RenderType.create("plethora_$name", RenderSetup.builder(pipeline).createRenderSetup())

  private fun textured(name: String, pipeline: RenderPipeline, texture: Identifier) =
    RenderType.create("plethora_$name", RenderSetup.builder(pipeline).withTexture("Sampler0", texture).createRenderSetup())
}
