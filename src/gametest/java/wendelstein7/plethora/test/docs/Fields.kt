package wendelstein7.plethora.test.docs

/** A field of a table with metadata. */
data class Field(val name: String, val type: String, val description: String)

/** The fields of a table, as described in one of the `metadata` files of `src/docs`. */
class Fields(val name: String, val parent: String?, val fields: List<Field>) {
  companion object {
    private val FIELD = Regex("""- `([\w.]+)` \(([\w\[\]]+)\): (.+)""")
    private val EXTENDS = Regex("""extends (\w+)""")

    fun parse(notes: Notes): List<Fields> = notes.sections.values.map { section ->
      val lines = section.text.lines()
      val fields = lines.filter { it.startsWith("- ") }.map {
        val match = FIELD.matchEntire(it) ?: throw IllegalArgumentException("${notes.file}: Invalid field: $it")
        Field(match.groupValues[1], match.groupValues[2], match.groupValues[3])
      }
      Fields(section.title, lines.firstNotNullOfOrNull { EXTENDS.matchEntire(it)?.groupValues?.get(1) }, fields)
    }

    /** Replace the lists of fields by tables, which are easier to read. */
    fun toMarkdown(text: String, link: (String) -> String): String {
      val out = mutableListOf<String>()
      for (line in text.lines()) {
        val match = FIELD.matchEntire(line)
        val extends = EXTENDS.matchEntire(line)
        if (extends != null) {
          out += "All fields of ${link(extends.groupValues[1])}, as well as:"
        } else if (match == null) {
          out += line
        } else {
          if (out.lastOrNull()?.startsWith("|") != true) out += listOf("| Field | Type | Description |", "| --- | --- | --- |")
          val (name, type, description) = match.destructured
          out += "| `$name` | ${link(type)} | $description |"
        }
      }
      return out.joinToString("\n")
    }
  }
}
