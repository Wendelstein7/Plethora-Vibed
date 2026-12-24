package wendelstein7.plethora.test.docs

import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import java.nio.file.Path

/** A page of our documentation, with a [path] relative to the `docs` folder. */
class DocPage(val path: String, val title: String, val description: String, val item: Item? = null) {
  /** The name of the file, without a folder or extension. */
  val file = path.substringAfterLast('/').removeSuffix(".md")
}

class DocGroup(val title: String, val pages: List<DocPage>)

/** A folder with pages, which has an overview of its own. */
class DocFolder(val name: String, val title: String, val description: String, val groups: List<DocGroup>) {
  val overview = DocPage("$name/README.md", title, description)
}

/**
 * All pages of our documentation, in order.
 *
 * This is where their titles and descriptions come from, as well as the links between them: the lists of pages, and the
 * lines at the top and bottom of each page. Files are read on GitHub, so there is no menu to do this for us.
 */
object Navigation {
  private const val HOME = "Plethora: Vibed docs"

  private val examples = DocPage("examples/README.md", "Examples", "Complete programs to use and change.")

  private val folders = listOf(
    DocFolder("guide", "Guides", "How everything works, step by step.", listOf(DocGroup("", listOf(
      DocPage("guide/getting-started.md", "Getting started", "What Plethora adds, and your first program."),
      DocPage("guide/scanner-and-sensor.md", "Scanner and sensor", "How positions, directions and ranges work."),
      DocPage("guide/neural-interface.md", "Using a neural interface", "A computer you wear, with modules and peripherals."),
      DocPage("guide/glasses.md", "Drawing with glasses", "Draw on your screen and in the world."),
      DocPage("guide/energy.md", "Energy", "Why some methods sometimes take longer."),
      examples,
      DocPage("guide/original.md", "Coming from the original", "What is different from Plethora for Minecraft 1.12."),
      DocPage("guide/ai.md", "Using AI and editors", "Let an AI assistant or your editor help you write programs."),
    )))),
    DocFolder("items", "Items and blocks", "Recipes, where each item fits, its methods and a program to try.", listOf(
      DocGroup("Modules", listOf(
        DocPage("items/scanner.md", "Block scanner", "Find and inspect the blocks around you.", ModItems.SCANNER_MODULE),
        DocPage("items/sensor.md", "Entity sensor", "Find and inspect players, mobs and items.", ModItems.SENSOR_MODULE),
        DocPage("items/introspection.md", "Introspection module", "Read and change the inventory of a player.", ModItems.INTROSPECTION_MODULE),
        DocPage("items/laser.md", "Frickin' laser beam", "Fire lasers at entities and blocks.", ModItems.LASER_MODULE),
        DocPage("items/kinetic.md", "Kinetic augment", "Move, attack and use items, as a player or turtle.", ModItems.KINETIC_MODULE),
        DocPage("items/glasses.md", "Overlay glasses", "Draw on your screen and in the world.", ModItems.GLASSES_MODULE),
        DocPage("items/keyboard.md", "Keyboard", "Type while you walk around, or from a distance.", ModItems.KEYBOARD_MODULE),
      )),
      DocGroup("Modules from Minecraft", listOf(
        DocPage("items/clock.md", "Clock", "Find out the time, the day and the phase of the moon.", Items.CLOCK),
        DocPage("items/daylight-detector.md", "Daylight sensor", "Find out how light it is, and what the weather is.", Items.DAYLIGHT_DETECTOR),
        DocPage("items/note-block.md", "Note block", "Play notes and all other sounds.", Items.NOTE_BLOCK),
      )),
      DocGroup("Other items and blocks", listOf(
        DocPage("items/neural-interface.md", "Neural interface", "A computer you wear on your face.", ModItems.NEURAL_INTERFACE),
        DocPage("items/neural-connector.md", "Neural connector", "Opens the screen of your neural interface.", ModItems.NEURAL_CONNECTOR),
        DocPage("items/manipulator-mark-1.md", "Manipulator Mk I", "Lets computers use one module.", ModItems.MANIPULATOR_MARK_1),
        DocPage("items/manipulator-mark-2.md", "Manipulator Mk II", "Lets computers use five modules at once.", ModItems.MANIPULATOR_MARK_2),
        DocPage("items/redstone-integrator.md", "Redstone integrator", "Read and give redstone signals on all sides.", ModItems.REDSTONE_INTEGRATOR),
      )),
    )),
    DocFolder("reference", "Reference", "All other methods, and every field of metadata.", listOf(
      DocGroup("Methods", listOf(
        DocPage("reference/modules.md", "Methods of all modules", "Methods to find out which modules and methods are available."),
        DocPage("reference/canvas-2d.md", "2D canvas", "All objects you can draw on your screen."),
        DocPage("reference/canvas-3d.md", "3D canvas", "All objects you can draw in the world."),
        DocPage("reference/blocks.md", "Furnaces, brewing stands and signs", "Extra methods for some of Minecraft's blocks."),
      )),
      DocGroup("Metadata", listOf(
        DocPage("reference/metadata-entities.md", "Entity metadata", "Everything you can find out about players, mobs and items."),
        DocPage("reference/metadata-blocks.md", "Block metadata", "Everything you can find out about blocks."),
        DocPage("reference/metadata-items.md", "Item details", "Everything you can find out about items."),
      )),
    )),
  )

  /** All groups with the title they should have when there are no folders around them. */
  val groups: List<DocGroup> = folders.flatMap { folder -> folder.groups.map { DocGroup(it.title.ifEmpty { folder.title }, it.pages) } }
  val pages: List<DocPage> = groups.flatMap { it.pages }

  /** Every Markdown file which should be in the `docs` folder. */
  val files: Set<String> = (pages + folders.map { it.overview }).map { it.path }.toSet() + "README.md"

  fun page(path: String): DocPage = pages.firstOrNull { it.path == path }
    ?: folders.map { it.overview }.firstOrNull { it.path == path }
    ?: throw IllegalArgumentException("$path is not in Navigation.kt")

  fun page(item: Item): DocPage = pages.first { it.item === item }

  /** The link from one file to another. */
  fun link(from: String, to: String): String =
    (Path.of(from).parent ?: Path.of("")).relativize(Path.of(to)).toString().replace('\\', '/')

  // region Top and bottom of a page

  private val TOP = Regex("""\A(<!-- Generated .*?-->\n\n)?\[$HOME]\(.*\n+""")
  private val BOTTOM = Regex("""\n+---\n\n.*\[Index]\(.*\n*\z""")

  /** Remove everything which [wrap] adds. */
  fun unwrap(text: String): String = text.replace(TOP, "").replace(BOTTOM, "").trim() + "\n"

  /** Add links to where we are at the top, and to the previous and next page at the bottom. */
  fun wrap(page: DocPage, body: String, comment: String? = null): String {
    require(body.startsWith("# ${page.title}\n")) { "${page.path} should start with the title '${page.title}'" }
    fun link(to: String) = link(page.path, to)

    val folder = folders.firstOrNull { page.path.startsWith("${it.name}/") }
    val parents = listOfNotNull(
      "[$HOME](${link("README.md")})",
      folder?.takeIf { it.overview !== page }?.let { "[${it.title}](${link(it.overview.path)})" },
    )
    val top = (parents + page.title).joinToString(" › ")

    val i = pages.indexOf(page)
    if (i < 0) return "${comment?.let { "$it\n\n" }.orEmpty()}$top\n\n${body.trim()}\n"
    val bottom = listOfNotNull(
      pages.getOrNull(i - 1)?.let { "[← ${it.title}](${link(it.path)})" },
      "[Index](${link("README.md")})",
      pages.getOrNull(i + 1)?.let { "[${it.title} →](${link(it.path)})" },
    ).joinToString(" | ")
    return "${comment?.let { "$it\n\n" }.orEmpty()}$top\n\n${body.trim()}\n\n---\n\n$bottom\n"
  }

  // endregion

  // region Lists of pages

  private fun StringBuilder.list(from: String, group: DocGroup) {
    if (group.pages.all { it.item != null }) {
      appendLine("| | Name | What it does |\n| --- | --- | --- |")
      for (page in group.pages) {
        val icon = ItemPages.icon(page.item!!, page.title, link(from, "images/"), 32)
        appendLine("| $icon | [${page.title}](${link(from, page.path)}) | ${page.description} |")
      }
    } else {
      for (page in group.pages) appendLine("- [${page.title}](${link(from, page.path)}): ${page.description}")
    }
    appendLine()
  }

  /** The index of everything, and the overview of each folder. */
  fun overviews(intro: String, version: String): Map<String, String> = buildMap {
    put("README.md", buildString {
      appendLine("$GENERATED\n\n# Plethora: Vibed documentation\n\n$intro\n")
      appendLine("These pages are part of the mod's repository, so they describe exactly this version: **$version**.\n")
      for (folder in folders) {
        appendLine("## ${folder.title}\n")
        for (group in folder.groups) {
          if (group.title.isNotEmpty()) appendLine("### ${group.title}\n")
          list("README.md", group)
        }
      }
      appendLine("## Files for AI assistants and editors\n")
      appendLine("See [Using AI and editors](guide/ai.md) for how to use these.\n")
      appendLine("- [llms.txt](llms.txt): The most important facts, and a list of all pages.")
      appendLine("- [llms-full.txt](llms-full.txt): All pages and programs in a single file.")
      appendLine("- [plethora.lua](plethora.lua): Type definitions for the Lua language server.")
    })

    for (folder in folders) put(folder.overview.path, wrap(folder.overview, buildString {
      appendLine("# ${folder.title}\n\n${folder.description}\n")
      for (group in folder.groups) {
        if (group.title.isNotEmpty()) appendLine("## ${group.title}\n")
        list(folder.overview.path, group)
      }
    }, GENERATED))
  }

  private const val GENERATED = "<!-- Generated from Navigation.kt. Run ./gradlew generateDocs after changing it. -->"

  // endregion
}
