package wendelstein7.plethora.gameplay.modules.keyboard

import wendelstein7.plethora.Plethora.ModId
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload

data class KeyboardListenPacket(val listening: Boolean) : CustomPacketPayload {
  override fun type() = TYPE

  companion object {
    @JvmField
    val TYPE = CustomPacketPayload.Type<KeyboardListenPacket>(ModId("keyboard_listen"))

    @JvmField
    val STREAM_CODEC: StreamCodec<FriendlyByteBuf, KeyboardListenPacket> = StreamCodec.of(
      { buf, packet -> buf.writeBoolean(packet.listening) },
      { buf -> KeyboardListenPacket(buf.readBoolean()) }
    )
  }
}
