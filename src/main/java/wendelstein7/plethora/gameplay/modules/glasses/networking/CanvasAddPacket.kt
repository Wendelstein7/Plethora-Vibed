package wendelstein7.plethora.gameplay.modules.glasses.networking

import wendelstein7.plethora.Plethora.ModId
import wendelstein7.plethora.gameplay.modules.glasses.objects.BaseObject
import wendelstein7.plethora.gameplay.modules.glasses.objects.ObjectRegistry
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload

/**
 * Sends a canvas and all its objects to the client.
 *
 * Objects are mutable, and packets aren't encoded immediately (or not at all in single player). As such, [objects] has to
 * be a serialised snapshot, rather than the objects themselves.
 */
class CanvasAddPacket private constructor(
  val canvasId: Int,
  private val objects: ByteArray
) : CustomPacketPayload {
  constructor(canvasId: Int, objects: Collection<BaseObject>) : this(canvasId, ObjectRegistry.serialise(objects))

  fun readObjects(): List<BaseObject> = ObjectRegistry.deserialise(objects)

  override fun type() = TYPE

  companion object {
    @JvmField
    val TYPE = CustomPacketPayload.Type<CanvasAddPacket>(ModId("canvas_add"))

    @JvmField
    val STREAM_CODEC: StreamCodec<FriendlyByteBuf, CanvasAddPacket> = StreamCodec.of(
      { buf, packet ->
        buf.writeInt(packet.canvasId)
        buf.writeByteArray(packet.objects)
      },
      { buf -> CanvasAddPacket(buf.readInt(), buf.readByteArray()) }
    )
  }
}
