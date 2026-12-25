package wendelstein7.plethora.test.docs

import dan200.computercraft.api.lua.LuaFunction
import dan200.computercraft.api.turtle.ITurtleAccess
import wendelstein7.plethora.api.method.IMethod
import wendelstein7.plethora.api.method.LuaDoc
import wendelstein7.plethora.core.MethodRegistry
import wendelstein7.plethora.gameplay.modules.glasses.objects.ObjectGroup
import wendelstein7.plethora.gameplay.modules.glasses.objects.object2d.*
import wendelstein7.plethora.gameplay.modules.glasses.objects.object3d.*
import wendelstein7.plethora.gameplay.redstone.RedstoneIntegratorPeripheral
import wendelstein7.plethora.gameplay.registry.PlethoraModules
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import wendelstein7.plethora.integration.vanilla.VanillaModules
import wendelstein7.plethora.integration.vanilla.peripherals.BrewingStandGenericPeripheral
import wendelstein7.plethora.integration.vanilla.peripherals.FurnaceGenericPeripheral
import wendelstein7.plethora.integration.vanilla.peripherals.SignGenericPeripheral
import wendelstein7.plethora.util.RangedInventoryWrapper
import net.minecraft.resources.Identifier
import net.minecraft.world.item.Item
import java.nio.file.Path
import kotlin.io.path.readText

private typealias Methods = Map<String, MethodDoc>

/**
 * Generates the reference pages and Lua type definitions in our documentation.
 *
 * The methods and their descriptions come from the code, and are combined with the explanations in `src/docs`. The
 * latter also decide on the order of a page. It is an error if a method or parameter is not explained.
 */
class Reference(private val docs: Path, private val sources: Path) {
  private val registered = MethodRegistry.instance.all

  /** The contents of a [page], on which each method has a section with [methods] its title. */
  private class Page(
    path: String, val methods: Methods = emptyMap(), val objects: Map<String, Methods> = emptyMap(), val shared: String? = null,
  ) {
    val page = Navigation.page(path)
    val path get() = page.path
    val file get() = page.file

    /** The item this page is about, if any. */
    val item: Item? = page.item
  }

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
  private val clock = module(VanillaModules.CLOCK)
  private val daylightSensor = module(VanillaModules.DAYLIGHT_DETECTOR)
  private val noteBlock = module(VanillaModules.NOTE_BLOCK)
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
    Page("items/scanner.md", scanner),
    Page("items/sensor.md", sensor),
    Page("items/introspection.md", introspection, mapOf("Inventory" to inventory)),
    Page("items/laser.md", laser),
    Page("items/kinetic.md", kineticPlayer),
    Page("items/glasses.md", glasses),
    Page("items/keyboard.md"),
    Page("items/clock.md", clock),
    Page("items/daylight-detector.md", daylightSensor),
    Page("items/note-block.md", noteBlock),
    Page("items/neural-interface.md"),
    Page("items/neural-connector.md"),
    Page("items/manipulator-mark-1.md"),
    Page("items/manipulator-mark-2.md"),
    Page("items/redstone-integrator.md", integrator),
    Page("reference/modules.md", general),
    Page("reference/canvas-2d.md", emptyMap(), objects2d, "shared-2d"),
    Page("reference/canvas-3d.md", emptyMap(), objects3d, "shared-3d"),
    Page("reference/blocks.md", emptyMap(), blocks),
  )
  private val metadata = EXAMPLES.keys.toList()

  private val notes = (pages.map { it.file } + pages.mapNotNull { it.shared } + metadata)
    .associateWith { Notes(sources.resolve("$it.md")) }
  private val parameters = Notes(sources.resolve("parameters.md")).sections
  val fields = metadata.flatMap { Fields.parse(notes.getValue(it)) }

  /** The page on which each object is described. */
  private val objectPages = pages.flatMap { page -> page.objects.keys.map { it to page.path } }.toMap() +
    metadata.flatMap { file -> Fields.parse(notes.getValue(file)).map { it.name to "reference/$file.md" } }

  /** Explains a parameter, using the notes of its method if possible. */
  private fun explain(file: String, section: Section, parameter: String) =
    section.parameters[parameter] ?: parameters[file]?.parameters?.get(parameter)
      ?: parameters.getValue("Everywhere").parameters[parameter]
      ?: throw IllegalArgumentException("Parameter $parameter of ${section.title} in $file.md is not explained")

  // region Markdown

  private fun link(type: String): String {
    val name = type.removeSuffix("[]")
    val page = objectPages[name] ?: return if (type == "Item") "[`Item`](../reference/metadata-items.md)" else "`$type`"
    return "[`$type`](../$page#${name.lowercase()})"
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

  private fun page(page: Page, items: ItemPages? = null): String {
    val notes = notes.getValue(page.file)
    val shared = page.shared?.let(this.notes::getValue)
    val missing = page.methods.keys + (if (page.item != null) ITEM_SECTIONS else emptySet()) - notes.sections.keys
    require(missing.isEmpty()) { "${notes.file} does not explain $missing" }

    return finish(page.page, page.file) {
      appendLine("${notes.intro}\n")

      for ((title, section) in notes.sections) {
        val type = title.substringBefore('.')
        val method = page.methods[title] ?: page.objects[type]?.get(title.substringAfter('.', ""))
        val other = title in OTHER_SECTIONS || page.item != null && title in ITEM_SECTIONS
        require(method != null || title in page.objects || other) { "${notes.file}: Unknown section $title" }

        // The methods of an item are only a part of its page
        appendLine(if ('.' in title || method != null && page.item != null) "### $title\n" else "## $title\n")
        if (method != null) {
          method(page.file, method, section)
          continue
        }

        if (page.item != null) items?.section(this, page.item, title)
        if (section.text.isNotEmpty()) appendLine("${includePrograms(section.text)}\n")
        page.objects[title]?.let { methods -> objectMethods(notes, shared, title, methods) }
      }

      if (shared != null) {
        appendLine("## Methods of several objects\n")
        appendLine("The section of each object shows which of these methods it has.\n")
        for ((title, section) in shared.sections) {
          val method = page.objects.values.firstNotNullOfOrNull { it[title] }
            ?: throw IllegalArgumentException("${shared.file}: Unknown method $title")
          appendLine("### $title\n")
          method(page.file, method, section)
        }
      }
    }
  }

  /** Replace a line with only a link to a program by its code, so it can be read on the page itself. */
  private fun includePrograms(text: String) = PROGRAM.replace(text) { match ->
    val file = match.groupValues[1]
    val code = docs.resolve(file).readText().trim()
    "```lua\n$code\n```\n\n[Open this program as a file](../$file)"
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

  private fun metadata(file: String): String {
    val notes = notes.getValue(file)
    return finish(Navigation.page("reference/$file.md"), file) {
      appendLine("${notes.intro}\n")
      for ((name, section) in notes.sections) {
        appendLine("## $name\n")
        appendLine("${Fields.toMarkdown(section.text, ::link)}\n")
      }
      EXAMPLES[file]?.let { examples ->
        appendLine("## Examples\n")
        for ((example, text) in examples) {
          appendLine("$text\n\n```lua\n${SourceWarning.remove(sources.resolve("recorded/$example.lua").readText()).trim()}\n```\n")
        }
      }
    }
  }

  /** Write a page with its title, a picture if it has one, and the way to other pages. */
  private fun finish(page: DocPage, source: String, contents: StringBuilder.() -> Unit): String {
    val body = buildString {
      appendLine("# ${page.title}\n")
      if (page.item != null) appendLine("${ItemPages.icon(page.item, page.title, "../images", 96)}\n")
      contents()
    }
    return Navigation.wrap(
      page, body.finish(),
      "<!-- Generated from the code and src/docs/$source.md. Run ./gradlew generateDocs after changing either. -->"
    )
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
    luaClass("Clock", listOf("Modules"), "A clock.", clock, "clock")
    luaClass("DaylightSensor", listOf("Modules"), "A daylight sensor, as a module or as a block.", daylightSensor, "daylight-detector")
    luaClass("NoteBlock", listOf("Modules"), "A note block, as a module or as a block.", noteBlock, "note-block")

    appendLine("--- All modules of a neural interface. Only the methods of the modules in it are available.")
    appendLine("---@class plethora.NeuralInterface: plethora.Scanner, plethora.Sensor, plethora.Introspection, plethora.Laser, plethora.Kinetic, plethora.Glasses, plethora.Clock, plethora.DaylightSensor, plethora.NoteBlock\n")
    appendLine("--- All modules of a manipulator. Only the methods of the modules in it are available.")
    appendLine("---@class plethora.Manipulator: plethora.Scanner, plethora.Sensor, plethora.Introspection, plethora.Laser, plethora.Clock, plethora.DaylightSensor, plethora.NoteBlock\n")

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

  /** The page each of our sources is a part of, which is where readers should go instead. */
  val sourcePages: Map<String, String> = buildMap {
    put("index.md", "README.md")
    put("ai.md", "llms.txt")
    put("parameters.md", "reference/README.md")
    for (page in pages) {
      put("${page.file}.md", page.path)
      page.shared?.let { put("$it.md", page.path) }
    }
    for ((file, examples) in EXAMPLES) {
      put("$file.md", "reference/$file.md")
      for ((example, _) in examples) put("recorded/$example.lua", "reference/$file.md")
    }
  }

  /** All generated files, relative to the docs folder. */
  fun generate(): Map<String, String> = buildMap {
    for (page in pages) if (page.item == null) put(page.path, page(page))
    for (file in metadata) put("reference/$file.md", metadata(file))
    put("plethora.lua", types())
  }

  /** The page of every item and block. These also need to know how items behave in the game. */
  fun generateItems(items: ItemPages): Map<String, String> {
    val missing = items.all - pages.mapNotNull { it.item }.toSet()
    require(missing.isEmpty()) { "There are no pages for $missing" }
    return pages.filter { it.item != null }.associate { it.path to page(it, items) }
  }

  companion object {
    /** Every page about an item has these. */
    private val ITEM_SECTIONS = setOf("Features", "Crafting", "Where it fits", "Example", "Lua methods")

    private val PROGRAM = Regex("""^\[[^]]+]\(\.\./(examples/\w+\.lua)\)$""", RegexOption.MULTILINE)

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

    /** The page on which each of these examples is. */
    val RECORDED = EXAMPLES.flatMap { (page, examples) -> examples.map { (name, _) -> name to page } }.toMap()

    private val TYPES_HEADER = """
      ---@meta
      -- Type definitions for Plethora: Vibed, for use with the Lua language server (such as in Visual Studio Code).
      --
      -- Tell your editor what a peripheral is, and it knows the rest:
      --   local neuralInterface = peripheral.wrap("back") --[[@as plethora.NeuralInterface]]
      --
      -- Generated from the code. Run ./gradlew generateDocs after changing a method.

    """.trimIndent()
  }
}
