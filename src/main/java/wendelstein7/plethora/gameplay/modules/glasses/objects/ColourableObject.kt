package wendelstein7.plethora.gameplay.modules.glasses.objects

import net.minecraft.network.FriendlyByteBuf
import wendelstein7.plethora.util.DirtyingProperty

abstract class ColourableObject(id: Int, parent: Int, type: Byte) : BaseObject(id, parent, type), Colourable {
  override var colour by DirtyingProperty(DEFAULT_COLOUR.toInt())

  val red: Int
    get() = colour shr 24 and 0xFF
  val green: Int
    get() = colour shr 16 and 0xFF
  val blue: Int
    get() = colour shr 8 and 0xFF
  val alpha: Int
    get() = colour and 0xFF

  override fun writeInitial(buf: FriendlyByteBuf) {
    buf.writeInt(colour)
  }

  override fun readInitial(buf: FriendlyByteBuf) {
    colour = buf.readInt()
  }
}
