package wendelstein7.plethora.gameplay.modules.keyboard

import com.mojang.blaze3d.platform.InputConstants
import dan200.computercraft.client.gui.SDLInput
import wendelstein7.plethora.gameplay.modules.keyboard.KeyboardKeyPacket.Companion.MAX_EVENTS
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.minecraft.client.Minecraft
import net.minecraft.client.input.KeyEvent

/** Sends the keys a player presses while walking around to their neural interface, if it has a keyboard module. */
object ClientKeyListener {
  private var listening = false

  private val keyPressEvents = mutableListOf<KeyPressEvent>()
  private val charEvents = mutableListOf<CharEvent>()
  private val keyReleases = mutableListOf<Int>()

  /** The keys which the computer thinks are held. */
  private val heldKeys = mutableSetOf<Int>()

  @JvmStatic
  fun onKeyEvent(event: KeyEvent, action: Int) {
    if (!listening) return

    // Computers use GLFW's key codes, while Minecraft uses SDL
    val key = SDLInput.getKey(event)
    if (key <= 0) return

    when (action) {
      InputConstants.PRESS, InputConstants.REPEAT -> {
        keyPressEvents.add(KeyPressEvent(key, action == InputConstants.REPEAT))
        heldKeys.add(key)
      }
      InputConstants.RELEASE -> {
        keyReleases.add(key)
        heldKeys.remove(key)
      }
    }
  }

  @JvmStatic
  fun onCharEvent(ch: Int) {
    if (listening && (ch in 32..126 || ch in 160..255)) charEvents.add(CharEvent(ch.toChar()))
  }

  private fun tick(mc: Minecraft) {
    // We only receive characters while text input is enabled. Minecraft disables it whenever a screen opens or closes.
    if (listening && mc.gui.screen() == null) {
      mc.textInputManager().startTextInput(this)
    } else {
      mc.textInputManager().stopTextInput(this)

      // The screen gets all further events, so we won't know when these keys are released.
      keyReleases.addAll(heldKeys)
      heldKeys.clear()
    }

    if (keyPressEvents.isEmpty() && charEvents.isEmpty() && keyReleases.isEmpty()) return
    if (listening) {
      ClientPlayNetworking.send(
        KeyboardKeyPacket(keyPressEvents.take(MAX_EVENTS), charEvents.take(MAX_EVENTS), keyReleases.take(MAX_EVENTS))
      )
    }
    clear()
  }

  private fun clear() {
    keyPressEvents.clear()
    charEvents.clear()
    keyReleases.clear()
  }

  private fun reset() {
    listening = false
    heldKeys.clear()
    clear()
  }

  fun registerEvents() {
    ClientPlayNetworking.registerGlobalReceiver(KeyboardListenPacket.TYPE) { packet, _ ->
      listening = packet.listening
    }

    ClientTickEvents.END_CLIENT_TICK.register(::tick)

    ClientPlayConnectionEvents.DISCONNECT.register { _, mc ->
      mc.execute(::reset)
    }
  }
}
