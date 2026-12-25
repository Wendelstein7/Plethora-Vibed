package wendelstein7.plethora.gameplay.redstone

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents
import net.minecraft.server.level.ServerLevel
import java.util.*
import java.util.concurrent.ConcurrentHashMap

object RedstoneIntegratorTicker {
  private val toTick = Collections.newSetFromMap(ConcurrentHashMap<RedstoneIntegratorBlockEntity, Boolean>())

  fun enqueueTick(be: RedstoneIntegratorBlockEntity) {
    toTick.add(be)
  }

  fun handleTick() {
    val waiting = mutableListOf<RedstoneIntegratorBlockEntity>()
    val it = toTick.iterator()
    while (it.hasNext()) {
      val be = it.next()
      // Remove it before updating: programs may change an output in response to the events this queues, and so add it to
      // the set again.
      it.remove()
      if (!be.updateOnce()) waiting.add(be)
    }
    // Not while iterating, as we could come across them again and again.
    toTick.addAll(waiting)
  }

  fun handleUnload(eventWorld: ServerLevel) {
    val it = toTick.iterator()
    while (it.hasNext()) {
      val world = it.next().level
      if (world == null || world === eventWorld) it.remove()
    }
  }

  @JvmStatic
  fun registerEvents() {
    ServerTickEvents.START_SERVER_TICK.register { handleTick() }
    ServerLevelEvents.UNLOAD.register { _, world -> handleUnload(world) }
  }
}
