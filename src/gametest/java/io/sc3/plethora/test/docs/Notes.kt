package io.sc3.plethora.test.docs

import java.nio.file.Path
import kotlin.io.path.name
import kotlin.io.path.readText

/** A section of a file in `docs/notes`. This starts with a list of parameters (or fields), followed by any other text. */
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

class Notes(path: Path) {
  val file = path.name
  val intro: String
  val sections: Map<String, Section>

  init {
    var title = ""
    var code = false
    val lines = LinkedHashMap<String, MutableList<String>>()
    for (line in path.readText().lines()) {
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
}
