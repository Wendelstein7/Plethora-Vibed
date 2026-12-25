package wendelstein7.plethora.test.client

import com.mojang.blaze3d.platform.InputConstants
import com.mojang.blaze3d.platform.NativeImage
import dan200.computercraft.shared.ModRegistry
import dan200.computercraft.shared.computer.blocks.AbstractComputerBlockEntity
import dan200.computercraft.shared.util.NonNegativeId
import wendelstein7.plethora.gameplay.client.gui.NeuralInterfaceScreen
import wendelstein7.plethora.gameplay.client.gui.ViewSwapButton
import wendelstein7.plethora.gameplay.modules.laser.LaserEntity
import wendelstein7.plethora.gameplay.neural.NeuralHelpers
import wendelstein7.plethora.gameplay.neural.NeuralInterfaceInventory
import wendelstein7.plethora.gameplay.registry.ModDataComponents
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import wendelstein7.plethora.test.TestApi
import wendelstein7.plethora.test.docs.ItemPages
import wendelstein7.plethora.test.docs.RecipeDoc
import wendelstein7.plethora.test.installScript
import wendelstein7.plethora.test.script
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions
import net.minecraft.client.CameraType
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.gui.screens.inventory.CraftingScreen
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.SimpleMenuProvider
import net.minecraft.world.entity.animal.sheep.Sheep
import net.minecraft.world.inventory.ContainerLevelAccess
import net.minecraft.world.inventory.CraftingMenu
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.storage.LevelResource
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.deleteExisting
import kotlin.io.path.writeText
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/**
 * Goes through everything on the pages about our items: crafts each recipe in a crafting table, and runs the sample
 * programs by typing their name, like a player would.
 *
 * Run `./gradlew generateDocsPictures` to update the pictures in the documentation with what this looks like.
 */
class ItemPageTests : FabricClientGameTest {
  override fun runTest(context: ClientGameTestContext) = Run(context).run()

  private class Run(context: ClientGameTestContext) : Scenes(context) {
    private val pictures: Path? = System.getProperty("plethora.docs.pictures")?.let(Path::of)

    override fun scenes() {
      input.resizeWindow(1280, 960)
      scene("icons", block = ::icons)
      scene("recipes", block = ::recipes)
      resize(WIDTH_PX, HEIGHT_PX)
      command("gamerule show_advancement_messages false")
      scenery()

      page("scanner", ::scanner)
      page("sensor", ::sensor)
      page("glasses", ::glasses)
      page("keyboard", ::keyboard)
      page("neural connector", ::neuralConnector)
      page("neural interface", ::neuralInterface)
      page("kinetic", ::kinetic)
      page("manipulator mk 1", ::manipulatorMark1)
      page("manipulator mk 2", ::manipulatorMark2)
      page("laser", ::laser)
      page("redstone integrator", ::redstoneIntegrator)
      page("clock", ::clock)
      page("daylight sensor", ::daylightSensor)
      page("note block", ::noteBlock)
      page("ore finder", ::oreFinder)
      page("radar", ::radar)
      page("dashboard", ::dashboard)
      page("status display", ::statusDisplay)
    }

    private fun resize(width: Int, height: Int) {
      input.resizeWindow(width, height)
      context.waitTicks(5)
    }

    private fun page(name: String, block: () -> Unit) = scene("$name page") {
      command("fill -12 -60 -12 12 -40 17 air", "fill -12 -61 -12 12 -61 17 grass_block") // These may have changed in previous scenes
      block()
    }

    // region Pictures

    /** Take a picture for the documentation. By default this is the whole screen. */
    private fun picture(name: String, x: Int = 0, y: Int = 0, width: Int = WIDTH_PX, height: Int = HEIGHT_PX, checks: ClientTests.Pixels.() -> Unit = {}) {
      capture(name).use { image ->
        ClientTests.Pixels(name, image, failures).checks()
        NativeImage(width, height, false).use { result ->
          for (dx in 0 until width) for (dy in 0 until height) result.setPixel(dx, dy, image.getPixel(x + dx, y + dy))
          save(name, result)
        }
      }
    }

    private fun capture(name: String): NativeImage {
      context.runOnClient<RuntimeException> { it.gui.toastManager().clear() }
      val path = context.takeScreenshot(TestScreenshotOptions.of("page_${name.replace('/', '_')}").disableCounterPrefix())
      return Files.newInputStream(path).use(NativeImage::read)
    }

    private fun save(name: String, image: NativeImage) {
      val file = pictures?.resolve("$name.png") ?: return
      file.parent.createDirectories()
      image.writeToFile(file)
    }

    private fun guiScale(scale: Int) = onClient { it.window.setGuiScale(scale) }

    /** Only shows a single item, in a slot. This makes sure that dark items are visible on every background. */
    private class ItemScreen(val stack: ItemStack) : Screen(Component.empty()) {
      override fun extractBackground(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {}

      override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
        graphics.fill(0, 0, 18, 18, SLOT)
        graphics.fill(0, 0, 17, 1, 0xFF373737.toInt())
        graphics.fill(0, 0, 1, 17, 0xFF373737.toInt())
        graphics.fill(1, 17, 18, 18, 0xFFFFFFFF.toInt())
        graphics.fill(17, 1, 18, 18, 0xFFFFFFFF.toInt())
        graphics.item(stack, 1, 1)
      }
    }

    private fun icons() {
      val scale = 8
      val size = 18 * scale
      guiScale(scale)
      for (item in ItemPages.ALL) {
        context.setScreen { ItemScreen(ItemStack(item)) }
        context.waitTicks(2)
        val name = ItemPages.picture(item).removePrefix("images/").removeSuffix(".png")
        picture(name, 0, 0, size, size)
        capture(name).use { image ->
          val inside = scale until size - scale
          val visible = inside.sumOf { x -> inside.count { y -> image.getPixel(x, y) != SLOT } }
          check(visible > size * size / 10) { "$item is not visible: only $visible pixels" }
        }
      }
      context.setScreen { null }
    }

    /** Put the ingredients in a crafting table, and check that the player gets to see the right result. */
    private fun recipes() {
      val table = BlockPos(0, -60, 2)
      val scale = 4
      guiScale(scale)
      command("setblock 0 -60 2 minecraft:crafting_table")
      val recipes = onPlayer { RecipeDoc.all(it.level()) }
      check(recipes.size >= 14) { "There are only ${recipes.size} recipes" }

      for (recipe in recipes) {
        onPlayer { player ->
          player.openMenu(SimpleMenuProvider(
            { id, inventory, _ -> CraftingMenu(id, inventory, ContainerLevelAccess.create(player.level(), table)) },
            Component.translatable("container.crafting")
          ))
          val slots = (player.containerMenu as CraftingMenu).inputGridSlots
          recipe.slots.forEachIndexed { i, slot -> slots[i].set(slot.stack.copy()) }
        }
        waitForScreen(CraftingScreen::class.java)
        input.setCursorPos(0.0, 0.0)
        context.waitTicks(3)

        val result = onClient { (it.gui.screen() as CraftingScreen).menu.slots[0].item }
        checkEquals(recipe.result, result.item, "Result of ${recipe.id}")

        // Only the grid and the result
        val (left, top) = onClient { (it.window.guiScaledWidth - 176) / 2 to (it.window.guiScaledHeight - 166) / 2 }
        picture("recipes/${recipe.id}", (left + 28) * scale, (top + 15) * scale, 119 * scale, 56 * scale)
        onPlayer { player ->
          (player.containerMenu as CraftingMenu).inputGridSlots.forEach { it.set(ItemStack.EMPTY) }
          player.closeContainer()
        }
        context.waitTicks(2)
      }
      context.runOnClient<RuntimeException> { it.window.setGuiScale(it.window.calculateScale(0, false)) }
    }

    // endregion

    // region Computers

    /** A computer with the programs from our documentation, which works in the normal way. */
    private fun newComputer(vararg programs: String, startup: String = ""): Int = onPlayer { player ->
      val server = player.level().server
      val id = installScript(server, "")
      val dir = server.getWorldPath(LevelResource.ROOT).resolve("computercraft/computer/$id")
      if (startup.isEmpty()) dir.resolve("startup.lua").deleteExisting() else dir.resolve("startup.lua").writeText(startup)
      dir.resolve(".settings").writeText("{ [ \"motd.enable\" ] = false }") // This message depends on the date
      for (program in programs) dir.resolve("$program.lua").writeText(script("examples/$program"))
      id
    }

    /** Wear a neural interface with some of our programs. Its first slots are for peripherals. */
    private fun wearComputer(program: String, vararg items: Pair<Int, Item>) {
      val id = newComputer(program)
      wear(onPlayer { player ->
        ItemStack(ModItems.NEURAL_INTERFACE).also { stack ->
          stack.set(ModRegistry.DataComponents.COMPUTER_ID.get(), NonNegativeId.Computer(id))
          val inventory = NeuralInterfaceInventory(stack, player.registryAccess())
          for ((slot, item) in items) inventory.setItem(slot, ItemStack(item))
        }
      })
      context.waitTicks(10)
    }

    /** Open the neural interface with a neural connector, and type the name of a program. */
    private fun runProgram(name: String) {
      command("item replace entity @a hotbar.8 with plethora:neural_connector")
      input.pressKey(InputConstants.KEY_9)
      context.waitTicks(3)
      input.pressMouse(InputConstants.MOUSE_BUTTON_RIGHT)
      waitForScreen(NeuralInterfaceScreen::class.java)
      context.waitTicks(30) // The computer has to start
      input.typeChars(name)
      input.pressKey(InputConstants.KEY_RETURN)
      context.waitTicks(20)
    }

    /** Take a picture of the current screen, without what is around it. */
    private fun screenPicture(name: String) {
      val (x, y, width, height) = onClient { mc ->
        val screen = mc.gui.screen() as NeuralInterfaceScreen
        val scale = mc.window.guiScale
        listOf(LEFT.getInt(screen), TOP.getInt(screen), WIDTH.getInt(screen), HEIGHT.getInt(screen)).map { it * scale }
      }
      picture(name, x.coerceAtLeast(0), y.coerceAtLeast(0), width.coerceAtMost(WIDTH_PX - x), height.coerceAtMost(HEIGHT_PX - y))
    }

    private fun closeScreen() {
      input.pressKey(InputConstants.KEY_ESCAPE)
      context.waitFor { it.gui.screen() == null }
      command("item replace entity @a hotbar.8 with air") // Clearing the inventory would take off the neural interface
      context.waitTicks(5)
    }

    /** Place a computer or turtle, which runs a program at once. */
    private fun placeComputer(command: String, pos: BlockPos, id: Int) {
      command("setblock ${pos.x} ${pos.y} ${pos.z} $command")
      onPlayer { player ->
        val computer = player.level().getBlockEntity(pos) as AbstractComputerBlockEntity
        computer.computerID = id
        computer.createServerComputer().turnOn()
      }
    }

    private fun items(vararg modules: String) = modules.withIndex()
      .joinToString(",", "Items:[", "]") { (i, name) -> "{Slot:${i}b,id:\"plethora:module_$name\",count:1}" }

    private fun waitFor(what: String, ticks: Int = 200, condition: (ServerPlayer) -> Boolean) {
      var waited = 0
      while (!onPlayer(condition)) {
        if (waited++ > ticks) throw AssertionError("$what did not happen")
        context.waitTick()
      }
    }

    /** Stand somewhere and look at a position. */
    private fun camera(x: Double, y: Double, z: Double, targetX: Double, targetY: Double, targetZ: Double) {
      onPlayer { it.abilities.flying = true; it.onUpdateAbilities() }
      command("tp @a $x $y $z", "execute as @a at @s anchored eyes run tp @s ~ ~ ~ facing $targetX $targetY $targetZ")
    }

    /** Take a picture of the world, without anything in front of it. A small [fov] zooms in. */
    private fun worldPicture(name: String, fov: Int = 45) = zoomed(fov) {
      command("kill @e[type=item]")
      picture("pages/$name", 128, 72, 768, 432)
    }

    private fun zoomed(fov: Int, block: () -> Unit) {
      val old = onClient { mc -> mc.options.fov().get().also { mc.options.fov().set(fov) } }
      onClient { it.gui.hud.toggle() }
      context.waitTicks(5)
      block()
      onClient { it.gui.hud.toggle() }
      onClient { it.options.fov().set(old) }
    }

    // endregion

    // region Scenery

    /** Make the world look nicer, by placing hills with trees and flowers around the area we use. */
    private fun scenery() {
      val random = Random(26)
      val trees = mutableListOf<BlockPos>()
      onPlayer { player ->
        fun set(x: Int, y: Int, z: Int, block: Block) =
          player.level().setBlock(BlockPos(x, y, z), block.defaultBlockState(), Block.UPDATE_CLIENTS)

        for (x in -SCENERY..SCENERY) for (z in -SCENERY..SCENERY) {
          if (x in -13..13 && z in -13..17) continue // Pages need this space
          val distance = hypot(x.toDouble(), z - 2.0)
          val hills = 2.5 * sin(x * 0.19 + 1) + 2 * sin(z * 0.23) + 1.5 * sin((x + z) * 0.11)
          val height = ((distance - 19) * 0.28 + hills).toInt().coerceIn(0, 16)
          for (y in 0 until height) set(x, -61 + y, z, if (y > height - 3) Blocks.DIRT else Blocks.STONE)
          set(x, -61 + height, z, Blocks.GRASS_BLOCK)
          val above = BlockPos(x, -60 + height, z)
          when (random.nextInt(100)) {
            in 0..17 -> set(x, above.y, z, Blocks.SHORT_GRASS)
            18 -> set(x, above.y, z, FLOWERS[random.nextInt(FLOWERS.size)])
            19 -> if (height > 0 && random.nextInt(2) == 0) trees += above
          }
        }
      }
      trees.forEach { command("place feature minecraft:${listOf("oak", "birch", "fancy_oak")[random.nextInt(3)]} ${it.x} ${it.y} ${it.z}", wait = 0) }
      world.connection.waitForChunksRender()
    }

    // endregion

    // region Pages

    /** A cliff in the south, which starts at [start]. */
    private fun cliff(start: Int, random: Random = Random(3)) {
      onPlayer { player ->
        fun set(x: Int, y: Int, z: Int, vararg blocks: Block) =
          player.level().setBlock(BlockPos(x, y, z), blocks[random.nextInt(blocks.size)].defaultBlockState(), Block.UPDATE_ALL)

        for (x in -12..12) for (z in start..17) {
          val height = (4.5 + 1.6 * sin(x * 0.55) + 1.2 * sin(x * 0.23 + z) + (z - start) * 0.55 + abs(x) * 0.12).toInt()
          for (y in 0 until height) set(
            x, -60 + y, z,
            Blocks.STONE, Blocks.STONE, Blocks.STONE, Blocks.STONE, Blocks.ANDESITE, Blocks.ANDESITE, Blocks.TUFF, Blocks.MOSSY_COBBLESTONE
          )
          set(x, -61 + height, z, Blocks.GRASS_BLOCK, Blocks.GRASS_BLOCK, Blocks.MOSS_BLOCK)
          if (random.nextInt(5) == 0) set(x, -60 + height, z, Blocks.SHORT_GRASS, Blocks.SHORT_GRASS, Blocks.SHORT_GRASS, Blocks.FERN, *FLOWERS)
        }
      }
    }

    private fun hold(item: String) {
      command("item replace entity @a hotbar.0 with $item")
      input.pressKey(InputConstants.KEY_1)
      context.waitTicks(60) // The name of the item disappears
    }

    private fun oreFinder() {
      cliff(4)
      command(
        "fill 1 -57 7 2 -57 7 diamond_ore", "setblock -1 -59 7 iron_ore", "setblock -2 -59 7 iron_ore", "fill -4 -57 7 -4 -56 7 gold_ore",
        "fill 3 -59 7 4 -59 7 redstone_ore", "setblock -5 -58 6 emerald_ore", "fill 4 -57 6 5 -57 6 coal_ore",
        "setblock 0 -59 7 lapis_ore", "fill -6 -60 6 -5 -60 6 copper_ore"
      )
      wearComputer(
        "ore_xray", 5 to ModItems.GLASSES_MODULE, 6 to ModItems.SCANNER_MODULE, 7 to ModItems.SENSOR_MODULE, 8 to ModItems.INTROSPECTION_MODULE
      )
      runProgram("ore_xray")
      closeScreen()
      camera(0.2, -60.0, -0.6, -0.1, -57.6, 7.0)
      hold("iron_pickaxe")
      picture("ore_xray")
    }

    private fun radar() {
      command(
        "summon husk 2.5 -60 8.5 {NoAI:1b,Rotation:[160f,0f]}", "summon cow 5.5 -60 6.5 {NoAI:1b,Rotation:[120f,0f],CustomName:\"Bessie\"}",
        "summon sheep -5.5 -60 10.5 {NoAI:1b,Rotation:[-160f,0f],Color:3b}", "summon creeper -2.5 -60 7.0 {NoAI:1b,Rotation:[-160f,0f]}",
        "summon pig 6.5 -60 -5.5 {NoAI:1b}", "summon zombie -4.5 -60 -6.5 {NoAI:1b}"
      )
      wearComputer("radar", 5 to ModItems.GLASSES_MODULE, 6 to ModItems.SENSOR_MODULE, 7 to ModItems.INTROSPECTION_MODULE)
      runProgram("radar")
      closeScreen()
      camera(0.5, -60.0, 0.5, 0.5, -58.9, 9.0)
      hold("diamond_sword")
      picture("radar")
    }

    private fun statusDisplay() {
      wearComputer("status_hud", 5 to ModItems.GLASSES_MODULE, 6 to ModItems.SENSOR_MODULE, 7 to ModItems.INTROSPECTION_MODULE)
      runProgram("status_hud")
      closeScreen()
      command(
        "gamemode survival @a", "item replace entity @a armor.head with diamond_helmet",
        "item replace entity @a armor.chest with elytra", "item replace entity @a armor.legs with iron_leggings",
        "item replace entity @a armor.feet with golden_boots",
        "summon sheep -3.5 -60 8.5 {NoAI:1b,Rotation:[-160f,0f]}", "summon cow 3.5 -60 10.5 {NoAI:1b,Rotation:[150f,0f]}"
      )
      hold("diamond_sword[damage=390]")
      command("kill @e[type=item]", "damage @p 9")
      context.waitTicks(15) // The screen shakes
      picture("status_hud")
      command("gamemode creative @a", "item replace entity @a armor.head with air", "item replace entity @a armor.chest with air",
        "item replace entity @a armor.legs with air", "item replace entity @a armor.feet with air")
    }

    /** The picture on our front page: a small base in front of a cliff, with all kinds of things from Plethora. */
    private fun dashboard() {
      val random = Random(3)
      cliff(8, random)
      onPlayer { player ->
        val floor = listOf(Blocks.STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.POLISHED_ANDESITE, Blocks.CRACKED_STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS)
        for (x in -6..6) for (z in 1..7) {
          if (abs(x) + abs(z - 4) <= 8) player.level().setBlockAndUpdate(BlockPos(x, -61, z), floor.random(random).defaultBlockState())
        }
      }

      command(
        // Ores, which can't be seen from the outside
        "fill -1 -56 10 0 -56 10 diamond_ore", "setblock 4 -57 10 emerald_ore", "fill 6 -58 10 7 -58 10 gold_ore",
        "fill -4 -57 10 -4 -56 10 redstone_ore", "fill -7 -58 10 -6 -58 10 lapis_ore", "fill 3 -59 10 4 -59 10 iron_ore",
        "fill -8 -56 11 -8 -55 11 copper_ore", "fill 8 -56 10 8 -55 10 coal_ore",
        // Decoration
        "fill 2 -60 7 2 -58 7 stripped_spruce_log", "fill -2 -60 7 -2 -58 7 stripped_spruce_log",
        "fill -3 -57 6 3 -57 7 spruce_slab", "setblock 2 -58 6 lantern[hanging=true]", "setblock -2 -58 6 lantern[hanging=true]",
        "setblock 5 -60 7 spruce_fence", "setblock 5 -59 7 lantern", "setblock 3 -60 7 bookshelf",
        "setblock 3 -59 7 potted_blue_orchid",
        // Our own blocks
        "setblock 1 -60 6 plethora:manipulator_mark_2[facing=down]{type:1,Items:[" +
          listOf("plethora:module_scanner", "plethora:module_sensor", "minecraft:daylight_detector", "minecraft:clock", "plethora:module_laser")
            .withIndex().joinToString(",") { (i, item) -> "{Slot:${i}b,id:\"$item\",count:1}" } + "]}",
        "setblock -1 -60 6 barrel[facing=up]", "setblock 5 -60 3 note_block",
        "setblock 3 -60 3 plethora:manipulator_mark_1[facing=down]{type:0,${items("introspection")}}",
        "setblock -2 -60 4 plethora:redstone_integrator", "setblock -2 -60 3 redstone_lamp", "setblock -2 -60 5 redstone_lamp",
        "summon sheep 6.7 -60 4.7 {NoAI:1b,Rotation:[150f,0f]}", "summon cow 7.6 -60 6.6 {NoAI:1b,Rotation:[110f,0f]}",
        *listOf(-3.6 to 6.0, -2.7 to 7.5).map { (x, z) ->
          "summon zombie $x -60 $z {NoAI:1b,Silent:1b,Rotation:[-60f,0f],Health:1000f,attributes:[{id:\"max_health\",base:1000}]," +
            "equipment:{head:{id:\"iron_helmet\"}}}"
        }.toTypedArray()
      )
      placeMonitors((-1..1).flatMap { x -> listOf(BlockPos(x, -59, 6), BlockPos(x, -58, 6)) })
      placeComputer("computercraft:computer_advanced[facing=north]", BlockPos(0, -60, 6), newComputer(startup = script("base_status")))
      placeComputer(
        "computercraft:computer_advanced[facing=north]", BlockPos(-3, -60, 4),
        newComputer(startup = "for _, side in ipairs { 'north', 'south' } do peripheral.find('redstone_integrator').setOutput(side, true) end")
      )
      placeComputer("computercraft:computer_advanced[facing=north]", BlockPos(4, -60, 3), newComputer())
      // A turtle in the air, which shoots at one of the zombies
      placeComputer(
        "computercraft:turtle_advanced[facing=west]{LeftUpgrade:{id:\"plethora:laser\"},RightUpgrade:{id:\"plethora:sensor\"}}",
        BlockPos(3, -55, 4), newComputer(startup = """
          local x, y, z = -3.6 - 3.5, -59 - -54.5, 6 - 4.5
          while true do
            peripheral.find("plethora:laser").fire(math.deg(math.atan2(-x, z)), math.deg(-math.atan2(y, math.sqrt(x * x + z * z))), 1)
            sleep(0.25)
          end
        """.trimIndent())
      )

      wearComputer(
        "dashboard", 5 to ModItems.GLASSES_MODULE, 6 to ModItems.SCANNER_MODULE, 7 to ModItems.SENSOR_MODULE,
        8 to ModItems.INTROSPECTION_MODULE, 9 to Items.CLOCK
      )
      neuralInventory { it.setItem(6, ItemStack(ModItems.SCANNER_MODULE).apply { set(ModDataComponents.MODULE_LEVEL, 2) }) }
      runProgram("dashboard")
      closeScreen()

      val hotbar = listOf(
        ModItems.LASER_MODULE, ModItems.SCANNER_MODULE, ModItems.SENSOR_MODULE, ModItems.INTROSPECTION_MODULE, ModItems.KINETIC_MODULE,
        ModItems.GLASSES_MODULE, ModItems.KEYBOARD_MODULE, ModItems.NEURAL_CONNECTOR, ModItems.MANIPULATOR_MARK_2
      )
      hotbar.forEachIndexed { i, item -> command("item replace entity @a hotbar.$i with ${BuiltInRegistries.ITEM.getKey(item)}") }
      input.pressKey(InputConstants.KEY_1)
      resize(1536, 864)
      command("time set 3000")
      camera(0.5, -59.2, -1.5, 0.5, -57.0, 6.0)
      context.waitTicks(60) // The name of the item disappears
      waitFor("Lamp") { it.level().getBlockState(BlockPos(-2, -60, 3)).getValue(BlockStateProperties.LIT) }
      // While a laser is on its way, and the modules on our manipulators face us
      context.waitFor({ mc ->
        mc.level!!.gameTime % 180 in 60..120 && mc.level!!.entitiesForRendering().any { it is LaserEntity && it.x in -1.0..3.0 }
      }, 600)
      picture("dashboard", width = 1536, height = 864) {
        canvas(470, 42, 0xFFFFFF, "middle of the radar")
      }
      resize(WIDTH_PX, HEIGHT_PX)
    }

    private fun scanner() {
      command(
        "fill -8 -60 5 8 -54 10 stone", "setblock -3 -58 6 diamond_ore", "setblock 0 -57 7 gold_ore",
        "setblock 2 -59 6 redstone_ore", "fill 4 -57 7 5 -56 7 coal_ore", "setblock -5 -56 7 emerald_ore",
        "setblock -1 -60 6 lapis_ore", "item replace entity @a weapon.mainhand with plethora:module_scanner"
      )
      context.waitTicks(25)
      picture("pages/scanner", 0, 0, WIDTH_PX, HEIGHT_PX - 48) // Without the hotbar
    }

    private fun sensor() {
      command(
        "fill -8 -60 5 8 -57 5 stone_bricks", "summon cow -3 -60 8 {NoAI:1b}", "summon creeper 1 -60 7 {NoAI:1b}",
        "summon sheep 4 -60 9 {NoAI:1b}", "summon zombie -1 -60 11 {NoAI:1b}",
        "item replace entity @a weapon.mainhand with plethora:module_sensor"
      )
      context.waitTicks(25)
      picture("pages/sensor", 0, 0, WIDTH_PX, HEIGHT_PX - 48)
    }

    private fun glasses() {
      wearComputer("clock", 5 to ModItems.GLASSES_MODULE)
      runProgram("clock")
      closeScreen()
      command("time set 6000") // It is 12:00
      context.waitTicks(15)
      picture("pages/glasses", 256, 0, 512, 128) {
        canvas(233, 8, 0x101010, "background", tolerance = 60)
        canvas(232, 22, 0xFFC020, "part of the day which is left")
        canvas(280, 22, 0x404040, "part of the day which is over")
      }
    }

    private fun keyboard() {
      wearComputer("stopwatch", 5 to ModItems.GLASSES_MODULE, 6 to ModItems.KEYBOARD_MODULE)
      runProgram("stopwatch")
      closeScreen()
      // The exact pixels of our text, as anything behind it can move
      fun pixels(colour: Int) = capture("keyboard_text").use { image ->
        (0 until 100 * 50).filter { image.getPixel(it % 100, it / 100) and 0xFFFFFF == colour }
      }
      check(pixels(0xFFFFFF).size > 20) { "Stopwatch is not white before starting" }

      input.pressKey(InputConstants.KEY_K)
      context.waitTicks(50)
      check(pixels(0x80FF80).size > 20) { "Stopwatch is not green while running" }
      picture("pages/keyboard", 0, 0, 320, 100)

      input.pressKey(InputConstants.KEY_K)
      context.waitTicks(10)
      check(pixels(0x80FF80).isEmpty()) { "Stopwatch has not stopped" }
      val stopped = pixels(0xFFFFFF)
      context.waitTicks(20)
      check(stopped == pixels(0xFFFFFF)) { "Stopwatch is still running" }
    }

    private fun neuralConnector() {
      wearComputer(
        "whats_inside", 0 to ModRegistry.Items.SPEAKER.get(), 5 to ModItems.SCANNER_MODULE, 6 to ModItems.GLASSES_MODULE
      )
      runProgram("whats_inside")
      screenPicture("pages/neural-connector")
      closeScreen()
    }

    private fun neuralInterface() {
      wearComputer(
        "low_health", 0 to ModRegistry.Items.SPEAKER.get(), 5 to ModItems.INTROSPECTION_MODULE, 6 to ModItems.SENSOR_MODULE
      )
      runProgram("low_health")
      val (x, y) = onClient { mc ->
        val button = mc.gui.screen()!!.children().filterIsInstance<ViewSwapButton>().single()
        button.x + 8 to button.y + 8
      }
      click(x, y)
      moveTo(0, 0)
      screenPicture("pages/neural-interface-screen")
      closeScreen()

      context.runOnClient<RuntimeException> { it.options.cameraType = CameraType.THIRD_PERSON_FRONT }
      command("tp @a 0.5 -60 0.5 -30 4")
      context.waitTicks(10)
      worldPicture("neural-interface", 40)
      context.runOnClient<RuntimeException> { it.options.cameraType = CameraType.FIRST_PERSON }
    }

    private fun kinetic() {
      command("summon sheep 1.5 -60 4.5 {NoAI:1b,Rotation:[90f,0f],Color:3b}")
      val turtle = BlockPos(0, -60, 4)
      placeComputer(
        "computercraft:turtle_advanced[facing=east]{LeftUpgrade:{id:\"plethora:kinetic\"}," +
          "Items:[{Slot:0b,id:\"minecraft:shears\",count:1}]}", turtle, newComputer("wool_farm", startup = "shell.run('wool_farm')")
      )
      waitFor("Shearing") { player -> player.level().getEntitiesOfClass(Sheep::class.java, player.boundingBox.inflate(10.0)).any { it.isSheared } }
      context.waitTicks(10)
      camera(1.6, -60.0, 0.9, 1.0, -59.0, 4.5)
      worldPicture("kinetic")
    }

    /** Monitors only become a single screen when placed by a player. */
    private fun placeMonitors(positions: Iterable<BlockPos>) = onPlayer { player ->
      for (pos in positions) {
        val state = ModRegistry.Blocks.MONITOR_ADVANCED.get().defaultBlockState()
        player.level().setBlockAndUpdate(pos, state)
        state.block.setPlacedBy(player.level(), pos, state, player, ItemStack(ModRegistry.Items.MONITOR_ADVANCED.get()))
      }
    }

    /** Place a computer at (0, -60, 4) which shows a program on a monitor above it. */
    private fun monitorComputer(program: String) {
      placeMonitors((-1..1).map { BlockPos(it, -59, 4) })
      placeComputer(
        "computercraft:computer_advanced[facing=north]", BlockPos(0, -60, 4),
        newComputer(program, startup = "peripheral.find('monitor').setTextScale(1)\nshell.run('monitor', peripheral.getName(peripheral.find('monitor')), '$program')")
      )
    }

    /** Let a computer at (-6, -60, 4) run a program, and remember everything it prints. */
    private fun printingComputer(program: String): (String) -> Boolean {
      val id = newComputer(program, startup = """
        local print_ = print
        _G.print = function(text) test.put("said " .. text, true) return print_(text) end
        shell.run("$program")
      """.trimIndent())
      placeComputer("computercraft:computer_advanced[facing=north]", BlockPos(-6, -60, 4), id)
      return { TestApi.states[id]!!.values.containsKey("said $it") }
    }

    private fun clock() {
      val manipulator = "plethora:manipulator_mark_1[facing=down]{type:0,Items:[{Slot:0b,id:\"minecraft:clock\",count:1}]}"
      command("time set 54000", "setblock 1 -60 4 $manipulator", "setblock -5 -60 4 $manipulator")
      monitorComputer("bedtime")
      val said = printingComputer("bedtime")
      waitFor("Good morning") { said("Good morning, it is day 2") }
      command("time set 60600")
      waitFor("Time for bed") { said("Time for bed!") }
      context.waitTicks(30)
      camera(0.2, -59.4, -0.4, 0.5, -59.1, 4.5)
      worldPicture("clock")
      command("time set noon")
    }

    private fun daylightSensor() {
      command("setblock 1 -60 4 daylight_detector", "setblock -5 -60 4 daylight_detector")
      monitorComputer("weather_station")
      val said = printingComputer("weather_station")
      waitFor("Clear weather") { said("Weather: clear") && said("Light from the sky: 15") && said("Light from blocks: 0") }
      command("time set 18000")
      waitFor("Night") { said("Light from the sky: 4") && said("Watch out for monsters!") }
      command("time set noon", "weather thunder")
      waitFor("Thunder", 300) { said("Weather: thunder") }
      context.waitTicks(30)
      camera(0.2, -59.4, -0.4, 0.5, -59.1, 4.5)
      worldPicture("daylight-detector")
      command("weather clear")
    }

    private fun noteBlock() {
      val heard = java.util.concurrent.ConcurrentLinkedQueue<String>()
      val listener = net.minecraft.client.sounds.SoundEventListener { sound, _, _ ->
        if (sound.identifier.path == "block.note_block.harp") heard += "%.2f".format(java.util.Locale.ROOT, sound.pitch)
      }
      onClient { it.soundManager.addListener(listener) }
      try {
        command("setblock 1 -60 4 note_block")
        context.waitTicks(100) // Until the rain has stopped
        camera(0.2, -59.7, 0.4, 0.9, -59.0, 4.5)
        placeComputer(
          "computercraft:computer_advanced[facing=north]", BlockPos(0, -60, 4),
          newComputer("ode_to_joy", startup = "sleep(1) shell.run('ode_to_joy') test.put('done', true)")
        )
        zoomed(45) {
          waitFor("First notes", 200) { heard.size >= 5 }
          context.waitTicks(2) // The notes above the block are only visible for a moment
          picture("pages/note-block", 128, 72, 768, 432)
        }
        waitFor("All notes", 400) { heard.size >= 30 }
        // E E F G G F E D, as pitches
        checkEquals(listOf(10, 10, 11, 13, 13, 11, 10, 8).map { "%.2f".format(java.util.Locale.ROOT, Math.pow(2.0, (it - 12) / 12.0)) }, heard.take(8), "melody")
      } finally {
        onClient { it.soundManager.removeListener(listener) }
      }
    }

    private fun manipulatorMark1() {
      command("fill -3 -61 5 3 -61 5 farmland[moisture=7]")
      for ((i, age) in listOf(7, 3, 7, 7, 5, 7, 2).withIndex()) command("setblock ${i - 3} -60 5 wheat[age=$age]")
      command("setblock 1 -60 4 plethora:manipulator_mark_1[facing=down]{type:0,${items("scanner")}}")
      monitorComputer("crop_watch")
      context.waitTicks(60)
      camera(0.2, -59.4, -0.4, 0.5, -59.1, 4.5)
      worldPicture("manipulator-mark-1")
    }

    private fun manipulatorMark2() {
      command(
        "setblock 0 -60 4 computercraft:computer_advanced[facing=north]",
        "setblock 1 -60 4 plethora:manipulator_mark_2[facing=down]{type:1," +
          "${items("scanner", "sensor", "introspection", "laser", "scanner")}}"
      )
      context.waitTicks(20)
      camera(1.4, -59.6, 1.3, 1.0, -59.2, 4.5)
      worldPicture("manipulator-mark-2")
    }

    /** Shoot ores inside a wall, with exactly the same program as in our documentation. */
    private fun laser() {
      command(
        "fill -2 -60 11 9 -56 14 stone",
        "setblock 3 -58 11 diamond_ore", "setblock 1 -59 11 gold_ore", "setblock 5 -59 12 iron_ore",
        "setblock 2 -60 4 plethora:manipulator_mark_2[facing=down]{type:1,${items("scanner", "laser")}}"
      )
      val ores = listOf(BlockPos(3, -58, 11), BlockPos(1, -59, 11), BlockPos(5, -59, 12))
      placeComputer(
        "computercraft:computer_advanced[facing=north]", BlockPos(3, -60, 4), newComputer("ore_blaster", startup = "shell.run('ore_blaster')")
      )
      camera(-3.0, -58.8, 0.5, 2.2, -59.0, 8.0)
      zoomed(60) {
        // Take the picture while a laser is on its way
        context.waitFor({ mc -> mc.level!!.entitiesForRendering().any { it is LaserEntity && it.tickCount >= 2 } }, 400)
        picture("pages/laser", 128, 72, 768, 432)
      }

      waitFor("Shooting all ores", 400) { player -> ores.all { player.level().getBlockState(it).isAir } }
    }

    private fun redstoneIntegrator() {
      val integrator = BlockPos(1, -60, 4)
      command(
        "setblock 1 -60 4 plethora:redstone_integrator",
        "setblock 1 -60 3 redstone_lamp", "setblock 2 -60 4 redstone_lamp", "setblock 1 -60 5 redstone_lamp",
        "setblock 1 -59 4 stone", "setblock 1 -58 4 lever[face=floor,facing=north,powered=true]"
      )
      placeComputer(
        "computercraft:computer_advanced[facing=north]", integrator.west(), newComputer("traffic_light", startup = "shell.run('traffic_light')")
      )
      val lamps = listOf(integrator.north(), integrator.south(), integrator.east())
      fun lit(player: ServerPlayer) = lamps.filter { player.level().getBlockState(it).getValue(BlockStateProperties.LIT) }
      waitFor("First lamp") { lit(it) == listOf(integrator.north()) }
      context.waitTicks(10)
      camera(-1.0, -57.9, 0.9, 1.4, -59.2, 4.4)
      worldPicture("redstone-integrator")
      waitFor("Second lamp") { lit(it) == listOf(integrator.south()) }
    }

    // endregion
  }

  companion object {
    /** The colour of a slot, as in all inventories. */
    private const val SLOT = 0xFF8B8B8B.toInt()

    /** The size of the window for most pictures. The canvas is exactly half as large, so its text is sharp. */
    private const val WIDTH_PX = 1024
    private const val HEIGHT_PX = 576

    /** How far our scenery goes. */
    private const val SCENERY = 56
    private val FLOWERS = arrayOf(Blocks.POPPY, Blocks.DANDELION, Blocks.OXEYE_DAISY, Blocks.CORNFLOWER, Blocks.AZURE_BLUET)

    private fun field(name: String) = AbstractContainerScreen::class.java.getDeclaredField(name).apply { isAccessible = true }
    private val LEFT = field("leftPos")
    private val TOP = field("topPos")
    private val WIDTH = field("imageWidth")
    private val HEIGHT = field("imageHeight")
  }
}
