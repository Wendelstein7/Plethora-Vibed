package wendelstein7.plethora.gameplay.modules.glasses.objects.object2d

import wendelstein7.plethora.gameplay.modules.glasses.objects.ColourableObject
import wendelstein7.plethora.gameplay.modules.glasses.objects.ObjectRegistry.TEXT_2D
import wendelstein7.plethora.gameplay.modules.glasses.objects.Scalable
import wendelstein7.plethora.gameplay.modules.glasses.objects.TextObject
import wendelstein7.plethora.util.ByteBufUtils
import wendelstein7.plethora.util.DirtyingProperty
import wendelstein7.plethora.util.Vec2d
import net.minecraft.network.FriendlyByteBuf

class Text2d(
  id: Int,
  parent: Int
) : ColourableObject(id, parent, TEXT_2D), Positionable2d, Scalable, TextObject {
  override var position by DirtyingProperty(Vec2d.ZERO!!)
  override var scale by DirtyingProperty(1f)

  override var lineHeight: Short by DirtyingProperty(9)
  override var dropShadow by DirtyingProperty(false)
  override var text by DirtyingProperty("") { _, new, _ -> lines = splitText(new) }

  override val weight get() = weightOf(text.length)

  /** The lines of the text, each split by tabs. */
  var lines = EMPTY_LINES
    private set

  override fun writeInitial(buf: FriendlyByteBuf) {
    super.writeInitial(buf)
    ByteBufUtils.writeVec2d(buf, position)
    buf.writeFloat(scale)
    buf.writeBoolean(dropShadow)
    buf.writeShort(lineHeight.toInt())
    buf.writeUtf(text.take(MAX_LENGTH))
  }

  override fun readInitial(buf: FriendlyByteBuf) {
    super.readInitial(buf)
    position = ByteBufUtils.readVec2d(buf)
    scale = buf.readFloat()
    dropShadow = buf.readBoolean()
    lineHeight = buf.readShort()
    text = buf.readUtf()
    lines = splitText(text)
  }


  companion object {
    /**
     * We use a two-dimensional string array to indicate where tabs are.
     * For example, `"Hello\tworld\nFoo\tBar"` would become
     * `{{"Hello", "world"}, {"Foo", "Bar"}}`.
     *
     * This is used in the rendering to simulate tabs.
     */
    private val EMPTY_LINES: List<List<String>> = emptyList()

    /**
     * A tab is 4 spaces and one space is 4 pixels wide -> 1 tab is 4*4 (16) pixels wide.
     * Used during rendering
     */
    const val TAB_WIDTH = 16

    private val SPLIT_PATTERN = Regex("\r\n|\n|\r")
    private val TAB_PATTERN = Regex("\t")

    const val MAX_LENGTH = 512

    private fun splitText(text: String): List<List<String>> {
      val lines = SPLIT_PATTERN.split(text)

      val splitLines: MutableList<MutableList<String>> = MutableList(lines.size) { mutableListOf() }
      val format = StringBuilder()
      for ((i, line) in lines.withIndex()) {
        val tabs = line.split(TAB_PATTERN).toMutableList()
        splitLines[i] = tabs

        for ((j, tab) in tabs.withIndex()) {
          format.append(tab)
          appendFormat(format, format.toString().also { tabs[j] = it })
        }
      }

      return splitLines
    }

    private fun appendFormat(builder: StringBuilder, text: String) {
      builder.setLength(0)

      val l = text.length
      var i = -1

      while (text.indexOf('\u00a7', i + 1).also { i = it } != -1) {
        if (i < l - 1) {
          val c0 = text[i + 1]

          if (isFormatColor(c0)) {
            builder.setLength(0)
            builder.append('\u00a7').append(c0)
          } else if (isFormatSpecial(c0)) {
            builder.append('\u00a7').append(c0)
          }
        }
      }
    }

    private fun isFormatColor(colorChar: Char) =
      (colorChar in '0'..'9' || colorChar >= 'a') && colorChar <= 'f' || colorChar in 'A'..'F'

    /**
     * Checks if the char code is O-K...lLrRk-o... used to set special formatting.
     */
    private fun isFormatSpecial(formatChar: Char) =
      (formatChar in 'k'..'o' || formatChar >= 'K') && formatChar <= 'O' || formatChar == 'r' || formatChar == 'R'
  }
}
