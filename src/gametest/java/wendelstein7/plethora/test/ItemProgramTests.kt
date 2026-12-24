package wendelstein7.plethora.test

import dan200.computercraft.shared.ModRegistry
import dan200.computercraft.shared.turtle.blocks.TurtleBlockEntity
import wendelstein7.plethora.gameplay.modules.BoundPlayer
import wendelstein7.plethora.gameplay.registry.ModDataComponents
import wendelstein7.plethora.gameplay.registry.Registration.ModBlocks
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import net.fabricmc.fabric.api.gametest.v1.GameTest
import net.minecraft.core.BlockPos
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.network.chat.Component
import net.minecraft.tags.ItemTags
import net.minecraft.world.entity.EntityTypes
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.GameType
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.RedstoneLampBlock
import net.minecraft.world.level.block.entity.ChestBlockEntity
import net.minecraft.world.level.block.state.properties.AttachFace
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.phys.Vec3

/**
 * Runs the sample program of each item in the documentation.
 *
 * Those which draw something, or use the keyboard, are part of the client tests instead.
 */
class ItemProgramTests {
  /** One of our examples. Anything it prints is kept, so we can check that as well. */
  private fun example(name: String) = """
    local lines = {}
    local function print(...)
      lines[#lines + 1] = table.concat({ ... }, "\t")
      test.put("output", table.concat(lines, "\n"))
    end
    ${script("examples/$name")}
  """.trimIndent()

  private val ScriptState.output get() = values["output"]?.toString().orEmpty()

  private fun GameTestHelper.checkOutput(script: ScriptState, vararg lines: String) {
    val missing = lines.toSet() - script.output.lines().toSet()
    check(missing.isEmpty(), "Program did not print $missing, but: ${script.output}")
  }

  /** Succeed once the checks pass. Most examples keep running, so don't wait for them to finish. */
  private fun GameTestHelper.succeedWhileRunning(script: ScriptState, checks: () -> Unit) = succeedWhen {
    script.error?.let { throw assertionException(Component.literal("Program failed: $it")) }
    checks()
    script.finished = true // Tests run slower while there are programs running
  }

  @GameTest(maxTicks = 300)
  fun nearestOre(helper: GameTestHelper) = with(helper) {
    placeFloor()
    // This program should work with everything a scanner fits in
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_1, ModItems.SCANNER_MODULE)
    val manipulator = placeComputer(COMPUTER, example("nearest_ore"))
    val turtle = placeTurtle(BlockPos(2, 1, 6), "turtle.equipLeft()\n" + example("nearest_ore")) {
      it.setItem(0, ItemStack(ModItems.SCANNER_MODULE))
    }
    val worn = wear(example("nearest_ore"), 5 to ItemStack(ModItems.SCANNER_MODULE))
    worn.first.player.snapTo(absoluteVec(Vec3(6.5, 1.0, 4.5)), 0f, 0f)
    setBlock(BlockPos(3, 2, 4), Blocks.DEEPSLATE_DIAMOND_ORE)

    succeedAfter(manipulator, turtle, worn.second) {
      checkOutput(manipulator, "Found minecraft:deepslate_diamond_ore", "1 east", "1 up", "2 south")
      checkOutput(turtle, "Found minecraft:deepslate_diamond_ore", "1 east", "1 up", "2 north")
      checkEquals("Found minecraft:deepslate_diamond_ore\n3 west", worn.second.output, "Output of the neural interface")
      worn.first.remove()
    }
  }

  @GameTest(maxTicks = 300)
  fun doorbell(helper: GameTestHelper) = with(helper) {
    placeFloor()
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_1, ModItems.SENSOR_MODULE)
    val script = placeComputer(COMPUTER, example("doorbell"))
    val cow = spawnWithNoFreeWill(EntityTypes.COW, BlockPos(4, 1, 4))
    spawnItem(Items.APPLE, BlockPos(4, 1, 2))
    onSignal(script, "output", 20) {
      checkOutput(script, "Cow is here")
      check("Cow has left" !in script.output, "Cow has not left yet")
      cow.discard()
    }
    succeedWhileRunning(script) {
      checkOutput(script, "Cow has left")
      check("Apple" !in script.output, "Items should be ignored")
    }
  }

  @GameTest(maxTicks = 300)
  fun restock(helper: GameTestHelper) = with(helper) {
    val player = makeMockServerPlayerInLevel()
    player.setGameMode(GameType.SURVIVAL)
    with(player.inventory) {
      setItem(0, ItemStack(Items.DIAMOND_SWORD))
      setItem(4, ItemStack(Items.TORCH, 5))
      setItem(20, ItemStack(Items.COBBLESTONE, 64))
      setItem(21, ItemStack(Items.DIRT, 3))
    }
    val module = ItemStack(ModItems.INTROSPECTION_MODULE)
    module.set(ModDataComponents.BOUND_PLAYER, BoundPlayer.of(player.gameProfile))
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_1, listOf(module))
    setBlock(COMPUTER.above(), Blocks.CHEST)
    val chest = getBlockEntity(COMPUTER.above(), ChestBlockEntity::class.java)
    chest.setItem(3, ItemStack(Items.TORCH, 20))
    chest.setItem(4, ItemStack(Items.TORCH, 20))

    succeedWhileRunning(placeComputer(COMPUTER, example("restock"))) {
      checkEquals(32, player.inventory.countItem(Items.TORCH), "Torches")
      checkEquals(13, chest.countItem(Items.TORCH), "Torches in the chest")
      checkEquals(64, chest.countItem(Items.COBBLESTONE), "Cobblestone in the chest")
      checkEquals(3, chest.countItem(Items.DIRT), "Dirt in the chest")
      checkEquals(1, player.inventory.countItem(Items.DIAMOND_SWORD), "Swords")
      level.server.playerList.remove(player)
    }
  }

  @GameTest(maxTicks = 1200)
  fun laserDrill(helper: GameTestHelper) = with(helper) {
    placeFloor()
    for (pos in BlockPos.betweenClosed(1, 1, 2, 3, 3, 6)) setBlock(pos, Blocks.STONE)
    for (pos in BlockPos.betweenClosed(1, 1, 7, 3, 3, 7)) setBlock(pos, Blocks.BEDROCK) // Protects other tests
    setBlock(BlockPos(2, 1, 5), Blocks.IRON_ORE)

    val start = BlockPos(2, 1, 1)
    val code = example("laser_drill").replace("LENGTH = 8", "LENGTH = 5")
    val script = placeTurtle(start, "turtle.equipLeft()\n$code") { it.setItem(0, ItemStack(ModItems.LASER_MODULE)) }
    succeedAfter(script) {
      checkOutput(script, "Dug 5 blocks")
      val turtle = getBlockEntity(start.south(5), TurtleBlockEntity::class.java)
      checkEquals(4, turtle.count(Items.COBBLESTONE), "Cobblestone")
      checkEquals(1, turtle.count(Items.RAW_IRON), "Iron")
    }
  }

  @GameTest(maxTicks = 400)
  fun woolFarm(helper: GameTestHelper) = with(helper) {
    placeFloor()
    val pos = BlockPos(3, 1, 3)
    // Shut the sheep in as we recommend. Wool regularly jumps over a single block.
    for (side in listOf(pos.south().east(), pos.south().west(), pos.south(2))) {
      setBlock(side, Blocks.GLASS)
      setBlock(side.above(), Blocks.GLASS)
    }
    setBlock(pos.above(), Blocks.GLASS)
    val sheep = spawnWithNoFreeWill(EntityTypes.SHEEP, pos.south())
    val script = placeTurtle(pos, "turtle.select(2) turtle.equipLeft()\n" + example("wool_farm")) {
      it.setItem(0, ItemStack(Items.SHEARS))
      it.setItem(1, ItemStack(ModItems.KINETIC_MODULE))
    }
    succeedWhileRunning(script) {
      checkEquals("Got some wool", script.output, "Output")
      check(sheep.isSheared, "Sheep is not sheared")
      val turtle = getBlockEntity(pos, TurtleBlockEntity::class.java)
      check((0 until turtle.containerSize).any { turtle.getItem(it).`is`(ItemTags.WOOL) }, "There is no wool")
      checkEquals(1, turtle.count(Items.SHEARS), "Shears")
    }
  }

  @GameTest(maxTicks = 300)
  fun whatsInside(helper: GameTestHelper) = with(helper) {
    val run = wear(
      example("whats_inside"), 0 to ItemStack(ModRegistry.Items.SPEAKER.get()), 5 to ItemStack(ModItems.SCANNER_MODULE)
    )
    succeedAfter(run) {
      checkOutput(
        run.second, "module: plethora:scanner",
        "Methods: filterModules, getBlockMeta, getDocs, hasModule, listModules, scan"
      )
      check(Regex("""\w+: speaker""") in run.second.output, "Speaker is missing: ${run.second.output}")
    }
  }

  @GameTest(maxTicks = 300)
  fun whatsInsideEmpty(helper: GameTestHelper) = with(helper) {
    val run = wear(example("whats_inside"))
    succeedAfter(run) { check("There are no modules" in run.second.output, "Wrong output: ${run.second.output}") }
  }

  @GameTest(maxTicks = 400)
  fun lowHealth(helper: GameTestHelper) = with(helper) {
    val play = "speaker.playNote(\"bell\", 3, 24 - health)"
    val code = example("low_health")
    check(play in code, "Program has changed, so update this test")
    val run = wear(
      code.replace(play, "test.put('played', $play)"),
      1 to ItemStack(ModRegistry.Items.SPEAKER.get()),
      5 to ItemStack(ModItems.INTROSPECTION_MODULE), 6 to ItemStack(ModItems.SENSOR_MODULE)
    )
    val (wearer, script) = run
    runAfterDelay(60) {
      check(script.output.isEmpty(), "There should be no warning yet: ${script.output}")
      wearer.player.health = 5f
    }
    runAfterDelay(120) {
      checkEquals(null, script.error, "Error")
      checkEquals("Careful, you only have 2.5 hearts left!", script.output, "Output") // Only once
      checkEquals(true, script.values["played"], "Played a sound")
      wearer.remove()
      script.finished = true
      succeed()
    }
  }

  @GameTest(maxTicks = 300)
  fun cropWatch(helper: GameTestHelper) = with(helper) {
    placeFloor()
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_1, ModItems.SCANNER_MODULE)
    // Other tests nearby may have wheat, but none of them have beetroots
    for ((x, age) in listOf(3, 1, 3, 0).withIndex()) {
      setBlock(BlockPos(2 + x, 0, 5), Blocks.FARMLAND)
      setBlock(BlockPos(2 + x, 1, 5), Blocks.BEETROOTS.defaultBlockState().setValue(BlockStateProperties.AGE_3, age))
    }
    val script = placeComputer(COMPUTER, example("crop_watch"))
    succeedWhileRunning(script) { checkOutput(script, "beetroots: 2 of 4 are ripe") }
  }

  @GameTest(maxTicks = 600)
  fun oreBlaster(helper: GameTestHelper) = with(helper) {
    placeFloor()
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_2, ModItems.SCANNER_MODULE, ModItems.LASER_MODULE)
    val ores = listOf(BlockPos(5, 1, 2), BlockPos(4, 3, 5))
    for (pos in BlockPos.betweenClosed(4, 1, 1, 6, 3, 6)) setBlock(pos, Blocks.STONE)
    for (pos in ores) setBlock(pos, Blocks.NETHER_GOLD_ORE)
    for (pos in BlockPos.betweenClosed(7, 1, 0, 7, 6, 7)) setBlock(pos, Blocks.BEDROCK)
    for (pos in BlockPos.betweenClosed(0, 1, 7, 7, 6, 7)) setBlock(pos, Blocks.BEDROCK)

    // Leave the ores of other tests alone
    val code = example("ore_blaster").replace("\"_ore$\"", "\"nether_gold_ore$\"")
    val script = placeComputer(COMPUTER, code)
    succeedAfter(script) {
      checkEquals("Got minecraft:nether_gold_ore\nGot minecraft:nether_gold_ore", script.output, "Output")
      for (pos in ores) assertBlockPresent(Blocks.AIR, pos)
      assertItemEntityPresent(Items.GOLD_NUGGET)
      assertBlockPresent(ModBlocks.MANIPULATOR_MARK_2, MANIPULATOR)
    }
  }

  @GameTest(maxTicks = 400)
  fun trafficLight(helper: GameTestHelper) = with(helper) {
    val integrator = BlockPos(3, 1, 3)
    val lamps = mapOf("red" to integrator.north(), "yellow" to integrator.east(), "green" to integrator.south())
    setBlock(integrator, ModBlocks.REDSTONE_INTEGRATOR)
    lamps.values.forEach { setBlock(it, Blocks.REDSTONE_LAMP) }
    setBlock(integrator.above(), Blocks.STONE)
    val lever = integrator.above(2)
    setBlock(lever, Blocks.LEVER.defaultBlockState().setValue(BlockStateProperties.ATTACH_FACE, AttachFace.FLOOR))
    val script = placeComputer(integrator.west(), example("traffic_light"))

    fun lit() = lamps.filterValues { getBlockState(it).getValue(RedstoneLampBlock.LIT) }.keys.toList()
    val seen = mutableListOf<List<String>>()
    onEachTick { if (lit() != seen.lastOrNull()) seen += lit() }
    runAfterDelay(40) {
      checkEquals(listOf(emptyList<String>()), seen, "Lamps before turning it on")
      useBlock(lever)
    }
    runAfterDelay(170) { useBlock(lever) } // Turn it off during the last step
    runAfterDelay(260) {
      checkEquals(null, script.error, "Error")
      // Lamps take a moment to turn off, so there may be two at the same time
      val single = seen.filter { it.size <= 1 }
      checkEquals(listOf(emptyList(), listOf("red"), listOf("green"), listOf("yellow"), emptyList()), single, "Lamps")
      script.finished = true
      succeed()
    }
  }

  companion object {
    private val MANIPULATOR = BlockPos(2, 1, 2)
    private val COMPUTER = BlockPos(1, 1, 2)
  }
}
