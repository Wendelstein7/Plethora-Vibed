package io.sc3.plethora.gameplay.modules.keyboard

import io.sc3.library.networking.ScLibraryPacket
import io.sc3.plethora.Plethora.ModId
import io.sc3.plethora.gameplay.modules.glasses.networking.CanvasAddPacket
import net.fabricmc.fabric.api.networking.v1.PacketSender
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientPacketListener
import net.minecraft.network.FriendlyByteBuf

data class KeyboardListenPacket(val listening: Boolean): ScLibraryPacket() {
  override val id = CanvasAddPacket.id

  override fun toBytes(buf: FriendlyByteBuf) {
    buf.writeBoolean(listening)
  }

  override fun onClientReceive(client: Minecraft, handler: ClientPacketListener,
                               responseSender: PacketSender) {
    ClientKeyListener.listening = listening
  }

  companion object {
    @JvmField
    val id = ModId("keyboard_listen")

    @JvmStatic
    fun fromBytes(buf: FriendlyByteBuf) =
      KeyboardListenPacket(buf.readBoolean())
  }
}
