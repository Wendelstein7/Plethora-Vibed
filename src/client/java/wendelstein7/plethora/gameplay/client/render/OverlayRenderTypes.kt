package wendelstein7.plethora.gameplay.client.render

import com.mojang.blaze3d.pipeline.RenderPipeline
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.renderpearl.api.pipeline.BlendFunction
import com.mojang.renderpearl.api.pipeline.ColorTargetState
import com.mojang.renderpearl.api.pipeline.DepthStencilState
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology
import wendelstein7.plethora.Plethora.ModId
import net.minecraft.client.gui.GuiPipeline
import net.minecraft.client.renderer.BindGroupLayouts
import net.minecraft.client.renderer.pipeline.RenderPipelines
import net.minecraft.client.renderer.rendertype.RenderSetup
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.resources.Identifier

/**
 * Render types for things which are drawn on top of the finished level by [OverlayBatch].
 *
 * The types without a depth test must be drawn in a pass without a depth buffer, which [OverlayBatch] takes care of.
 */
object OverlayRenderTypes {
  /** The same as Minecraft's GUI pipeline, but draws shapes no matter which way round their points are. */
  val GUI: GuiPipeline = GuiPipeline.of { guiPipeline }
  private val guiPipeline = colored("canvas_gui", "core/gui")

  private val quads = type("overlay_quads", colored("overlay_quads", "core/position_color"))

  private val quadsDepthTested = type("overlay_quads_depth", colored("overlay_quads_depth", "core/position_color") {
    withDepthStencilState(DepthStencilState.DEFAULT)
  })

  private val flarePipeline = textured("overlay_flare", BlendFunction.TRANSLUCENT)

  // The contents of a frame are already blended with its (transparent) background, so the alpha is premultiplied.
  private val framePipeline = textured("overlay_frame", BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA)
  private val framePipelineDepthTested = textured("overlay_frame_depth", BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA) {
    withDepthStencilState(DepthStencilState.DEFAULT)
  }

  /** Coloured, translucent quads. */
  fun quads(depthTest: Boolean): RenderType = if (depthTest) quadsDepthTested else quads

  fun flare(texture: Identifier): RenderType = textured("overlay_flare", flarePipeline, texture)

  fun frame(texture: Identifier, depthTest: Boolean): RenderType =
    if (depthTest) textured("overlay_frame_depth", framePipelineDepthTested, texture)
    else textured("overlay_frame", framePipeline, texture)

  private fun colored(name: String, shader: String, configure: RenderPipeline.Builder.() -> Unit = {}) =
    pipeline(name, shader, BlendFunction.TRANSLUCENT) {
      withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
      configure()
    }

  private fun textured(name: String, blend: BlendFunction, configure: RenderPipeline.Builder.() -> Unit = {}) =
    pipeline(name, "core/position_tex_color", blend) {
      withBindGroupLayout(BindGroupLayouts.SAMPLER0)
      withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
      configure()
    }

  /** Create a pipeline, which is compiled the first time it is used. */
  private fun pipeline(
    name: String, shader: String, blend: BlendFunction, configure: RenderPipeline.Builder.() -> Unit
  ): RenderPipeline =
    RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
      .withLocation(ModId("pipeline/$name"))
      .withBindGroupLayout(BindGroupLayouts.PROJECTION)
      .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
      .withVertexShader(shader)
      .withFragmentShader(shader)
      .withColorTargetState(ColorTargetState(blend))
      .withPrimitiveTopology(PrimitiveTopology.QUADS)
      .withCull(false)
      .apply(configure)
      .build()

  private fun type(name: String, pipeline: RenderPipeline) =
    RenderType.create("plethora_$name", RenderSetup.nonOitBuilder(pipeline).createRenderSetup())

  private fun textured(name: String, pipeline: RenderPipeline, texture: Identifier) =
    RenderType.create("plethora_$name", RenderSetup.nonOitBuilder(pipeline).withTexture("Sampler0", texture).createRenderSetup())
}
