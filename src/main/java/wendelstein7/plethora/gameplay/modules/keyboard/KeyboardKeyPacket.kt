package wendelstein7.plethora.gameplay.modules.keyboard

import wendelstein7.plethora.Plethora.ModId
import net.minecraft.network.FriendlyByteBuf
import wendelstein7.plethora.util.ext.readList
import wendelstein7.plethora.util.ext.writeList
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload

data class KeyboardKeyPacket(
  val presses:  List<KeyPressEvent>,
  val chars:    List<CharEvent>,
  val releases: List<Int>
) : CustomPacketPayload {
  override fun type() = TYPE

  companion object {
    /** The maximum number of each kind of event in one packet. */
    const val MAX_EVENTS = 128

    @JvmField
    val TYPE = CustomPacketPayload.Type<KeyboardKeyPacket>(ModId("keyboard_key"))

    @JvmField
    val STREAM_CODEC: StreamCodec<FriendlyByteBuf, KeyboardKeyPacket> = StreamCodec.of(
      { buf, packet ->
        buf.writeList(packet.presses) { it.toBytes(buf) }
        buf.writeList(packet.chars) { it.toBytes(buf) }
        buf.writeList(packet.releases) { buf.writeVarInt(it) }
      },
      { buf ->
        KeyboardKeyPacket(
          buf.readList(MAX_EVENTS) { KeyPressEvent.fromBytes(buf) },
          buf.readList(MAX_EVENTS) { CharEvent.fromBytes(buf) },
          buf.readList(MAX_EVENTS) { buf.readVarInt() }
        )
      }
    )
  }
}
