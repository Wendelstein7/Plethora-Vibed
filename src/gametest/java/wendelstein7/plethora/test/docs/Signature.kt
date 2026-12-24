package wendelstein7.plethora.test.docs

/** A parameter of a Lua function. */
data class Parameter(val name: String, val type: String, val optional: Boolean, val repeated: Boolean)

/** One of the ways in which a method can be called. */
data class Signature(val text: String, val parameters: List<Parameter>, val returns: List<String>) {
  /**
   * All combinations of parameters. This is just one, unless there is an optional parameter before a required one. Lua's
   * type annotations have no way to express that.
   */
  fun variants(): List<List<Parameter>> {
    val lastRequired = parameters.indexOfLast { !it.optional }
    if (parameters.take(lastRequired + 1).none { it.optional }) return listOf(parameters)
    return listOf(
      parameters.filterIndexed { i, parameter -> i > lastRequired || !parameter.optional },
      parameters.map { if (parameters.indexOf(it) < lastRequired) it.copy(optional = false) else it }
    )
  }
}

/** The documentation of a method, as described by [wendelstein7.plethora.api.method.IMethod.getDocString]. */
class MethodDoc(val name: String, doc: String) {
  val signatures: List<Signature>
  val description: String

  init {
    val end = doc.indexOf(" -- ")
    require(doc.startsWith("function(") && end >= 0) { "$name: Description does not start with a signature: $doc" }
    description = doc.substring(end + 4)
    require(description.first().isUpperCase() && description.endsWith(".")) { "$name: Not a sentence: $description" }
    signatures = doc.substring(0, end).split(" or ").map(::parse)
  }

  private fun parse(text: String): Signature {
    val match = SIGNATURE.matchEntire(text) ?: throw IllegalArgumentException("$name: Invalid signature $text")
    val (arguments, results) = match.destructured

    val parameters = mutableListOf<Parameter>()
    val current = StringBuilder()
    var depth = 0
    var optional = false
    fun finish() {
      if (current.isEmpty()) return
      val (parameter, repeated, type) = PARAMETER.matchEntire(current)?.destructured
        ?: throw IllegalArgumentException("$name: Invalid parameter '$current' in $text")
      parameters += Parameter(parameter, type, optional, repeated.isNotEmpty())
      current.clear()
    }

    arguments.forEachIndexed { i, char ->
      val isList = char == '[' && arguments.getOrNull(i + 1) == ']' || char == ']' && arguments[i - 1] == '['
      when {
        char == ' ' -> {}
        char == ',' -> finish()
        char == '[' && !isList -> depth++
        char == ']' && !isList -> depth--
        else -> {
          if (current.isEmpty()) optional = depth > 0
          current.append(char)
        }
      }
    }
    finish()
    require(depth == 0) { "$name: Unbalanced brackets in $text" }

    val readable = name + text.removePrefix("function").replace(Regex("(?<=[A-Za-z0-9.)]):"), ": ")
    return Signature(readable, parameters, if (results.isEmpty()) emptyList() else results.split(", "))
  }

  companion object {
    private val SIGNATURE = Regex("""function\((.*?)\)(?::(.+))?""")
    private val PARAMETER = Regex("""(\w+)(\.\.\.)?:([\w|\[\]]+)""")
  }
}
