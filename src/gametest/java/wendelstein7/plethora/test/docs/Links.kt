package wendelstein7.plethora.test.docs

import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.io.path.extension
import kotlin.io.path.isRegularFile
import kotlin.io.path.readText
import kotlin.io.path.relativeTo
import kotlin.io.path.walk

object Markdown {
  private val LINK = Regex("""(]\()([^)\s]+)(\))""")
  private val IMAGE = Regex("""<img [^>]*src="([^"]+)"""")
  private val HEADING = Regex("""#{1,6} (.+)""")
  private val INLINE_CODE = Regex("""`[^`\n]+`""")

  /** All lines, and if they are part of a block of code. */
  private fun lines(text: String): List<Pair<String, Boolean>> {
    var code = false
    return text.lines().map { line ->
      val fence = line.startsWith("```")
      if (fence) code = !code
      line to (code || fence)
    }
  }

  fun links(text: String): List<String> = lines(text).filter { !it.second }.flatMap { (line, _) ->
    // Code can be the text of a link, so only leave out what is in there
    val visible = line.replace(INLINE_CODE, "`code`")
    LINK.findAll(visible).map { it.groupValues[2] } + IMAGE.findAll(visible).map { it.groupValues[1] }
  }

  fun mapLinks(text: String, transform: (String) -> String): String = lines(text).joinToString("\n") { (line, code) ->
    if (code) line else line.replace(LINK) { it.groupValues[1] + transform(it.groupValues[2]) + it.groupValues[3] }
  }

  fun isExternal(link: String) = "://" in link || link.startsWith("mailto:")

  /** Turn a link on a page into one from the root of that page's folder structure. */
  fun resolve(page: String, link: String): String {
    if (isExternal(link)) return link
    val file = link.substringBefore('#')
    val hash = link.substringAfter('#', "")
    val path = if (file.isEmpty()) page else Path.of(page).resolveSibling(file).normalize().toString().replace('\\', '/')
    return if (hash.isEmpty()) path else "$path#$hash"
  }

  /** The names GitHub gives to each heading of a page. */
  fun anchors(text: String): Set<String> {
    val seen = mutableMapOf<String, Int>()
    return lines(text).filter { !it.second }.mapNotNull { HEADING.matchEntire(it.first) }.map { match ->
      val slug = match.groupValues[1].replace(Regex("""\[([^]]+)]\([^)]+\)"""), "$1").trim().lowercase()
        .replace(Regex("""[^\p{L}\p{N}_\- ]"""), "").replace(' ', '-')
      val count = seen.merge(slug, 1, Int::plus)!!
      if (count == 1) slug else "$slug-${count - 1}"
    }.toSet()
  }
}

/** Checks everything which would otherwise only go wrong once somebody reads our documentation on GitHub. */
class Links(private val project: Path) {
  private val docs = project.resolve("docs")
  private val problems = mutableListOf<String>()
  private val used = mutableSetOf<Path>()

  private fun name(file: Path) = file.relativeTo(project).toString().replace('\\', '/')

  /** Find all problems. Pictures are allowed to be missing when [update] is set, as those are taken afterwards. */
  fun check(update: Boolean): List<String> {
    val finished = docs.walk().filter { it.extension in setOf("md", "txt") }.sorted().toList()
    val sources = project.resolve("src/docs").walk().filter { it.extension == "md" }.sorted().toList()

    for (file in (finished + sources).plusElement(project.resolve("README.md"))) links(file, update, file in sources)
    for (file in finished) {
      val text = file.readText()
      val path = file.relativeTo(docs).toString().replace('\\', '/')
      if (file.extension == "md" && path !in Navigation.files) problems += "${name(file)} is not in Navigation.kt"
      WEBSITE.find(text)?.let { problems += "${name(file)} has syntax which GitHub does not know: ${it.value.trim()}" }
      if (SourceWarning.TEXT in text) problems += "${name(file)} still has the warning of its source"
    }

    for (picture in docs.resolve("images").walk().filter { it.isRegularFile() }.sorted()) {
      if (picture !in used) problems += "${name(picture)} is not used"
    }
    return problems
  }

  private fun links(file: Path, update: Boolean, source: Boolean) {
    for (link in Markdown.links(file.readText())) {
      if (Markdown.isExternal(link)) continue
      val path = link.substringBefore('#')
      val hash = link.substringAfter('#', "")
      // A source only has a part of the headings, but these links are also on the finished page
      if (path.isEmpty() && source) continue

      val target = if (path.isEmpty()) file else file.resolveSibling(path).normalize()
      used.add(target)
      if (!target.exists()) {
        if (!update || target.extension != "png") problems += "${name(file)} links to $link, which does not exist"
      } else if (hash.isNotEmpty() && hash !in Markdown.anchors(target.readText())) {
        problems += "${name(file)} links to $link, but there is no such heading"
      }
    }
  }

  companion object {
    /** Left over from a website, and shown as is on GitHub. */
    private val WEBSITE = Regex("""^(:::.*|<<<.*|\{\{.*)$|\A---\n.*""", RegexOption.MULTILINE)
  }
}
