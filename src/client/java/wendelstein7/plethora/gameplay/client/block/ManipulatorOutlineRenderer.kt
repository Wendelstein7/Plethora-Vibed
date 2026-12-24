package wendelstein7.plethora.gameplay.client.block

import wendelstein7.plethora.gameplay.manipulator.ManipulatorBlock
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.rendertype.RenderTypes
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState
import net.minecraft.util.ARGB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.shapes.Shapes

/** Outlines the module slot which the player is looking at, instead of the whole manipulator. */
object ManipulatorOutlineRenderer {
  private val COLOR = ARGB.white(0.4f)

  fun onBlockOutline(ctx: LevelRenderContext, outline: BlockOutlineRenderState): Boolean {
    val mc = Minecraft.getInstance()
    val pos = outline.pos

    val state = mc.level?.getBlockState(pos) ?: return true
    val manipulator = state.block as? ManipulatorBlock ?: return true

    val result = mc.hitResult as? BlockHitResult ?: return true
    if (result.type != HitResult.Type.BLOCK || result.blockPos != pos) return true

    val hit = result.location.subtract(pos.x.toDouble(), pos.y.toDouble(), pos.z.toDouble())
    val hitBox = manipulator.type.boxesFor(state.getValue(ManipulatorBlock.FACING).opposite)
      .firstOrNull { it.inflate(ManipulatorBlock.BOX_EXPAND).contains(hit) } ?: return true

    val gameRenderer = ctx.gameRenderer()
    val renderType = if (gameRenderer.useImprovedTransparency()) {
      RenderTypes.linesTranslucentNoDepthWrite()
    } else {
      RenderTypes.linesTranslucent()
    }

    val camera = ctx.levelState().cameraRenderState.pos
    val matrices = ctx.poseStack()
    matrices.pushPose()
    matrices.translate(pos.x - camera.x, pos.y - camera.y, pos.z - camera.z)
    ctx.submitNodeCollector().submitShapeOutline(
      matrices, Shapes.create(hitBox), renderType, COLOR,
      gameRenderer.gameRenderState().windowRenderState.appropriateLineWidth, outline.isTranslucent
    )
    matrices.popPose()

    return false
  }
}
