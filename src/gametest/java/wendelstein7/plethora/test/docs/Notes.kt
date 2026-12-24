package wendelstein7.plethora.test.docs

import java.nio.file.Path
import kotlin.io.path.name
import kotlin.io.path.readText

/** A section of a file in `src/docs`. This starts with a list of parameters (or fields), followed by any other text. */
class Section(val title: String, lines: List<String>) {
  val parameters = LinkedHashMap<String, String>()
  val text: String

  init {
    val body = lines.dropWhile { it.isBlank() }.toMutableList()
    while (true) {
      val match = PARAMETER.matchEntire(body.firstOrNull() ?: break) ?: break
      parameters[match.groupValues[1]] = match.groupValues[2]
      body.removeFirst()
    }
    text = body.joinToString("\n").trim()
  }

  companion object {
    private val PARAMETER = Regex("""- `(\w+)`: (.+)""")
  }
}

/**
 * The part of a page which is written by hand. Links in these files lead to the finished pages, and are changed to work from
 * one of those pages.
 */
class Notes(path: Path) {
  val file = path.name
  val intro: String
  val sections: Map<String, Section>

  init {
    var title = ""
    var code = false
    val lines = LinkedHashMap<String, MutableList<String>>()
    for (line in read(path).lines()) {
      if (line.startsWith("```")) code = !code
      if (!code && line.startsWith("## ")) {
        title = line.removePrefix("## ")
        require(title !in lines) { "$file: '$title' appears twice" }
        lines[title] = mutableListOf()
      } else {
        lines.getOrPut(title) { mutableListOf() }.add(line)
      }
    }

    intro = lines.remove("").orEmpty().joinToString("\n").trim()
    sections = lines.mapValues { (title, body) -> Section(title, body) }
  }

  companion object {
    fun read(path: Path) = SourceWarning.remove(path.readText()).replace("../../docs/", "../")
  }
}
