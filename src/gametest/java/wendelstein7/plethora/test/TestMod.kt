package wendelstein7.plethora.test

import dan200.computercraft.api.ComputerCraftAPI
import dan200.computercraft.core.ComputerContext
import dan200.computercraft.core.computer.computerthread.ComputerThread
import dan200.computercraft.shared.computer.core.ServerContext
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.minecraft.server.MinecraftServer
import java.util.concurrent.TimeUnit
import java.util.concurrent.locks.LockSupport

object TestMod : ModInitializer {
  private val TICK = TimeUnit.MILLISECONDS.toNanos(50)

  /** The longest we wait for computers in each tick, in case some of them never stop. */
  private val LONGEST_TICK = TimeUnit.SECONDS.toNanos(1)

  private val computerContext = ServerContext::class.java.getDeclaredMethod("computerContext").apply { isAccessible = true }
  private val hasPendingWork = ComputerThread::class.java.getDeclaredMethod("hasPendingWork").apply { isAccessible = true }

  private var tickStart = 0L

  override fun onInitialize() {
    ComputerCraftAPI.registerAPIFactory(::TestApi)
    TestUpgrade.register()

    // The test server runs ticks as fast as it can, but computers run in real time. Slow the server down to its normal
    // speed while there are scripts running. All tests start their computers at the same time, which can take seconds on
    // a slow machine, so also wait for computers which have not had their turn yet.
    ServerTickEvents.START_SERVER_TICK.register { tickStart = System.nanoTime() }
    ServerTickEvents.END_SERVER_TICK.register { server ->
      if (TestApi.states.values.none { it.running }) return@register
      while (true) {
        val remaining = tickStart + TICK - System.nanoTime()
        if (remaining <= 0) break
        LockSupport.parkNanos(remaining)
      }
      while (areComputersWaiting(server) && System.nanoTime() - tickStart < LONGEST_TICK) LockSupport.parkNanos(TICK / 50)
    }
  }

  private fun areComputersWaiting(server: MinecraftServer): Boolean {
    val context = computerContext.invoke(ServerContext.get(server)) as ComputerContext
    return hasPendingWork.invoke(context.computerScheduler()) as Boolean
  }
}
