package wendelstein7.plethora.test

import dan200.computercraft.api.ComputerCraftAPI
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import java.util.concurrent.TimeUnit
import java.util.concurrent.locks.LockSupport

object TestMod : ModInitializer {
  private val TICK = TimeUnit.MILLISECONDS.toNanos(50)

  private var tickStart = 0L

  override fun onInitialize() {
    ComputerCraftAPI.registerAPIFactory(::TestApi)

    // The test server runs ticks as fast as it can, but computers run in real time. Slow the server down to its normal
    // speed while there are scripts running.
    ServerTickEvents.START_SERVER_TICK.register { tickStart = System.nanoTime() }
    ServerTickEvents.END_SERVER_TICK.register {
      if (TestApi.states.values.none { it.running }) return@register
      while (true) {
        val remaining = tickStart + TICK - System.nanoTime()
        if (remaining <= 0) break
        LockSupport.parkNanos(remaining)
      }
    }
  }
}
