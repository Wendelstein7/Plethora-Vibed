package wendelstein7.plethora.gameplay.modules.glasses.canvas

import wendelstein7.plethora.Plethora.ModId
import wendelstein7.plethora.gameplay.modules.glasses.canvas.CanvasHandler.HEIGHT
import wendelstein7.plethora.gameplay.modules.glasses.canvas.CanvasHandler.ID_2D
import wendelstein7.plethora.gameplay.modules.glasses.canvas.CanvasHandler.WIDTH
import wendelstein7.plethora.gameplay.modules.glasses.networking.CanvasAddPacket
import wendelstein7.plethora.gameplay.modules.glasses.networking.CanvasRemovePacket
import wendelstein7.plethora.gameplay.modules.glasses.networking.CanvasUpdatePacket
import wendelstein7.plethora.gameplay.modules.glasses.render.Canvas2dRenderer
import wendelstein7.plethora.gameplay.modules.glasses.render.GuiSurface
import wendelstein7.plethora.gameplay.neural.NeuralHelpers
import wendelstein7.plethora.gameplay.registry.ModDataComponents
import wendelstein7.plethora.gameplay.registry.PlethoraModules
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.component.CustomData

/** Tracks the canvases the server sent us, and draws the 2D one of the neural interface the player is wearing. */
object CanvasClientHandler {
  private val canvases = Int2ObjectOpenHashMap<CanvasClient>()

  /** The data we last read the ID of a canvas from. This is needed several times each frame, but rarely changes. */
  private var lastData: CustomData? = null
  private var lastId: Int? = null

  fun registerEvents() {
    // These are all called on the render thread
    ClientPlayNetworking.registerGlobalReceiver(CanvasAddPacket.TYPE) { packet, _ ->
      val canvas = CanvasClient(packet.canvasId)
      packet.readObjects().forEach(canvas::updateObject)
      canvases.put(canvas.id, canvas)
    }

    ClientPlayNetworking.registerGlobalReceiver(CanvasRemovePacket.TYPE) { packet, _ ->
      canvases.remove(packet.canvasId)
    }

    ClientPlayNetworking.registerGlobalReceiver(CanvasUpdatePacket.TYPE) { packet, _ ->
      val canvas = canvases[packet.canvasId] ?: return@registerGlobalReceiver
      packet.readChanged().forEach(canvas::updateObject)
      packet.removed.forEach(canvas::remove)
    }

    ClientPlayConnectionEvents.DISCONNECT.register { _, mc -> mc.execute(canvases::clear) }

    // Below the crosshair, and unlike the hotbar this is visible to spectators as well.
    HudElementRegistry.attachElementBefore(VanillaHudElements.CROSSHAIR, ModId("canvas"), ::extractHud)
  }

  /** Get the canvas of the neural interface which [player] is wearing. */
  fun getCanvas(player: Player): CanvasClient? {
    if (canvases.isEmpty()) return null

    val stack = NeuralHelpers.getStack(player).orElse(null) ?: return null
    val data = stack.get(ModDataComponents.MODULE_DATA) ?: return null
    if (data !== lastData) {
      lastData = data
      lastId = data.copyTag().getCompound(PlethoraModules.GLASSES_M.toString()).flatMap { it.getInt("id") }.orElse(null)
    }
    return lastId?.let(canvases::get)
  }

  private fun extractHud(graphics: GuiGraphicsExtractor) {
    val mc = Minecraft.getInstance()
    val canvas = getCanvas(mc.player ?: return) ?: return
    if (!canvas.hasChildren(ID_2D)) return

    val pose = graphics.pose()
    pose.pushMatrix()
    // The canvas always fills the whole screen, no matter its size
    pose.scale(graphics.guiWidth() / WIDTH.toFloat(), graphics.guiHeight() / HEIGHT.toFloat())
    val surface = GuiSurface(graphics)
    Canvas2dRenderer(canvas, surface).drawChildren(ID_2D)
    surface.finish()
    pose.popMatrix()
  }
}
