package wendelstein7.plethora.gameplay.modules.keyboard

import wendelstein7.plethora.Plethora
import wendelstein7.plethora.api.module.IModuleAccess
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.server.level.ServerPlayer
import java.util.UUID

object ServerKeyListener {
  /** The modules listening to each player. Respawning creates a new [ServerPlayer], so these are stored by their UUID. */
  private val listeners = HashMap<UUID, MutableSet<IModuleAccess>>()

  fun add(player: ServerPlayer, access: IModuleAccess) {
    synchronized(listeners) {
      listeners.computeIfAbsent(player.uuid) { HashSet(1) }.add(access)

      // Notify the client to start listening. It may have joined again since the previous module was added.
      ServerPlayNetworking.send(player, KeyboardListenPacket(true))
    }
  }

  fun remove(player: ServerPlayer, access: IModuleAccess) {
    synchronized(listeners) {
      val accesses = listeners[player.uuid] ?: return

      // Notify the client to stop listening
      if (accesses.remove(access) && accesses.isEmpty()) {
        listeners.remove(player.uuid)
        ServerPlayNetworking.send(player, KeyboardListenPacket(false))
      }
    }
  }

  fun clear() {
    synchronized(listeners) { listeners.clear() }
  }

  fun process(player: ServerPlayer, presses: List<KeyPressEvent>, chars: List<CharEvent>, releases: List<Int>) {
    try {
      synchronized(listeners) {
        val accesses = listeners[player.uuid] ?: return
        accesses.forEach { access ->
          presses.forEach {
            if (it.key > 0) access.queueEvent("key", it.key, it.repeat)
          }

          chars.forEach {
            if (it.char.code in 32..126 || it.char.code in 160..255) {
              access.queueEvent("char", it.char.toString())
            }
          }

          releases.forEach {
            if (it > 0) access.queueEvent("key_up", it)
          }
        }
      }
    } catch (e: Exception) {
      Plethora.log.error("Error processing keyboard events", e)
    }
  }

  @JvmStatic
  fun registerEvents() {
    ServerLifecycleEvents.SERVER_STARTING.register { clear() }
    ServerLifecycleEvents.SERVER_STOPPING.register { clear() }
  }
}
