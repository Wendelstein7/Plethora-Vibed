package wendelstein7.plethora.test

import wendelstein7.plethora.Plethora
import wendelstein7.plethora.api.converter.IConverterExcludeMethod
import wendelstein7.plethora.core.MethodRegistry
import wendelstein7.plethora.gameplay.registry.ModDataComponents
import wendelstein7.plethora.gameplay.registry.Registration.ModBlocks
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import net.fabricmc.fabric.api.gametest.v1.GameTest
import net.minecraft.core.BlockPos
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.Blocks
import java.util.UUID

/** Checks all methods and metadata we provide, including what they do with invalid arguments. */
class LuaApiTests {
  /** Checks how our methods are registered, and which names their costs have in the settings. */
  @GameTest
  fun registration(helper: GameTestHelper) = with(helper) {
    for (method in MethodRegistry.instance.all.filter { it.target == Any::class.java }) {
      check(method.method.has(IConverterExcludeMethod::class.java), "${method.regName} would hide the original object")
    }

    val costs = Plethora.config.costSystem.baseCosts.keys
    check("plethora:scanner:scan" in costs, "There is no setting for the cost of scan()")
    check("plethora:scanner:sense" !in costs, "The setting for the cost of scan() has its old name")
    succeed()
  }

  @GameTest(maxTicks = 400)
  fun canvas2d(helper: GameTestHelper) = with(helper) {
    succeedAfter(wear(script("canvas_2d"), 5 to ItemStack(ModItems.GLASSES_MODULE)))
  }

  @GameTest(maxTicks = 400)
  fun canvas3d(helper: GameTestHelper) = with(helper) {
    succeedAfter(wear(script("canvas_3d"), 5 to ItemStack(ModItems.GLASSES_MODULE)))
  }

  @GameTest(maxTicks = 300)
  fun items(helper: GameTestHelper) = with(helper) {
    val items = ItemExamples.ALL
    setBlock(COMPUTER.north(), Blocks.BARREL)
    setBlock(COMPUTER.south(), Blocks.CHEST)
    items.values.forEachIndexed { slot, item ->
      val container = if (slot < 27) COMPUTER.north() else COMPUTER.south()
      command("item replace block ~${container.x} ~${container.y} ~${container.z} container.${slot % 27} with $item")
    }

    val slots = items.keys.withIndex().joinToString { (slot, name) -> "$name = ${slot + 1}" }
    succeedAfter(placeComputer(COMPUTER, "local items = { $slots }\n${script("items")}"))
  }

  @GameTest(maxTicks = 300)
  fun entities(helper: GameTestHelper) = with(helper) {
    val ids = listOf("zombie", "chicken", "sheep", "item").associateWith { UUID.randomUUID() }
    fun id(name: String) = ids[name]!!.let { id ->
      fun int(value: Long) = "${(value shr 32).toInt()},${value.toInt()}"
      "UUID:[I;${int(id.mostSignificantBits)},${int(id.leastSignificantBits)}],NoGravity:1b"
    }

    command(
      """
      summon chicken ~2.5 ~1 ~5.5 {${id("chicken")},NoAI:1b,Passengers:[{id:"zombie_villager",${id("zombie")},NoAI:1b,
      IsBaby:1b,CustomName:"Bob",active_effects:[{id:"glowing",duration:10000}],equipment:{head:{id:"diamond_helmet"},
      mainhand:{id:"iron_sword"}}}]}
      """.trimIndent().replace("\n", "")
    )
    val pool = BlockPos(5, 1, 5)
    for (pos in listOf(pool.below(), pool.north(), pool.south(), pool.east(), pool.west())) setBlock(pos, Blocks.GLASS)
    setBlock(pool, Blocks.WATER)
    command("summon sheep ~5.5 ~1 ~5.5 {${id("sheep")},NoAI:1b,Color:3b,Health:3f,Rotation:[90f,-45f]}")
    command("summon item ~5.5 ~1.5 ~2.5 {${id("item")},Item:{id:\"cooked_beef\",count:5},PickupDelay:32767}")

    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_1, ModItems.SENSOR_MODULE)
    val table = ids.entries.joinToString { (name, id) -> "$name = \"$id\"" }
    val script = placeComputer(COMPUTER, "local ids = { $table }\n${script("entities")}")
    onEachTick { if (script.values.containsKey("remove")) level.getEntity(ids["item"]!!)?.discard() }
    succeedAfter(script)
  }

  @GameTest(maxTicks = 300)
  fun blocks(helper: GameTestHelper) = with(helper) {
    placeManipulator(
      MANIPULATOR, ModBlocks.MANIPULATOR_MARK_2, ModItems.SCANNER_MODULE, ModItems.SENSOR_MODULE, ModItems.LASER_MODULE
    )
    command("setblock ~3 ~1 ~2 oak_sign[rotation=8]{front_text:{messages:[\"Hello\",\"\",\"\",\"\"]},back_text:{messages:[\"Back\",\"\",\"\",\"\"]}}")
    command("setblock ~4 ~1 ~2 beehive[honey_level=3]{bees:[{entity_data:{id:\"bee\"},ticks_in_hive:0,min_ticks_in_hive:100000}]}")
    setBlock(BlockPos(5, 1, 2), Blocks.BEDROCK)
    setBlock(BlockPos(6, 0, 2), Blocks.STONE)
    setBlock(BlockPos(7, 1, 2), Blocks.REDSTONE_BLOCK)
    setBlock(BlockPos(6, 1, 2), Blocks.REDSTONE_WIRE)
    succeedAfter(placeComputer(COMPUTER, script("blocks")))
  }

  /** The module with the longest range is used, no matter where it is. */
  @GameTest(maxTicks = 200)
  fun longestRange(helper: GameTestHelper) = with(helper) {
    fun scanner(level: Int) = ItemStack(ModItems.SCANNER_MODULE).also { it.set(ModDataComponents.MODULE_LEVEL, level) }
    val scripts = listOf(listOf(2, 0, 1), listOf(0, 1, 2)).mapIndexed { i, levels ->
      placeManipulator(BlockPos(1, 1, 1 + i * 3), ModBlocks.MANIPULATOR_MARK_2, levels.map(::scanner))
      placeComputer(BlockPos(2, 1, 1 + i * 3), """
        expectError("between -14 and 14", peripheral.find("manipulator").getBlockMeta, 100, 0, 0)
      """)
    }
    succeedAfter(*scripts.toTypedArray())
  }

  @GameTest(maxTicks = 400)
  fun moduleLevels(helper: GameTestHelper) = with(helper) {
    val module = ItemStack(ModItems.SCANNER_MODULE)
    module.set(ModDataComponents.MODULE_LEVEL, 2)
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_1, listOf(module))
    succeedAfter(placeComputer(COMPUTER, script("levels")))
  }

  @GameTest(maxTicks = 300)
  fun dropItems(helper: GameTestHelper) = with(helper) {
    val helmet = if (hasTrinkets) "minecraft:carved_pumpkin" else "plethora:neural_interface"
    val run = wear("local helmet = '$helmet'\n${script("drop")}", 5 to ItemStack(ModItems.INTROSPECTION_MODULE))
    val player = run.first.player
    player.inventory.setItem(0, ItemStack(Items.COBBLESTONE, 64))
    player.inventory.setItem(1, ItemStack(Items.DIAMOND, 3))
    player.inventory.setItem(2, ItemStack(Items.EMERALD, 7))
    player.setItemSlot(EquipmentSlot.FEET, ItemStack(Items.LEATHER_BOOTS))
    if (hasTrinkets) player.setItemSlot(EquipmentSlot.HEAD, ItemStack(Items.CARVED_PUMPKIN))

    succeedAfter(run) {
      val pos = BlockPos(2, 2, 2)
      assertItemEntityCountIs(Items.COBBLESTONE, pos, 4.0, 20)
      assertItemEntityCountIs(Items.DIAMOND, pos, 4.0, 3)
      assertItemEntityCountIs(Items.EMERALD, pos, 4.0, 7)
    }
  }

  companion object {
    private val MANIPULATOR = BlockPos(2, 1, 2)
    private val COMPUTER = BlockPos(1, 1, 2)
  }
}
