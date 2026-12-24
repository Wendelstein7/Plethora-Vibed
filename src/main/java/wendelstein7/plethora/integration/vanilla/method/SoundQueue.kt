package wendelstein7.plethora.integration.vanilla.method

import dan200.computercraft.api.lua.LuaException
import net.minecraft.server.MinecraftServer
import wendelstein7.plethora.Plethora.config
import wendelstein7.plethora.api.method.FutureMethodResult
import wendelstein7.plethora.api.method.IAttachable
import wendelstein7.plethora.api.method.IResultExecutor
import wendelstein7.plethora.api.reference.ConstantReference
import java.util.concurrent.ConcurrentLinkedQueue

/**
 * The sounds a single note block module is about to play. Only so many of these are played in each tick, as they are sent to
 * every player nearby.
 */
class SoundQueue(private val server: MinecraftServer) : ConstantReference<SoundQueue>, IAttachable {
  private class Sound(val play: () -> Unit) {
    @Volatile
    var done = false
  }

  private val sounds = ConcurrentLinkedQueue<Sound>()

  /** The tick we last played a sound in, and how many of them. Only used on the main thread. */
  private var tick = -1
  private var played = 0

  override fun get() = this
  override fun safeGet() = this

  /**
   * Play a sound in the next tick, without waiting for it: this keeps the sounds of a chord together. If there are too many
   * already, wait until it is the turn of this one.
   */
  fun add(executor: IResultExecutor, play: () -> Unit): FutureMethodResult {
    val sound = Sound(play)
    val wait = sounds.size >= config.noteBlock.maxNotesPerTick
    sounds.add(sound)

    val result = FutureMethodResult.awaiting({ update(); sound.done }, { FutureMethodResult.empty() })
    if (wait) return result
    try {
      executor.executeAsync(result)
    } catch (e: LuaException) {
      sounds.remove(sound)
      throw e
    }
    return FutureMethodResult.empty()
  }

  /** Play as many sounds as we can in this tick, in the order they were added. */
  private fun update() {
    if (tick != server.tickCount) {
      tick = server.tickCount
      played = 0
    }

    while (played < config.noteBlock.maxNotesPerTick) {
      val sound = sounds.poll() ?: return
      played++
      try {
        sound.play()
      } catch (_: LuaException) {
        // The module is gone
      } finally {
        sound.done = true
      }
    }
  }

  override fun attach() {}

  /** Nobody is there to play the remaining sounds, so don't keep them for whoever comes next. */
  override fun detach() = sounds.clear()
}
