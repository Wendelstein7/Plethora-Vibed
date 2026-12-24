package wendelstein7.plethora.util.ext

import io.netty.handler.codec.DecoderException
import net.minecraft.network.FriendlyByteBuf

/** Write a collection, prefixed by its size. */
inline fun <T> FriendlyByteBuf.writeList(values: Collection<T>, write: (T) -> Unit) {
  writeVarInt(values.size)
  values.forEach(write)
}

/** Read a collection written by [writeList], which may have at most [max] elements. */
inline fun <T> FriendlyByteBuf.readList(max: Int = Int.MAX_VALUE, read: () -> T): MutableList<T> {
  val size = readVarInt()
  if (size !in 0..max) throw DecoderException("$size elements exceeded max size of: $max")

  // Don't trust the size, as there may not be that many elements.
  val out = ArrayList<T>(size.coerceAtMost(128))
  repeat(size) { out.add(read()) }
  return out
}
