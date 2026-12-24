package wendelstein7.plethora.test.docs

/**
 * Warns those who find a file of `src/docs` by searching that this is only a part of the documentation, and brings them to
 * the finished page.
 */
object SourceWarning {
  const val TEXT = "This is only a source file, and is not complete."

  private val MARKDOWN = Regex("""\A> \[!WARNING]\n> ${Regex.escape(TEXT)}.*\n+""")
  private val LUA = Regex("""\A-- ${Regex.escape(TEXT)}.*\n+""")

  fun remove(text: String) = text.replace(MARKDOWN, "").replace(LUA, "")

  /** Add a warning with a link to a [page], which is a path in the `docs` folder. */
  fun add(file: String, text: String, page: String): String {
    if (file.endsWith(".lua")) return "-- $TEXT Read the finished page instead: docs/$page\n${remove(text)}"
    val title = when (page) {
      "README.md" -> "Plethora: Vibed documentation"
      "llms.txt" -> page
      else -> Navigation.page(page).title
    }
    return "> [!WARNING]\n> $TEXT Read the finished page instead: [$title](../../docs/$page).\n\n${remove(text)}"
  }
}
