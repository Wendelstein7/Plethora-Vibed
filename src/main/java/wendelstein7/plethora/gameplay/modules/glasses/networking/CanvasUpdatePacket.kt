package wendelstein7.plethora.gameplay.modules.glasses.networking

import wendelstein7.plethora.Plethora.ModId
import wendelstein7.plethora.gameplay.modules.glasses.objects.BaseObject
import wendelstein7.plethora.gameplay.modules.glasses.objects.ObjectRegistry
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload

/**
 * Sends the objects which were changed or removed since the last update. See [CanvasAddPacket] for why [changed] is
 * serialised.
 */
class CanvasUpdatePacket private constructor(
  val canvasId: Int,
  private val changed: ByteArray,
  val removed: IntArray
) : CustomPacketPayload {
  constructor(canvasId: Int, changed: Collection<BaseObject>, removed: IntArray) :
    this(canvasId, ObjectRegistry.serialise(changed), removed)

  fun readChanged(): List<BaseObject> = ObjectRegistry.deserialise(changed)

  override fun type() = TYPE

  companion object {
    @JvmField
    val TYPE = CustomPacketPayload.Type<CanvasUpdatePacket>(ModId("canvas_update"))

    @JvmField
    val STREAM_CODEC: StreamCodec<FriendlyByteBuf, CanvasUpdatePacket> = StreamCodec.of(
      { buf, packet ->
        buf.writeInt(packet.canvasId)
        buf.writeByteArray(packet.changed)
        buf.writeVarIntArray(packet.removed)
      },
      { buf -> CanvasUpdatePacket(buf.readInt(), buf.readByteArray(), buf.readVarIntArray()) }
    )
  }
}
