package io.sc3.plethora.gameplay.modules.glasses.networking

import io.sc3.library.networking.ScLibraryPacket
import io.sc3.plethora.Plethora.ModId
import io.sc3.plethora.gameplay.modules.glasses.canvas.CanvasHandler.getClient
import io.sc3.plethora.gameplay.modules.glasses.canvas.CanvasHandler.removeClient
import net.fabricmc.fabric.api.networking.v1.PacketSender
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientPacketListener
import net.minecraft.network.FriendlyByteBuf

data class CanvasRemovePacket(var canvasId: Int = 0): ScLibraryPacket() {
  override val id = CanvasRemovePacket.id

  override fun toBytes(buf: FriendlyByteBuf) {
    buf.writeInt(canvasId)
  }

  override fun onClientReceive(client: Minecraft, handler: ClientPacketListener,
                               responseSender: PacketSender) {
    val canvas = getClient(canvasId) ?: return
    removeClient(canvas)
  }

  companion object {
    @JvmField
    val id = ModId("canvas_remove")

    @JvmStatic
    fun fromBytes(buf: FriendlyByteBuf) =
      CanvasRemovePacket(buf.readInt())
  }
}
