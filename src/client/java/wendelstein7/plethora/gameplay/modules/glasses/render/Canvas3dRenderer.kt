package wendelstein7.plethora.gameplay.modules.glasses.render

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import wendelstein7.plethora.gameplay.client.render.OverlayBatch
import wendelstein7.plethora.gameplay.client.render.OverlayRenderTypes
import wendelstein7.plethora.gameplay.modules.glasses.canvas.CanvasClient
import wendelstein7.plethora.gameplay.modules.glasses.canvas.CanvasHandler.HEIGHT
import wendelstein7.plethora.gameplay.modules.glasses.canvas.CanvasHandler.ID_3D
import wendelstein7.plethora.gameplay.modules.glasses.canvas.CanvasHandler.WIDTH
import wendelstein7.plethora.gameplay.modules.glasses.objects.object3d.Box3d
import wendelstein7.plethora.gameplay.modules.glasses.objects.object3d.DepthTestable
import wendelstein7.plethora.gameplay.modules.glasses.objects.object3d.Item3d
import wendelstein7.plethora.gameplay.modules.glasses.objects.object3d.ObjectFrame3d
import wendelstein7.plethora.gameplay.modules.glasses.objects.object3d.ObjectRoot3d
import wendelstein7.plethora.gameplay.modules.glasses.objects.object3d.Rotatable3d
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.item.ItemStackRenderState
import net.minecraft.client.renderer.state.level.CameraRenderState
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4f

private const val FRAME_SCALE = 1 / 64f

/** Draws the 3D objects of a canvas which are near the camera. */
class Canvas3dRenderer private constructor(
  private val canvas: CanvasClient,
  private val camera: CameraRenderState,
  private val roots: List<ObjectRoot3d>
) {
  private val mc = Minecraft.getInstance()
  private val frames = mutableMapOf<Int, FrameTexture>()

  /** Draw the contents of all frames to textures, which has to be done before drawing the frames themselves. */
  fun drawFrames() {
    for (root in roots) {
      canvas.forEachChild(root.id) { obj ->
        if (obj is ObjectFrame3d && canvas.hasChildren(obj.id)) {
          frames[obj.id] = FrameTexture.draw(frames.size, canvas, obj.id)
        }
      }
    }
    FrameTexture.trim(frames.size)
  }

  /** Draw either all objects which can be hidden by the level, or all objects which can't. */
  fun draw(batch: OverlayBatch, depthTest: Boolean) {
    for (root in roots) {
      val origin = root.origin.subtract(camera.pos)
      canvas.forEachChild(root.id) { obj ->
        if (obj !is DepthTestable || obj.hasDepthTest != depthTest) return@forEachChild
        when (obj) {
          is Box3d -> drawBox(batch, obj, origin)
          is Item3d -> drawItem(batch, obj, origin)
          is ObjectFrame3d -> drawFrame(batch, obj, origin)
        }
      }
    }
  }

  private fun drawBox(batch: OverlayBatch, box: Box3d, origin: Vec3) {
    val color = box.argb
    if (color ushr 24 == 0) return

    val min = origin.add(box.position); val max = min.add(box.size)
    val x = floatArrayOf(min.x.toFloat(), max.x.toFloat())
    val y = floatArrayOf(min.y.toFloat(), max.y.toFloat())
    val z = floatArrayOf(min.z.toFloat(), max.z.toFloat())

    val buffer = batch.geometry(OverlayRenderTypes.quads(box.hasDepthTest))
    for (corner in BOX_CORNERS) {
      buffer.addVertex(x[corner and 1], y[corner shr 1 and 1], z[corner shr 2]).setColor(color)
    }
  }

  private fun drawItem(batch: OverlayBatch, obj: Item3d, origin: Vec3) {
    val state = ItemStackRenderState()
    mc.itemModelResolver.updateForTopItem(state, ItemStack(obj.item), ItemDisplayContext.NONE, mc.level, null, 0)
    if (state.isEmpty) return

    batch.item(state) {
      val pos = origin.add(obj.position)
      translate(pos.x, pos.y, pos.z)
      scale(obj.scale, obj.scale, obj.scale)
      applyRotation(obj, true)
    }
  }

  private fun drawFrame(batch: OverlayBatch, frame: ObjectFrame3d, origin: Vec3) {
    val texture = frames[frame.id] ?: return
    val pos = origin.add(frame.position)

    val poseStack = PoseStack()
    poseStack.translate(pos.x, pos.y, pos.z)
    poseStack.scale(FRAME_SCALE, -FRAME_SCALE, FRAME_SCALE)
    poseStack.applyRotation(frame, false)
    val matrix = Matrix4f(poseStack.last().pose())

    val w = WIDTH.toFloat(); val h = HEIGHT.toFloat()
    val buffer = batch.geometry(texture.renderType(frame.hasDepthTest))
    buffer.addVertex(matrix, 0f, h, 0f).setUv(0f, 0f).setColor(-1)
    buffer.addVertex(matrix, w, h, 0f).setUv(1f, 0f).setColor(-1)
    buffer.addVertex(matrix, w, 0f, 0f).setUv(1f, 1f).setColor(-1)
    buffer.addVertex(matrix, 0f, 0f, 0f).setUv(0f, 1f).setColor(-1)
  }

  private fun PoseStack.applyRotation(obj: Rotatable3d, flipPitch: Boolean) {
    val rotation = obj.rotation
    if (rotation == null) {
      // Face the player
      rotateDegrees(Axis.YP, 180 - camera.yRot)
      rotateDegrees(Axis.XP, if (flipPitch) -camera.xRot else camera.xRot)
    } else {
      rotateDegrees(Axis.XP, rotation.x.toFloat())
      rotateDegrees(Axis.YP, rotation.y.toFloat())
      rotateDegrees(Axis.ZP, rotation.z.toFloat())
    }
  }

  companion object {
    /** The corners of each side of a box, as a bit mask of the axes (1 = X, 2 = Y, 4 = Z) on which to use the maximum. */
    private val BOX_CORNERS = intArrayOf(
      0, 1, 5, 4, // Down
      2, 6, 7, 3, // Up
      0, 2, 3, 1, // North
      4, 5, 7, 6, // South
      1, 3, 7, 5, // East
      0, 4, 6, 2, // West
    )

    /** Get a renderer for this canvas, or null if there's nothing to draw. */
    fun create(canvas: CanvasClient, camera: CameraRenderState): Canvas3dRenderer? {
      if (!canvas.hasChildren(ID_3D)) return null

      val mc = Minecraft.getInstance()
      val dimension = mc.level?.dimension()?.identifier() ?: return null
      val distance = mc.options.effectiveRenderDistance * 16.0

      // TODO: Determine a better way of handling this.
      val roots = mutableListOf<ObjectRoot3d>()
      canvas.forEachChild(ID_3D) {
        if (it is ObjectRoot3d && it.worldKey == dimension && it.origin.closerThan(camera.pos, distance)) roots.add(it)
      }
      return if (roots.isEmpty()) null else Canvas3dRenderer(canvas, camera, roots)
    }
  }
}
