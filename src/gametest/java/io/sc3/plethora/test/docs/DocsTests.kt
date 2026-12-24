package io.sc3.plethora.test.docs

import io.sc3.plethora.gameplay.registry.Registration.ModItems
import io.sc3.plethora.test.ItemExamples
import io.sc3.plethora.test.ScriptState
import io.sc3.plethora.test.check
import io.sc3.plethora.test.command
import io.sc3.plethora.test.placeComputer
import io.sc3.plethora.test.placeFloor
import io.sc3.plethora.test.script
import io.sc3.plethora.test.succeedAfter
import io.sc3.plethora.test.wear
import net.fabricmc.fabric.api.gametest.v1.GameTest
import net.minecraft.core.BlockPos
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.network.chat.Component
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.Blocks
import java.nio.file.Path
import java.util.UUID
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.extension
import kotlin.io.path.readText
import kotlin.io.path.relativeTo
import kotlin.io.path.walk
import kotlin.io.path.writeText
import kotlin.math.roundToLong

/**
 * Generates the reference in the `docs` folder, and checks that it is up to date.
 *
 * Run `./gradlew generateDocs` to update it.
 */
class DocsTests {
  private val docs: Path? = System.getProperty("plethora.docs")?.let(Path::of)
  private val update = System.getProperty("plethora.docs.update") == "true"

  @GameTest(maxTicks = 400)
  fun reference(helper: GameTestHelper): Unit = with(helper) {
    if (docs == null) return succeed() // Not running from Gradle

    val sheep = UUID.randomUUID(); val item = UUID.randomUUID()
    fun id(id: UUID): String {
      fun int(value: Long) = "${(value shr 32).toInt()},${value.toInt()}"
      return "UUID:[I;${int(id.mostSignificantBits)},${int(id.leastSignificantBits)}],NoGravity:1b"
    }
    placeFloor()
    command("setblock ~3 ~1 ~5 furnace[facing=north]")
    command("setblock ~2 ~1 ~5 oak_sign[rotation=8]{front_text:{messages:[\"Shop\",\"\",\"Open from\",\"8 to 20\"]}}")
    command("setblock ~1 ~1 ~5 beehive[honey_level=3]")
    command("summon sheep ~4.5 ~1 ~4.5 {${id(sheep)},NoAI:1b,OnGround:1b,Color:3b,CustomName:\"Dolly\",Rotation:[90f,0f]}")
    command("summon item ~5.5 ~1.5 ~2.5 {${id(item)},Item:{id:\"apple\",count:3},PickupDelay:32767}")

    val slots = ItemExamples.ALL.keys.withIndex().associate { (slot, name) -> name to slot + 1 }
    val run = wear(
      """
      local ids = { sheep = "$sheep", item = "$item" }
      local items = { ${slots.entries.joinToString { "${it.key} = ${it.value}" }} }
      ${script("docs")}
      """,
      5 to ItemStack(ModItems.INTROSPECTION_MODULE), 6 to ItemStack(ModItems.SENSOR_MODULE),
      7 to ItemStack(ModItems.SCANNER_MODULE),
    )
    val player = run.first.player
    player.setOnGround(true)
    player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL)
    // The inventory is full, so items which do not fit are left out
    ItemExamples.ALL.values.take(36).forEachIndexed { slot, example -> player.inventory.setItem(slot, ItemExamples.parse(this, example)) }
    player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, ItemStack(net.minecraft.world.item.Items.IRON_HELMET))
    player.addEffect(MobEffectInstance(MobEffects.SPEED, 1000))

    succeedAfter(run) { checkDocs(run.second) }
  }

  private fun GameTestHelper.checkDocs(script: ScriptState) {
    outdated.clear()
    val docs = docs!!
    val names = mapOf("item_enchanted_sword" to "sword", "item_splash_healing" to "potion")
    for ((name, value) in script.values) {
      sync(docs.resolve("notes/recorded/${names[name] ?: continue}.lua"), LuaValue.format(value))
    }
    for (name in listOf("player", "sheep", "sensed", "furnace", "sign", "scanned")) {
      sync(docs.resolve("notes/recorded/$name.lua"), LuaValue.format(script.values[name]!!))
    }

    val reference = try {
      Reference(docs).also { for ((file, text) in it.generate()) sync(docs.resolve(file), text) }
    } catch (e: IllegalArgumentException) {
      throw assertionException(Component.literal(e.message!!))
    }
    checkFields(reference, script)
    check(outdated.isEmpty(), "Documentation is outdated, run ./gradlew generateDocs: $outdated")
    checkMethodNames(docs, reference)
  }

  /** Put every module everywhere, and write a page for each item with what we find out. */
  @GameTest(maxTicks = 600)
  fun items(helper: GameTestHelper): Unit = with(helper) {
    if (docs == null) return succeed()

    val recipes = RecipeDoc.all(level)
    for (recipe in recipes) check(recipe.craft(level).item === recipe.result, "Crafting ${recipe.id} gives ${recipe.craft(level)}")

    val facts = ItemFacts(this)
    succeedAfter(*facts.scripts()) {
      val uses = Place.entries.flatMap { place -> ItemFacts.MODULES.map { (place to it) to facts.get(place, it) } }.toMap()
      facts.cleanup()

      val outdated = mutableListOf<String>()
      try {
        val pages = ItemPages(recipes, uses)
        for ((file, text) in Reference(docs).generateItems(pages)) sync(docs.resolve(file), text, outdated)

        // Pictures are taken by the client tests, so we can only check that there is one
        val pictures = recipes.map { it.picture } + pages.all.map(ItemPages::picture)
        val missing = pictures.filter { !docs.resolve("public/$it").exists() }
        check(update || missing.isEmpty(), "Pictures are missing, run ./gradlew generateDocsPictures: $missing")
      } catch (e: IllegalArgumentException) {
        throw assertionException(Component.literal(e.message!!))
      }
      check(outdated.isEmpty(), "Documentation is outdated, run ./gradlew generateDocs: $outdated")
    }
  }

  private val outdated = mutableListOf<String>()

  /** Write a file, or check that it already has the right contents. */
  private fun sync(path: Path, text: String, outdated: MutableList<String> = this.outdated) {
    if (path.exists() && path.readText() == text) return
    if (update) {
      path.parent.createDirectories()
      path.writeText(text)
    } else {
      outdated += path.relativeTo(docs!!).toString()
    }
  }

  /** Check that every field of the metadata we have seen is explained. */
  private fun GameTestHelper.checkFields(reference: Reference, script: ScriptState) {
    val fields = reference.fields.associateBy { it.name }
    fun known(name: String): Set<String> = fields.getValue(name)
      .let { fields -> fields.fields.map { it.name }.toSet() + fields.parent?.let(::known).orEmpty() }

    for ((name, value) in script.values) {
      val type = when (name) {
        "sensed" -> "ScannedEntity"
        "scanned" -> "ScannedBlock"
        "furnace", "sign", "beehive" -> "BlockMeta"
        "player", "sheep", "dropped" -> "EntityMeta"
        else -> "ItemDetails"
      }
      val known = known(type)
      for ((key, child) in value as Map<*, *>) {
        if (key in known || type == "ItemDetails" && key in CC_FIELDS) continue
        check(child is Map<*, *> && known.any { it.startsWith("$key.") }, "$type.$key is not explained (seen in $name)")
        for (nested in (child as Map<*, *>).keys) {
          check("$key.$nested" in known, "$type.$key.$nested is not explained (seen in $name)")
        }
      }
    }
  }

  /** Check that the methods used in examples exist. */
  private fun GameTestHelper.checkMethodNames(docs: Path, reference: Reference) {
    for ((name, code) in snippets(docs)) {
      for (match in METHOD_CALL.findAll(code)) {
        val (target, method) = match.destructured
        check(
          target in LUA_LIBRARIES || method in reference.methodNames || method in OTHER_METHODS,
          "$name uses $target.$method, which does not exist"
        )
      }
    }
  }

  /** All code in the documentation is valid Lua. */
  @GameTest(maxTicks = 200)
  fun snippets(helper: GameTestHelper): Unit = with(helper) {
    if (docs == null) return succeed()
    val list = snippets(docs).joinToString(",\n") { (name, code) -> "{ \"$name\", [====[$code]====] }" }
    succeedAfter(placeComputer(BlockPos(1, 1, 1), "local snippets = {\n$list\n}\n${script("snippets")}"))
  }

  /** All Lua code. This leaves out the reference pages, as the signatures on these are not valid Lua. */
  private fun snippets(docs: Path): List<Pair<String, String>> {
    val pages = listOf("guide", "notes").flatMap { docs.resolve(it).takeIf(Path::exists)?.walk().orEmpty() }
      .filter { it.extension == "md" }.sorted()
      .flatMap { page ->
        CODE.findAll(page.readText()).mapIndexed { i, match -> "${page.relativeTo(docs)} #${i + 1}" to match.groupValues[1] }
      }
    val files = listOf("examples", "public").flatMap { docs.resolve(it).takeIf(Path::exists)?.walk().orEmpty() }
      .filter { it.extension == "lua" }.sorted()
      .map { it.relativeTo(docs).toString() to it.readText() }
    return pages + files
  }

  companion object {
    private val CODE = Regex("""```lua\n(.*?)```""", RegexOption.DOT_MATCHES_ALL)
    private val METHOD_CALL = Regex("""\b(\w+)\.(\w+)\(""")
    private val LUA_LIBRARIES = setOf(
      "math", "string", "table", "os", "peripheral", "turtle", "colours", "colors", "rednet", "keys", "term", "fs",
      "textutils", "parallel", "redstone", "pocket", "shell"
    )

    /** Methods of other objects, such as monitors and speakers. */
    private val OTHER_METHODS = setOf("write", "clear", "setCursorPos", "setTextScale", "playNote")

    /** Fields of CC: Tweaked, which we do not explain ourselves. */
    private val CC_FIELDS = setOf("tags", "itemGroups", "lore", "unbreakable", "nbt", "mapColor", "mapColour", "potionEffects")
  }
}

/** Writes a value from Lua in the same way as it would be written in a program. */
private object LuaValue {
  private val UUID = Regex("[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}")

  fun format(value: Any): String = write(value, "") + "\n"

  private fun write(value: Any?, indent: String): String = when (value) {
    is Map<*, *> -> table(value, indent)
    is Number -> number(value.toDouble())
    // These are different every time
    is String -> "\"${value.replace(UUID, "8667ba71-b85a-4004-af54-457a9734eed7").replace("test-mock-player", "Steve").replace("\n", "\\n")}\""
    else -> value.toString()
  }

  private fun number(value: Double): String {
    val rounded = (value * 100).roundToLong() / 100.0
    return if (rounded == rounded.toLong().toDouble()) rounded.toLong().toString() else rounded.toString()
  }

  private fun table(value: Map<*, *>, indent: String): String {
    value["@item"]?.let { return "{ getMetadata = function() ... end } -- ${it.toString().removePrefix("minecraft:")}" }
    if (value.isEmpty()) return "{}"

    val list = (1..value.size).map { value[it.toDouble()] }
    val inner = "$indent  "
    val entries = if (list.none { it == null }) {
      list.map { write(it, inner) }
    } else {
      value.entries.sortedBy { it.key.toString() }.filter { it.key !in HIDDEN }.map { (key, child) ->
        val name = key.toString()
        val label = if (NAME.matches(name)) name else "[\"$name\"]"
        "$label = ${write(child, inner)}"
      }
    }

    val short = "{ ${entries.joinToString(", ")} }"
    if (short.length + indent.length < 80 && "\n" !in short && "--" !in short) return short
    return entries.joinToString("\n", "{\n", "\n$indent}") { entry ->
      // Any comment goes after the comma
      val comment = entry.substringAfterLast('\n').lastIndexOf(" -- ").takeIf { it >= 0 }
        ?.let { it + entry.lastIndexOf('\n') + 1 } ?: entry.length
      "$inner${entry.take(comment)},${entry.drop(comment)}"
    }
  }

  private val NAME = Regex("[A-Za-z_]\\w*")

  /** Fields from CC: Tweaked which would only distract. */
  private val HIDDEN = setOf("tags", "itemGroups", "nbt")
}
