package io.sc3.plethora.test.docs

import dan200.computercraft.api.lua.LuaFunction
import dan200.computercraft.api.turtle.ITurtleAccess
import io.sc3.plethora.api.method.IMethod
import io.sc3.plethora.api.method.LuaDoc
import io.sc3.plethora.core.MethodRegistry
import io.sc3.plethora.gameplay.modules.glasses.objects.ObjectGroup
import io.sc3.plethora.gameplay.modules.glasses.objects.object2d.*
import io.sc3.plethora.gameplay.modules.glasses.objects.object3d.*
import io.sc3.plethora.gameplay.redstone.RedstoneIntegratorPeripheral
import io.sc3.plethora.gameplay.registry.PlethoraModules
import io.sc3.plethora.integration.vanilla.peripherals.BrewingStandGenericPeripheral
import io.sc3.plethora.integration.vanilla.peripherals.FurnaceGenericPeripheral
import io.sc3.plethora.integration.vanilla.peripherals.SignGenericPeripheral
import io.sc3.plethora.util.RangedInventoryWrapper
import net.minecraft.resources.Identifier
import java.nio.file.Path
import kotlin.io.path.readText

private typealias Methods = Map<String, MethodDoc>

/**
 * Generates the reference pages and Lua type definitions in our documentation.
 *
 * The methods and their descriptions come from the code, and are combined with the explanations in `docs/notes`. The
 * latter also decide on the order of a page. It is an error if a method or parameter is not explained.
 */
class Reference(private val docs: Path) {
  private val registered = MethodRegistry.instance.all

  /** A page, on which each method has a section with [methods] its title. */
  private class Page(
    val file: String, val title: String, val description: String,
    val methods: Methods, val objects: Map<String, Methods> = emptyMap(), val shared: String? = null
  )

  // region Finding methods

  private fun describe(method: IMethod<*>) = MethodDoc(method.name, method.docString)

  private fun module(module: Identifier, filter: (IMethod<*>) -> Boolean = { true }): Methods = registered
    .map { it.method }.filter { module in it.modules && filter(it) }.associate { it.name to describe(it) }

  /** The methods of an object, apart from those which every object has. */
  private fun target(type: Class<*>): Methods = registered
    .filter { it.target.isAssignableFrom(type) && it.target != Any::class.java }.map { it.method }
    .associate { it.name to describe(it) }

  /** The methods of a peripheral which uses CC's annotations. */
  private fun annotated(type: Class<*>): Methods = type.declaredMethods
    .filter { it.isAnnotationPresent(LuaFunction::class.java) }.sortedBy { it.name }.associate {
      val doc = it.getAnnotation(LuaDoc::class.java)
        ?: throw IllegalArgumentException("${type.simpleName}.${it.name} has no description")
      it.name to MethodDoc(it.name, doc.value)
    }

  private val general = registered.filter { it.method.modules.isEmpty() && it.regName in GENERAL }
    .associate { it.method.name to describe(it.method) }
  private val scanner = module(PlethoraModules.SCANNER_M)
  private val sensor = module(PlethoraModules.SENSOR_M) { PlethoraModules.INTROSPECTION_M !in it.modules }
  private val introspection = module(PlethoraModules.INTROSPECTION_M)
  private val laser = module(PlethoraModules.LASER_M)
  private val kineticPlayer = module(PlethoraModules.KINETIC_M) { it.subTarget != ITurtleAccess::class.java }
  private val kineticTurtle = module(PlethoraModules.KINETIC_M) { it.subTarget == ITurtleAccess::class.java }
  private val glasses = module(PlethoraModules.GLASSES_M)
  private val inventory = target(RangedInventoryWrapper::class.java)

  private val canvas2d = target(ObjectGroup.Frame2d::class.java)
  private val objects2d = mapOf(
    "Canvas2d" to canvas2d,
    "Group2d" to target(ObjectGroup2d::class.java),
    "Rectangle2d" to target(Rectangle2d::class.java),
    "Line2d" to target(Line2d::class.java),
    "Lines2d" to target(LineLoop2d::class.java),
    "Dot2d" to target(Dot2d::class.java),
    "Triangle2d" to target(Triangle2d::class.java),
    "Polygon2d" to target(Polygon2d::class.java),
    "Text2d" to target(Text2d::class.java),
    "Item2d" to target(Item2d::class.java),
  )
  private val objects3d = mapOf(
    "Canvas3d" to target(ObjectGroup.Origin3d::class.java),
    "Origin3d" to target(ObjectRoot3d::class.java),
    "Box3d" to target(Box3d::class.java),
    "Item3d" to target(Item3d::class.java),
    "Frame3d" to target(ObjectFrame3d::class.java).filterKeys { it !in canvas2d },
  )
  private val integrator = annotated(RedstoneIntegratorPeripheral::class.java)
  private val blocks = mapOf(
    "Furnace" to annotated(FurnaceGenericPeripheral::class.java),
    "BrewingStand" to annotated(BrewingStandGenericPeripheral::class.java),
    "Sign" to annotated(SignGenericPeripheral::class.java),
  )

  // endregion

  private val pages = listOf(
    Page("modules", "Methods of all modules", "Methods to find out which modules and methods are available.", general),
    Page("scanner", "Block scanner", "Find and inspect the blocks around you.", scanner),
    Page("sensor", "Entity sensor", "Find and inspect players, mobs and items.", sensor),
    Page(
      "introspection", "Introspection module", "Read and change the inventory of a player.", introspection,
      mapOf("Inventory" to inventory)
    ),
    Page("laser", "Frickin' laser beam", "Fire lasers at entities and blocks.", laser),
    Page("kinetic", "Kinetic augment", "Move, attack and use items, as a player or turtle.", kineticPlayer),
    Page("glasses", "Overlay glasses", "Draw on your screen and in the world.", glasses),
    Page("canvas-2d", "2D canvas", "All objects you can draw on your screen.", emptyMap(), objects2d, "shared-2d"),
    Page("canvas-3d", "3D canvas", "All objects you can draw in the world.", emptyMap(), objects3d, "shared-3d"),
    Page("redstone-integrator", "Redstone integrator", "Read and give redstone signals on all sides.", integrator),
    Page("blocks", "Furnaces, brewing stands and signs", "Extra methods for some of Minecraft's blocks.", emptyMap(), blocks),
  )
  private val metadata = listOf(
    Triple("metadata-entities", "Entity metadata", "Everything you can find out about players, mobs and items."),
    Triple("metadata-blocks", "Block metadata", "Everything you can find out about blocks."),
    Triple("metadata-items", "Item details", "Everything you can find out about items."),
  )

  private val notes = (pages.map { it.file } + pages.mapNotNull { it.shared } + metadata.map { it.first })
    .associateWith { Notes(docs.resolve("notes/$it.md")) }
  private val parameters = Notes(docs.resolve("notes/parameters.md")).sections
  val fields = metadata.flatMap { Fields.parse(notes.getValue(it.first)) }

  /** The page on which each object is described. */
  private val objectPages = pages.flatMap { page -> page.objects.keys.map { it to page.file } }.toMap() +
    metadata.flatMap { (file, _, _) -> Fields.parse(notes.getValue(file)).map { it.name to file } }

  /** Explains a parameter, using the notes of its method if possible. */
  private fun explain(file: String, section: Section, parameter: String) =
    section.parameters[parameter] ?: parameters[file]?.parameters?.get(parameter)
      ?: parameters.getValue("Everywhere").parameters[parameter]
      ?: throw IllegalArgumentException("Parameter $parameter of ${section.title} in $file.md is not explained")

  // region Markdown

  private fun link(type: String): String {
    val name = type.removeSuffix("[]")
    val page = objectPages[name] ?: return if (type == "Item") "[`Item`](../reference/metadata-items.md)" else "`$type`"
    return "[`$type`](../reference/$page.md#${name.lowercase()})"
  }

  private fun StringBuilder.method(file: String, method: MethodDoc, section: Section) {
    appendLine("```lua")
    method.signatures.forEach { appendLine(it.text) }
    appendLine("```\n")
    appendLine("${method.description}\n")

    val parameters = method.signatures.flatMap { it.parameters }.distinctBy { it.name }
    val unknown = section.parameters.keys - parameters.map { it.name }.toSet()
    // Methods of turtles have less parameters, but are explained along with those of players
    require(unknown.isEmpty()) { "${section.title} has no parameters $unknown" }
    if (parameters.isNotEmpty()) {
      appendLine("**Parameters**\n")
      for (parameter in parameters) {
        val extra = (if (parameter.repeated) ", repeated" else "") + (if (parameter.optional) ", optional" else "")
        appendLine("- `${parameter.name}` (${link(parameter.type)}$extra): ${explain(file, section, parameter.name)}")
      }
      appendLine()
    }

    method.signatures.first().returns.takeIf { it.isNotEmpty() }?.let { returns ->
      appendLine("**Returns** ${returns.joinToString(", ") { type -> type.split("|").joinToString(" or ", transform = ::link) }}\n")
    }
    if (section.text.isNotEmpty()) appendLine("${section.text}\n")
  }

  private fun page(page: Page): String {
    val notes = notes.getValue(page.file)
    val shared = page.shared?.let(this.notes::getValue)
    val missing = page.methods.keys - notes.sections.keys
    require(missing.isEmpty()) { "${notes.file} does not explain $missing" }

    return buildString {
      header(page.title, page.description)
      appendLine("${notes.intro}\n")

      for ((title, section) in notes.sections) {
        val type = title.substringBefore('.')
        val method = page.methods[title] ?: page.objects[type]?.get(title.substringAfter('.', ""))
        require(method != null || title in page.objects || title in OTHER_SECTIONS) { "${notes.file}: Unknown section $title" }

        appendLine(if ('.' in title) "### $title\n" else "## $title\n")
        if (method != null) {
          method(page.file, method, section)
          continue
        }

        if (section.text.isNotEmpty()) appendLine("${section.text}\n")
        page.objects[title]?.let { methods -> objectMethods(notes, shared, title, methods) }
      }

      if (shared != null) {
        appendLine("## Methods of several objects\n")
        appendLine("Each object above lists which of these it has.\n")
        for ((title, section) in shared.sections) {
          val method = page.objects.values.firstNotNullOfOrNull { it[title] }
            ?: throw IllegalArgumentException("${shared.file}: Unknown method $title")
          appendLine("### $title\n")
          method(page.file, method, section)
        }
      }
    }.finish()
  }

  /** Lists all methods of an object, and where to find them. */
  private fun StringBuilder.objectMethods(notes: Notes, shared: Notes?, name: String, methods: Methods) {
    val links = methods.keys.filter { it !in ALIASES }.sorted().map { method ->
      val anchor = when {
        "$name.$method" in notes.sections -> "$name$method".lowercase()
        // Groups can do the same as a canvas
        name == "Group2d" && "Canvas2d.$method" in notes.sections -> "canvas2d${method.lowercase()}"
        shared != null && method in shared.sections -> method.lowercase()
        else -> throw IllegalArgumentException("${notes.file} does not explain $name.$method")
      }
      "[`$method`](#$anchor)"
    }
    appendLine("Methods: ${links.joinToString(", ")}\n")
  }

  private fun metadata(file: String, title: String, description: String): String {
    val notes = notes.getValue(file)
    return buildString {
      header(title, description)
      appendLine("${notes.intro}\n")
      for ((name, section) in notes.sections) {
        appendLine("## $name\n")
        appendLine("${Fields.toMarkdown(section.text, ::link)}\n")
      }
      EXAMPLES[file]?.let { examples ->
        appendLine("## Examples\n")
        for ((example, text) in examples) {
          appendLine("$text\n\n```lua\n${docs.resolve("notes/recorded/$example.lua").readText().trim()}\n```\n")
        }
      }
    }.finish()
  }

  private fun StringBuilder.header(title: String, description: String) {
    appendLine("---\ntitle: $title\ndescription: $description\n---\n")
    appendLine("<!-- Generated from the code and docs/notes. Run ./gradlew generateDocs after changing either. -->\n")
    appendLine("# $title\n")
  }

  private fun String.finish() = trim().replace(Regex("\n{3,}"), "\n\n") + "\n"

  // endregion

  // region Lua types

  private fun type(type: String): String = type.split("|").joinToString("|") {
    when (val name = it.removeSuffix("[]")) {
      "Item" -> it.replace("Item", "plethora.Item")
      in objectPages -> it.replace(name, "plethora.$name")
      else -> it
    }
  }

  private fun String.plain() = replace(Regex("""\[([^]]+)]\([^)]+\)"""), "$1").replace("\n", " ")

  private fun StringBuilder.luaClass(name: String, parents: List<String>, description: String, methods: Methods, file: String) {
    val notes = notes.getValue(file)
    val shared = pages.first { it.file == file }.shared?.let(this@Reference.notes::getValue)

    appendLine("--- $description")
    appendLine("---@class plethora.$name${if (parents.isEmpty()) "" else parents.joinToString(", ", ": ") { "plethora.$it" }}")
    appendLine("local $name = {}\n")
    for ((method, doc) in methods.toSortedMap()) {
      val section = notes.sections["$name.$method"] ?: notes.sections[method]
        ?: notes.sections["Canvas2d.$method"] ?: notes.sections[method.replace("Analogue", "Analog")] ?: shared?.sections?.get(method) ?: Section(method, emptyList())
      val variants = doc.signatures.flatMap { signature -> signature.variants().map { signature to it } }
      appendLine("--- ${doc.description.plain()}")
      for ((signature, parameters) in variants.drop(1)) {
        val arguments = parameters.joinToString(", ") { "${it.name}${if (it.optional) "?" else ""}: ${type(it.type)}" }
        val returns = signature.returns.joinToString(", ", transform = ::type)
        appendLine("---@overload fun($arguments)${if (returns.isEmpty()) "" else ": $returns"}")
      }

      val (signature, parameters) = variants.first()
      for (parameter in parameters) {
        val label = if (parameter.repeated) "..." else parameter.name + if (parameter.optional) "?" else ""
        val text = explain(file, section, parameter.name)
        val allowed = if (parameter.repeated && signature.parameters.size > 1) "|number" else ""
        appendLine("---@param $label ${type(parameter.type)}$allowed ${text.plain()}".trimEnd())
        if (parameter.repeated) break // Anything after this can't be expressed
      }
      signature.returns.forEach { appendLine("---@return ${type(it)}") }

      val names = parameters.takeWhile { !it.repeated }.map { it.name } + if (parameters.any { it.repeated }) listOf("...") else emptyList()
      appendLine("function $name.$method(${names.joinToString(", ")}) end\n")
    }
  }

  private fun StringBuilder.luaFields(fields: Fields) {
    val nested = fields.fields.filter { '.' in it.name }.groupBy { it.name.substringBefore('.') }
    for ((name, children) in nested) {
      appendLine("---@class plethora.${fields.name}.$name")
      children.forEach { appendLine("---@field ${it.name.substringAfter('.')}? ${type(it.type)} ${it.description.plain()}") }
      appendLine()
    }
    appendLine("---@class plethora.${fields.name}${fields.parent?.let { ": plethora.$it" }.orEmpty()}")
    val always = if (fields.name in listOf("ScannedBlock", "ScannedEntity")) "" else "?"
    fields.fields.filter { '.' !in it.name }
      .forEach { appendLine("---@field ${it.name}$always ${type(it.type)} ${it.description.plain()}") }
    nested.keys.forEach { appendLine("---@field $it? plethora.${fields.name}.$it") }
    appendLine()
  }

  private fun types() = buildString {
    appendLine(TYPES_HEADER)
    luaClass("Modules", emptyList(), "Anything which has modules.", general, "modules")
    luaClass("Scanner", listOf("Modules"), "A block scanner.", scanner, "scanner")
    luaClass("Sensor", listOf("Modules"), "An entity sensor.", sensor, "sensor")
    luaClass("Introspection", listOf("Modules"), "An introspection module.", introspection, "introspection")
    luaClass("Laser", listOf("Modules"), "A frickin' laser beam.", laser, "laser")
    luaClass("Kinetic", listOf("Modules"), "A kinetic augment in a neural interface.", kineticPlayer, "kinetic")
    luaClass("TurtleKinetic", listOf("Modules"), "A kinetic augment in a turtle.", kineticTurtle, "kinetic")
    luaClass("Glasses", listOf("Modules"), "Overlay glasses.", glasses, "glasses")

    appendLine("--- All modules of a neural interface. Only the methods of the modules in it are available.")
    appendLine("---@class plethora.NeuralInterface: plethora.Scanner, plethora.Sensor, plethora.Introspection, plethora.Laser, plethora.Kinetic, plethora.Glasses\n")
    appendLine("--- All modules of a manipulator. Only the methods of the modules in it are available.")
    appendLine("---@class plethora.Manipulator: plethora.Scanner, plethora.Sensor, plethora.Introspection, plethora.Laser\n")

    luaClass("Inventory", emptyList(), "The inventory of a player.", inventory, "introspection")
    for ((name, methods) in objects2d) {
      luaClass(name, emptyList(), "Part of a 2D canvas.", methods, "canvas-2d")
    }
    for ((name, methods) in objects3d) {
      luaClass(name, if (name == "Frame3d") listOf("Canvas2d") else emptyList(), "Part of a 3D canvas.", methods, "canvas-3d")
    }

    val analogue = integrator.filterKeys { "Analog" in it }.map { (name, method) -> name.replace("Analog", "Analogue") to method }
    luaClass("RedstoneIntegrator", emptyList(), "A redstone integrator.", integrator + analogue, "redstone-integrator")
    for ((name, methods) in blocks) luaClass(name, emptyList(), "Methods Plethora adds to a block.", methods, "blocks")

    appendLine("--- An item which is part of something else, such as the equipment of an entity.")
    appendLine("---@class plethora.Item\nlocal Item = {}\n")
    appendLine("--- Get the details of this item.\n---@return plethora.ItemDetails\nfunction Item.getMetadata() end\n")
    fields.forEach { luaFields(it) }
  }.finish()

  // endregion

  /** The name of each method, for all objects and modules. */
  val methodNames: Set<String> = pages.flatMap { page -> page.methods.keys + page.objects.values.flatMap { it.keys } }
    .flatMap { listOf(it, it.replace("Analog", "Analogue")) }.toSet() + kineticTurtle.keys

  /** All generated files, relative to the docs folder. */
  fun generate(): Map<String, String> = buildMap {
    for (page in pages) put("reference/${page.file}.md", page(page))
    for ((file, title, description) in metadata) put("reference/$file.md", metadata(file, title, description))
    put("public/plethora.lua", types())
  }

  companion object {
    private val GENERAL = setOf("listModules", "hasModule", "filterModules", "getDocs", "getMetadata")

    /** Both spellings are described at once. */
    private val ALIASES = setOf("getColor", "setColor")

    private val OTHER_SECTIONS = setOf("Events")

    /** Real output, which is recorded by [DocsTests]. */
    private val EXAMPLES = mapOf(
      "metadata-entities" to listOf(
        "player" to "A player, from `getMetaOwner`:",
        "sheep" to "A sheep, from `getMetaByID`:",
        "sensed" to "The same sheep, from `sense`:",
      ),
      "metadata-blocks" to listOf(
        "furnace" to "A furnace, from `getBlockMeta`:",
        "sign" to "A sign, from `getBlockMeta`:",
        "scanned" to "The same furnace, from `scan`:",
      ),
      "metadata-items" to listOf(
        "sword" to "A sword with an enchantment:",
        "potion" to "A potion:",
      ),
    )

    private val TYPES_HEADER = """
      ---@meta
      -- Type definitions for Plethora, for use with the Lua language server (such as in Visual Studio Code).
      --
      -- Tell your editor what a peripheral is, and it knows the rest:
      --   local ni = peripheral.wrap("back") --[[@as plethora.NeuralInterface]]
      --
      -- Generated from the code. Run ./gradlew generateDocs after changing a method.

    """.trimIndent()
  }
}
