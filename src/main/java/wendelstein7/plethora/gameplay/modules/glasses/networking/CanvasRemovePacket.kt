package wendelstein7.plethora.gameplay.modules.glasses.networking

import wendelstein7.plethora.Plethora.ModId
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload

data class CanvasRemovePacket(val canvasId: Int) : CustomPacketPayload {
  override fun type() = TYPE

  companion object {
    @JvmField
    val TYPE = CustomPacketPayload.Type<CanvasRemovePacket>(ModId("canvas_remove"))

    @JvmField
    val STREAM_CODEC: StreamCodec<FriendlyByteBuf, CanvasRemovePacket> = StreamCodec.of(
      { buf, packet -> buf.writeInt(packet.canvasId) },
      { buf -> CanvasRemovePacket(buf.readInt()) }
    )
  }
}
