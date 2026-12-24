package wendelstein7.plethora.gameplay.client.render

import com.mojang.blaze3d.pipeline.TextureTarget
import com.mojang.blaze3d.platform.Lighting
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.renderpearl.api.GpuFormat
import com.mojang.renderpearl.api.buffers.GpuBufferSlice
import wendelstein7.plethora.gameplay.modules.glasses.canvas.CanvasClientHandler
import wendelstein7.plethora.gameplay.modules.glasses.render.Canvas3dRenderer
import wendelstein7.plethora.gameplay.modules.glasses.render.FrameTexture
import wendelstein7.plethora.gameplay.overlay.OverlayRenderer
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.state.level.CameraRenderState

/**
 * Draws the 3D canvas and the scanner and sensor overlays on top of the level.
 *
 * This happens once the level is completely finished (but before the player's hand is drawn), rather than in one of the
 * level's own render phases. That gives us control over the order things are drawn in, no matter which transparency mode
 * is used.
 */
object LevelOverlayRenderer {
  private var depthTarget: TextureTarget? = null

  @JvmStatic
  fun render(camera: CameraRenderState, partialTicks: Float, noFog: GpuBufferSlice) {
    val mc = Minecraft.getInstance()
    val player = mc.player ?: return
    val canvas = CanvasClientHandler.getCanvas(player)?.let { Canvas3dRenderer.create(it, camera) }
    val flares = OverlayRenderer.collectFlares(player, partialTicks)
    if (canvas == null) FrameTexture.trim(0)
    if (canvas == null && flares.isEmpty()) return

    val fog = RenderSystem.getShaderFog()
    val modelView = RenderSystem.getModelViewStack()
    modelView.pushMatrix()

    try {
      modelView.identity()
      RenderSystem.setShaderFog(noFog)
      canvas?.drawFrames()

      modelView.set(camera.viewRotationMatrix)
      if (fog != null) RenderSystem.setShaderFog(fog)

      val target = mc.gameRenderer.mainRenderTarget()
      val color = target.colorTextureView!!

      if (canvas != null) {
        val batch = OverlayBatch("Plethora canvas", color, target.depthTextureView!!, true, Lighting.Entry.LEVEL)
        canvas.draw(batch, true)
        batch.flush()
      }

      val depth = getDepthTarget(target.width, target.height).depthTextureView!!
      val batch = OverlayBatch("Plethora overlay", color, depth, false, Lighting.Entry.LEVEL)
      canvas?.draw(batch, false)
      FlareRenderer.draw(batch, camera, flares)
      batch.flush()
    } finally {
      modelView.popMatrix()
      if (fog != null) RenderSystem.setShaderFog(fog)
      mc.gameRenderer.lighting().setupFor(Lighting.Entry.LEVEL)
      OverlayBatch.endFrame()
    }
  }

  /** A depth buffer for items which should be visible through walls, but still have to be drawn correctly themselves. */
  private fun getDepthTarget(width: Int, height: Int): TextureTarget {
    val target = depthTarget
      ?: TextureTarget("Plethora overlay", width, height, null, GpuFormat.D32_FLOAT).also { depthTarget = it }
    if (target.width != width || target.height != height) target.resize(width, height)
    return target
  }
}
