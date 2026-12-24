package wendelstein7.plethora.test.docs

import java.nio.file.Path
import kotlin.io.path.readText

/**
 * Writes our documentation in the formats AI tools can use best:
 * - `llms.txt`, with the most important facts and a list of all pages. See https://llmstxt.org.
 * - `llms-full.txt`, with everything in a single file.
 */
class AiFiles(private val docs: Path, private val facts: String) {
  fun generate(): Map<String, String> = mapOf("llms.txt" to index(), "llms-full.txt" to everything())

  private fun index() = buildString {
    appendLine("${facts.trim()}\n")
    for (group in Navigation.groups) {
      appendLine("## ${group.title}\n")
      for (page in group.pages) appendLine("- [${page.title}](${page.path}): ${page.description}")
      appendLine()
    }
    appendLine("## Optional\n")
    appendLine("- [Everything in one file](llms-full.txt): All pages above, and the code of all examples.")
    appendLine("- [Lua type definitions](plethora.lua): All methods and fields, for the Lua language server.")
  }

  private fun everything() = (listOf(facts.trim()) + Navigation.pages.map(::page)).joinToString("\n\n---\n\n") + "\n"

  /** A page as text only, with links which work from the `docs` folder. */
  private fun page(page: DocPage): String {
    val text = Navigation.unwrap(docs.resolve(page.path).readText())
      .replace(PICTURE, "")
      .replace(ICON, "")
      .replace(PROGRAM) { "${it.value}\n\n```lua\n${docs.resolve("examples/${it.groupValues[1]}").readText().trim()}\n```" }
    return "<!-- ${page.path} -->\n\n" + Markdown.mapLinks(text) { link -> Markdown.resolve(page.path, link) }
      .replace(Regex("\n{3,}"), "\n\n").trim()
  }

  companion object {
    /** A line with only a picture. */
    private val PICTURE = Regex("""^(!\[.*|<img [^>]*>)\n""", RegexOption.MULTILINE)
    private val ICON = Regex("""<img [^>]*> ?""")

    /** The page with examples only links to them, as these are rather long. */
    private val PROGRAM = Regex("""^- \*\*Program:\*\* \[`(\w+\.lua)`]\(\w+\.lua\)$""", RegexOption.MULTILINE)
  }
}
