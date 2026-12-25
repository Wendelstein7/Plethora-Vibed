package wendelstein7.plethora.gameplay.modules.glasses.canvas

import wendelstein7.plethora.Plethora
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import java.util.concurrent.atomic.AtomicInteger

/** Tracks the canvases which exist on the server, and sends them to their owners. */
object CanvasHandler {
  const val ID_2D = 0
  const val ID_3D = 1

  // TODO: Configurable framebuffer scale
  const val WIDTH = 512
  const val HEIGHT = 512 / 16 * 9

  private val id = AtomicInteger(0)
  private val server = HashSet<CanvasServer>()

  fun nextId() = id.getAndIncrement()

  fun addServer(canvas: CanvasServer) {
    synchronized(server) {
      server.add(canvas)
      send(canvas, canvas.makeAddPackets())
    }
  }

  fun removeServer(canvas: CanvasServer) {
    synchronized(server) {
      server.remove(canvas)
      send(canvas, listOf(canvas.makeRemovePacket()))
    }
  }

  fun clear() {
    synchronized(server) { server.clear() }
  }

  fun update() {
    synchronized(server) {
      for (canvas in server) send(canvas, canvas.makeUpdatePackets())
    }
  }

  private fun send(canvas: CanvasServer, packets: List<CustomPacketPayload>) {
    try {
      for (packet in packets) ServerPlayNetworking.send(canvas.player, packet)
    } catch (e: Exception) {
      Plethora.log.error("Error sending canvas packet", e)
    }
  }

  @JvmStatic
  fun registerServerEvents() {
    ServerTickEvents.START_SERVER_TICK.register { update() }
    ServerLifecycleEvents.SERVER_STOPPED.register { clear() }
  }
}
