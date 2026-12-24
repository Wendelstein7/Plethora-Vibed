package wendelstein7.plethora.gameplay.modules.keyboard

import net.minecraft.network.FriendlyByteBuf

data class KeyPressEvent(
  val key: Int,
  val repeat: Boolean
) {
  fun toBytes(buf: FriendlyByteBuf) {
    buf.writeVarInt(key)
    buf.writeBoolean(repeat)
  }

  companion object {
    fun fromBytes(buf: FriendlyByteBuf) = KeyPressEvent(
      key = buf.readVarInt(),
      repeat = buf.readBoolean()
    )
  }
}

data class CharEvent(val char: Char) {
  fun toBytes(buf: FriendlyByteBuf) {
    buf.writeChar(char.code)
  }

  companion object {
    fun fromBytes(buf: FriendlyByteBuf) =
      CharEvent(char = buf.readChar())
  }
}
