package wendelstein7.plethora.gameplay.modules.glasses.render

import com.mojang.blaze3d.ProjectionType
import com.mojang.blaze3d.pipeline.TextureTarget
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.renderpearl.api.GpuFormat
import wendelstein7.plethora.Plethora.ModId
import wendelstein7.plethora.gameplay.client.render.OverlayBatch
import wendelstein7.plethora.gameplay.client.render.OverlayRenderTypes
import wendelstein7.plethora.gameplay.modules.glasses.canvas.CanvasClient
import wendelstein7.plethora.gameplay.modules.glasses.canvas.CanvasHandler.HEIGHT
import wendelstein7.plethora.gameplay.modules.glasses.canvas.CanvasHandler.WIDTH
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.Projection
import net.minecraft.client.renderer.ProjectionMatrixBuffer
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.client.renderer.texture.AbstractTexture
import com.mojang.renderpearl.api.textures.FilterMode
import org.joml.Vector4f

/** A texture which holds the contents of a frame. */
class FrameTexture private constructor(index: Int) : AbstractTexture() {
  private val id = ModId("canvas_frame/$index")
  private val renderTypes: List<RenderType>

  init {
    val device = RenderSystem.getDevice()
    // The same usage flags as Minecraft's own render targets
    texture = device.createTexture({ "Plethora frame $index" }, 15, GpuFormat.RGBA8_UNORM, WIDTH, HEIGHT, 1, 1)
    textureView = device.createTextureView(texture!!)
    sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST)

    Minecraft.getInstance().textureManager.register(id, this)
    renderTypes = listOf(OverlayRenderTypes.frame(id, false), OverlayRenderTypes.frame(id, true))
  }

  fun renderType(depthTest: Boolean) = renderTypes[if (depthTest) 1 else 0]

  /** Draw the children of a frame to this texture. The current model-view matrix must be the identity matrix. */
  private fun draw(canvas: CanvasClient, id: Int) {
    val depth = depthTarget.depthTextureView!!
    RenderSystem.getDevice().createCommandEncoder().clearColorTexture(getTexture(), CLEAR_COLOR)

    val previousProjection = RenderSystem.getProjectionMatrixBuffer()
    val previousType = RenderSystem.getProjectionType()
    RenderSystem.setProjectionMatrix(projectionBuffer.getBuffer(projection), ProjectionType.ORTHOGRAPHIC)

    val batch = OverlayBatch("Plethora frame", getTextureView(), depth, false, null)
    Canvas2dRenderer(canvas, BatchSurface(batch)).drawChildren(id)
    batch.flush()

    if (previousProjection != null) RenderSystem.setProjectionMatrix(previousProjection, previousType)
  }

  companion object {
    private val CLEAR_COLOR = Vector4f(0f, 0f, 0f, 0f)

    /** Textures are redrawn every frame, so each can be used for a different canvas frame every time. */
    private val textures = mutableListOf<FrameTexture>()

    private val depthTarget by lazy { TextureTarget("Plethora frame", WIDTH, HEIGHT, null, GpuFormat.D32_FLOAT) }
    private val projectionBuffer by lazy { ProjectionMatrixBuffer("Plethora frame") }
    private val projection = Projection().apply {
      setupOrtho(-1000f, 1000f, WIDTH.toFloat(), HEIGHT.toFloat(), true)
    }

    fun draw(index: Int, canvas: CanvasClient, id: Int): FrameTexture {
      if (index == textures.size) textures.add(FrameTexture(index))
      return textures[index].also { it.draw(canvas, id) }
    }

    /** Release all textures which are no longer needed, only keeping the first [count]. */
    fun trim(count: Int) {
      while (textures.size > count) Minecraft.getInstance().textureManager.release(textures.removeLast().id)
    }
  }
}
