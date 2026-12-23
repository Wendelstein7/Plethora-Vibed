package io.sc3.plethora.gameplay.modules.keyboard

import io.sc3.library.networking.ScLibraryPacket
import io.sc3.plethora.Plethora.ModId
import net.fabricmc.fabric.api.networking.v1.PacketSender
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.FriendlyByteBuf.limitValue
import net.minecraft.server.MinecraftServer
import net.minecraft.server.network.ServerGamePacketListenerImpl
import net.minecraft.server.level.ServerPlayer

data class KeyboardKeyPacket(
  val presses:  List<KeyPressEvent>,
  val chars:    List<CharEvent>,
  val releases: List<Int>
): ScLibraryPacket() {
  override val id = KeyboardKeyPacket.id

  override fun toBytes(buf: FriendlyByteBuf) {
    buf.writeCollection(presses) { b, p -> p.toBytes(b) }
    buf.writeCollection(chars) { b, c -> c.toBytes(b) }
    buf.writeCollection(releases, FriendlyByteBuf::writeVarInt)
  }

  override fun onServerReceive(server: MinecraftServer, player: ServerPlayer, handler: ServerGamePacketListenerImpl,
                               responseSender: PacketSender) {
    ServerKeyListener.process(player, presses, chars, releases)
  }

  companion object {
    @JvmField
    val id = ModId("keyboard_key")

    @JvmStatic
    fun fromBytes(buf: FriendlyByteBuf) = KeyboardKeyPacket(
      buf.readCollection(limitValue({ mutableListOf() }, 128)) { KeyPressEvent.fromBytes(it) },
      buf.readCollection(limitValue({ mutableListOf() }, 128)) { CharEvent.fromBytes(it) },
      buf.readCollection(limitValue({ mutableListOf() }, 128)) { it.readVarInt() }
    )
  }
}

