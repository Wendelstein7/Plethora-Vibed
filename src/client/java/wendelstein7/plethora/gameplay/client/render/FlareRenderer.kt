package wendelstein7.plethora.gameplay.client.render

import com.mojang.math.Axis
import wendelstein7.plethora.Plethora
import wendelstein7.plethora.Plethora.ModId
import net.minecraft.client.renderer.state.level.CameraRenderState
import net.minecraft.resources.Identifier
import net.minecraft.util.ARGB
import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4f
import java.awt.Color

/** A coloured glow at a position in the world, visible through walls. */
class Flare(val pos: Vec3, val color: FlareColor, val ticks: Float)

data class FlareColor(val rgb: Int, val offset: Float) {
  companion object {
    fun byId(colourConfig: Map<String, String>, id: Identifier): FlareColor {
      // Generate an offset based off the hash code
      val offset = (id.hashCode() % (Math.PI * 2)).toFloat()

      // Get the colour from the config, or choose one from the hash code. This isn't very fancy, but it generally works
      val rgb = colourConfig[id.toString()]?.let(::parse) ?: Color.HSBtoRGB(
        Mth.sin(offset.toDouble()) / 2.0f + 0.5f,
        Mth.cos(offset.toDouble()) / 2.0f + 0.5f,
        1.0f
      )

      return FlareColor(rgb, offset)
    }

    /** Parse a colour from the config, or return null if it is not valid. */
    fun parse(colour: String): Int? = try {
      Color.decode(colour).rgb
    } catch (_: NumberFormatException) {
      Plethora.log.warn("Invalid colour '{}' in config/plethora.hocon, it should look like #ff0000", colour)
      null
    }
  }
}

object FlareRenderer {
  private val renderType by lazy { OverlayRenderTypes.flare(ModId("textures/misc/flare.png")) }

  fun draw(batch: OverlayBatch, camera: CameraRenderState, flares: List<Flare>) {
    if (flares.isEmpty()) return

    val matrix = Matrix4f()
    for (flare in flares) {
      val pos = flare.pos.subtract(camera.pos)
      matrix.translation(pos.x.toFloat(), pos.y.toFloat(), pos.z.toFloat())
        .rotate(Axis.YP.rotationDegrees(-camera.yRot))
        .rotate(Axis.XP.rotationDegrees(camera.xRot))

      // The size is function of ticks and the id: ensures slightly different sizes
      val size = 0.2f + Mth.sin(flare.ticks / 100.0 + flare.color.offset) / 16.0f

      // Inner highlight, outer aura
      quad(batch, matrix, size, ARGB.color(0.5f, flare.color.rgb))
      quad(batch, matrix, size * 2, ARGB.color(0.2f, flare.color.rgb))
    }
  }

  private fun quad(batch: OverlayBatch, matrix: Matrix4f, size: Float, color: Int) {
    val buffer = batch.geometry(renderType)
    buffer.addVertex(matrix, -size, -size, 0f).setUv(0f, 1f).setColor(color)
    buffer.addVertex(matrix, -size, +size, 0f).setUv(1f, 1f).setColor(color)
    buffer.addVertex(matrix, +size, +size, 0f).setUv(1f, 0f).setColor(color)
    buffer.addVertex(matrix, +size, -size, 0f).setUv(0f, 0f).setColor(color)
  }
}
