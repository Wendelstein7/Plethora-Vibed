package io.sc3.plethora.test

import io.sc3.plethora.gameplay.registry.ModDataComponents
import io.sc3.plethora.gameplay.registry.Registration.ModBlocks
import io.sc3.plethora.gameplay.registry.Registration.ModItems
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
    val printout = (1..21).joinToString(",") { "{text:\"${"Hello".repeat(5)}\",foreground:\"${"f".repeat(25)}\"}" }
    val items = mapOf(
      "pickaxe_wood" to "wooden_pickaxe",
      "pickaxe_stone" to "stone_pickaxe",
      "pickaxe_copper" to "copper_pickaxe",
      "pickaxe_iron" to "iron_pickaxe",
      "pickaxe_gold" to "golden_pickaxe",
      "pickaxe_diamond" to "diamond_pickaxe",
      "pickaxe_netherite" to "netherite_pickaxe",
      "chainmail" to "chainmail_leggings",
      "elytra" to "elytra",
      "shield" to "shield",
      "dyed" to "leather_helmet[dyed_color=255]",
      "written_book" to "written_book[written_book_content={title:\"Title\",author:\"Someone\",generation:1,pages:[\"First page\",\"Second\"]}]",
      "writable_book" to "writable_book[writable_book_content={pages:[\"a\",\"b\"]}]",
      "empty_book" to "writable_book",
      "splash_healing" to "splash_potion[potion_contents={potion:\"healing\"}]",
      "lingering" to "lingering_potion[potion_contents={potion:\"poison\"}]",
      "custom_potion" to "potion[potion_contents={custom_effects:[{id:\"speed\",amplifier:2,duration:400}]}]",
      "water" to "potion[potion_contents={potion:\"water\"}]",
      "golden_apple" to "golden_apple",
      "stone" to "stone",
      "banner" to "white_banner[banner_patterns=[{pattern:\"creeper\",color:\"lime\"},{pattern:\"gradient\",color:\"red\"}]]",
      "plain_banner" to "red_banner",
      "disc" to "music_disc_cat",
      "disk" to "computercraft:disk[custom_name=\"Backup\",computercraft:disk_id=3]",
      "computer" to "computercraft:computer_advanced[custom_name=\"Server\",computercraft:computer_id=12]",
      "turtle" to "computercraft:turtle_normal[computercraft:fuel=123,dyed_color=65280," +
        "computercraft:left_turtle_upgrade={id:\"minecraft:diamond_pickaxe\"}," +
        "computercraft:right_turtle_upgrade={id:\"plethora:scanner\"}]",
      "pocket" to "computercraft:pocket_computer_normal[computercraft:back_pocket_upgrade={id:\"plethora:sensor\"}]",
      "printout" to "computercraft:printed_page[computercraft:printout={title:\"Report\",lines:[$printout]}]",
      "bound" to "plethora:module_introspection[plethora:bound_player=" +
        "{id:[I;110787060,1156138790,-1514210135,238594805],name:\"Notch\"}]",
      "unbound" to "plethora:module_introspection",
      "arrow" to "tipped_arrow[potion_contents={potion:\"poison\"}]",
      "blue_shield" to "shield[base_color=\"blue\"]",
      "compass" to "compass[lodestone_tracker={}]",
      "named" to "golden_sword[custom_name=\"Excalibur\"]",
    )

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

  @GameTest(maxTicks = 400)
  fun moduleLevels(helper: GameTestHelper) = with(helper) {
    val module = ItemStack(ModItems.SCANNER_MODULE)
    module.set(ModDataComponents.MODULE_LEVEL, 2)
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_1, listOf(module))
    succeedAfter(placeComputer(COMPUTER, script("levels")))
  }

  @GameTest(maxTicks = 300)
  fun dropItems(helper: GameTestHelper) = with(helper) {
    val run = wear(script("drop"), 5 to ItemStack(ModItems.INTROSPECTION_MODULE))
    val player = run.first.player
    player.inventory.setItem(0, ItemStack(Items.COBBLESTONE, 64))
    player.inventory.setItem(1, ItemStack(Items.DIAMOND, 3))
    player.inventory.setItem(2, ItemStack(Items.EMERALD, 7))
    player.setItemSlot(EquipmentSlot.FEET, ItemStack(Items.LEATHER_BOOTS))
    player.setItemSlot(EquipmentSlot.HEAD, ItemStack(Items.CARVED_PUMPKIN))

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
