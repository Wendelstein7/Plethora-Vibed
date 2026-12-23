package io.sc3.plethora.gameplay.registry

import io.sc3.plethora.gameplay.modules.glasses.networking.CanvasAddPacket
import io.sc3.plethora.gameplay.modules.glasses.networking.CanvasRemovePacket
import io.sc3.plethora.gameplay.modules.glasses.networking.CanvasUpdatePacket
import io.sc3.plethora.gameplay.modules.keyboard.KeyboardKeyPacket
import io.sc3.plethora.gameplay.modules.keyboard.KeyboardListenPacket
import io.sc3.plethora.gameplay.modules.keyboard.ServerKeyListener
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking

object ModPackets {
  /** Registers all packets, and the handlers for those sent to the server. The client registers its own handlers. */
  @JvmStatic
  fun register() {
    with(PayloadTypeRegistry.clientboundPlay()) {
      register(CanvasAddPacket.TYPE, CanvasAddPacket.STREAM_CODEC)
      register(CanvasRemovePacket.TYPE, CanvasRemovePacket.STREAM_CODEC)
      register(CanvasUpdatePacket.TYPE, CanvasUpdatePacket.STREAM_CODEC)
      register(KeyboardListenPacket.TYPE, KeyboardListenPacket.STREAM_CODEC)
    }

    PayloadTypeRegistry.serverboundPlay().register(KeyboardKeyPacket.TYPE, KeyboardKeyPacket.STREAM_CODEC)

    ServerPlayNetworking.registerGlobalReceiver(KeyboardKeyPacket.TYPE) { packet, ctx ->
      ServerKeyListener.process(ctx.player(), packet.presses, packet.chars, packet.releases)
    }
  }
}
