package wendelstein7.plethora.test

import dan200.computercraft.shared.ModRegistry
import wendelstein7.plethora.gameplay.registry.ModDataComponents
import wendelstein7.plethora.gameplay.registry.Registration.ModBlocks
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import net.fabricmc.fabric.api.gametest.v1.GameTest
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.EntityTypes
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.item.alchemy.Potions
import net.minecraft.world.level.GameType
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.LeverBlock
import net.minecraft.world.level.block.RedstoneWireBlock
import net.minecraft.world.level.block.RedstoneLampBlock
import net.minecraft.world.level.block.entity.ChestBlockEntity
import net.minecraft.world.level.block.state.properties.BlockStateProperties

/** Runs complete programs, which use Plethora in the same way as players would. This includes those in `docs/examples`. */
class ProgramTests {
  @GameTest(maxTicks = 1200)
  fun oreMiner(helper: GameTestHelper) = with(helper) {
    for (pos in BlockPos.betweenClosed(1, 1, 2, 6, 4, 6)) setBlock(pos, Blocks.STONE)
    for (pos in listOf(BlockPos(5, 2, 4), BlockPos(1, 1, 6), BlockPos(4, 4, 5))) setBlock(pos, Blocks.DIAMOND_ORE)

    val home = BlockPos(3, 1, 1)
    succeedAfter(placeTurtle(home, script("ore_miner")) {
      it.setItem(0, ItemStack(ModItems.SCANNER_MODULE))
      it.setItem(1, ItemStack(Items.DIAMOND_PICKAXE))
    }) { assertBlockPresent(ModRegistry.Blocks.TURTLE_ADVANCED.get(), home) }
  }

  @GameTest(maxTicks = 1200)
  fun turret(helper: GameTestHelper) = with(helper) {
    placeFloor()
    setBlock(BlockPos(6, 1, 2), Blocks.STONE)
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_2, ModItems.SENSOR_MODULE, ModItems.LASER_MODULE)
    spawnWithNoFreeWill(EntityTypes.HUSK, BlockPos(2, 1, 6))
    spawnWithNoFreeWill(EntityTypes.HUSK, BlockPos(6, 2, 2))
    val cow = spawnWithNoFreeWill(EntityTypes.COW, BlockPos(6, 1, 6))

    succeedAfter(placeComputer(COMPUTER, script("turret"))) {
      checkEquals(cow.maxHealth, cow.health, "Cow's health")
      assertEntityNotPresent(EntityTypes.HUSK)
    }
  }

  @GameTest(maxTicks = 300)
  fun autoFeeder(helper: GameTestHelper) = with(helper) {
    val run = wear(
      script("auto_feeder"), 5 to ItemStack(ModItems.INTROSPECTION_MODULE), 6 to ItemStack(ModItems.SENSOR_MODULE)
    )
    val player = run.first.player
    player.foodData.foodLevel = 9
    player.inventory.setItem(2, ItemStack(Items.CARROT, 3))
    player.inventory.setItem(4, ItemStack(Items.COBBLESTONE, 3))
    player.inventory.setItem(7, ItemStack(Items.COOKED_BEEF, 2))
    player.inventory.setItem(11, PotionContents.createItemStack(Items.POTION, Potions.STRENGTH))

    succeedAfter(run) {
      checkEquals(1, player.inventory.countItem(Items.COOKED_BEEF), "Steak")
      checkEquals(3, player.inventory.countItem(Items.CARROT), "Carrots")
      checkEquals(17, player.foodData.foodLevel, "Food level")
    }
  }

  /** Sneak and right-click with a module, which binds it to the player. */
  private fun GameTestHelper.bind(player: ServerPlayer, stack: ItemStack): ItemStack {
    player.setItemInHand(InteractionHand.MAIN_HAND, stack)
    player.isShiftKeyDown = true
    player.gameMode.useItem(player, level, stack, InteractionHand.MAIN_HAND)
    player.isShiftKeyDown = false
    return player.getItemInHand(InteractionHand.MAIN_HAND).also { player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY) }
  }

  @GameTest(maxTicks = 1200)
  fun stockKeeper(helper: GameTestHelper) = with(helper) {
    val player = makeMockServerPlayerInLevel()
    player.setGameMode(GameType.SURVIVAL)

    // Binding twice removes the binding again
    var module = bind(player, ItemStack(ModItems.INTROSPECTION_MODULE))
    checkEquals(player.uuid, module.get(ModDataComponents.BOUND_PLAYER)?.id, "Bound player")
    module = bind(player, module)
    check(!module.has(ModDataComponents.BOUND_PLAYER), "Module is still bound")
    module = bind(player, module)

    with(player.inventory) {
      setItem(0, ItemStack(Items.DIAMOND_SWORD))
      setItem(1, ItemStack(Items.COBBLESTONE, 64))
      setItem(20, ItemStack(Items.DIRT, 10))
      setItem(35, ItemStack(Items.BREAD, 2))
    }
    player.enderChestInventory.setItem(3, ItemStack(Items.EMERALD, 3))

    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_1, listOf(module))
    setBlock(COMPUTER.above(), Blocks.CHEST)
    val chest = getBlockEntity(COMPUTER.above(), ChestBlockEntity::class.java)
    chest.setItem(5, ItemStack(Items.BREAD, 32))

    succeedAfter(placeComputer(COMPUTER, script("stock_keeper"))) {
      checkEquals(18, chest.countItem(Items.BREAD), "Bread in chest")
      checkEquals(64, chest.countItem(Items.COBBLESTONE), "Cobblestone in chest")
      checkEquals(10, chest.countItem(Items.DIRT), "Dirt in chest")
      checkEquals(2, chest.countItem(Items.EMERALD), "Emeralds in chest")
      checkEquals(0, player.inventory.countItem(Items.COBBLESTONE), "Cobblestone")
      level.server.playerList.remove(player)
    }
  }

  @GameTest(maxTicks = 400)
  fun redstoneDoor(helper: GameTestHelper) = with(helper) {
    val lamp = MANIPULATOR.south()
    val wire = MANIPULATOR.east()
    setBlock(MANIPULATOR, ModBlocks.REDSTONE_INTEGRATOR)
    setBlock(lamp, Blocks.REDSTONE_LAMP)
    setBlock(wire.below(), Blocks.STONE)
    setBlock(wire, Blocks.REDSTONE_WIRE)
    val script = placeComputer(COMPUTER, script("redstone_door"))

    val seen = mutableSetOf<String>()
    onEachTick {
      fun once(name: String, action: () -> Unit) {
        if (script.values.containsKey(name) && seen.add(name)) action()
      }
      once("press") { setBlock(MANIPULATOR.north(), Blocks.REDSTONE_BLOCK) }
      once("opened") {
        assertBlockProperty(lamp, RedstoneLampBlock.LIT, true)
        setBlock(MANIPULATOR.north(), Blocks.AIR)
      }
      once("closed") { assertBlockProperty(lamp, RedstoneLampBlock.LIT, false) }
      once("dust") { assertBlockProperty(wire, RedstoneWireBlock.POWER, 5) }
    }

    succeedAfter(script) {
      checkEquals(setOf("press", "opened", "closed", "dust"), seen, "Steps")
      // The event contains the name of the integrator
      check(script.values["event"] != "nil", "Event has no name")
    }
  }

  @GameTest(maxTicks = 600)
  fun exampleTurret(helper: GameTestHelper) = with(helper) {
    placeFloor()
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_2, ModItems.SENSOR_MODULE, ModItems.LASER_MODULE)
    val cow = spawnWithNoFreeWill(EntityTypes.COW, BlockPos(6, 1, 2))
    spawnWithNoFreeWill(EntityTypes.HUSK, BlockPos(2, 1, 6))

    val script = placeComputer(COMPUTER, script("examples/turret"))
    succeedWhen {
      assertEntityNotPresent(EntityTypes.HUSK)
      checkEquals(cow.maxHealth, cow.health, "Cow's health")
      script.finished = true // Tests run slower while there are programs running
    }
  }

  @GameTest(maxTicks = 300)
  fun exampleAutoEat(helper: GameTestHelper) = with(helper) {
    val run = wear(
      script("examples/auto_eat"), 5 to ItemStack(ModItems.INTROSPECTION_MODULE), 6 to ItemStack(ModItems.SENSOR_MODULE)
    )
    val player = run.first.player
    player.foodData.foodLevel = 11
    player.inventory.setItem(3, ItemStack(Items.CARROT, 3))
    player.inventory.setItem(7, ItemStack(Items.COOKED_BEEF, 2))

    // Steak restores 8, after which a carrot (3) would be a waste
    runAfterDelay(100) {
      checkEquals(19, player.foodData.foodLevel, "Food level")
      checkEquals(1, player.inventory.countItem(Items.COOKED_BEEF), "Steak")
      checkEquals(3, player.inventory.countItem(Items.CARROT), "Carrots")
      run.first.remove()
      run.second.finished = true
      succeed()
    }
  }

  @GameTest(maxTicks = 400)
  fun exampleSensorDoor(helper: GameTestHelper) = with(helper) {
    placeFloor()
    val door = COMPUTER.north()
    setBlock(COMPUTER, ModBlocks.REDSTONE_INTEGRATOR)
    setBlock(door, Blocks.REDSTONE_LAMP)
    placeManipulator(BlockPos(3, 1, 2), ModBlocks.MANIPULATOR_MARK_1, ModItems.SENSOR_MODULE)

    val player = makeMockServerPlayerInLevel()
    player.setGameMode(GameType.SURVIVAL)
    fun move(z: Double) = player.snapTo(absoluteVec(net.minecraft.world.phys.Vec3(3.5, 1.0, z)), 0f, 0f)
    move(7.9)
    val script = placeComputer(MANIPULATOR, script("examples/sensor_door").replace("Steve", player.gameProfile.name()))

    runAfterDelay(60) {
      assertBlockProperty(door, RedstoneLampBlock.LIT, false)
      move(4.5)
    }
    runAfterDelay(100) {
      assertBlockProperty(door, RedstoneLampBlock.LIT, true)
      move(7.9)
    }
    runAfterDelay(140) {
      assertBlockProperty(door, RedstoneLampBlock.LIT, false)
      script.finished = true
      level.server.playerList.remove(player)
      succeed()
    }
  }

  /** Outputs which are set at the very moment the integrator updates should not be lost. */
  @GameTest(maxTicks = 600)
  fun redstoneRepeater(helper: GameTestHelper) = with(helper) {
    val wire = MANIPULATOR.south()
    setBlock(MANIPULATOR, ModBlocks.REDSTONE_INTEGRATOR)
    setBlock(wire.below(), Blocks.STONE)
    setBlock(wire, Blocks.REDSTONE_WIRE)
    val script = placeComputer(COMPUTER, script("redstone_repeater"))

    var ticks = 0
    var powered = false
    onEachTick {
      if (!script.values.containsKey("start") || script.finished || ticks++ % 5 != 0) return@onEachTick
      if (ticks > 5) assertBlockProperty(wire, RedstoneWireBlock.POWER, if (powered) 15 else 0)
      powered = !powered
      setBlock(MANIPULATOR.north(), if (powered) Blocks.REDSTONE_BLOCK else Blocks.AIR)
    }
    succeedAfter(script)
  }

  @GameTest(maxTicks = 400)
  fun bundledRedstone(helper: GameTestHelper) = with(helper) {
    setBlock(MANIPULATOR, ModBlocks.REDSTONE_INTEGRATOR)
    succeedAfter(placeComputer(COMPUTER, script("bundled")))
  }

  @GameTest(maxTicks = 600)
  fun farmer(helper: GameTestHelper) = with(helper) {
    placeFloor()
    val turtle = BlockPos(3, 1, 3)
    setBlock(turtle.south().below(), Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE, 7))
    // A new plant is too low for the turtle to reach
    setBlock(turtle.south(), Blocks.WHEAT.defaultBlockState().setValue(BlockStateProperties.AGE_7, 4))
    // Keep the harvest within reach
    for (side in listOf(turtle.south().east(), turtle.south().west(), turtle.south(2))) {
      setBlock(side, Blocks.GLASS)
      setBlock(side.above(), Blocks.GLASS)
    }
    setBlock(turtle.above(), Blocks.GLASS)
    setBlock(turtle.west(), Blocks.DIRT)
    spawnWithNoFreeWill(EntityTypes.COW, turtle.north())
    val sheep = spawnWithNoFreeWill(EntityTypes.SHEEP, turtle.east())

    succeedAfter(placeTurtle(turtle, script("farmer")) {
      it.setItem(0, ItemStack(ModItems.KINETIC_MODULE))
      it.setItem(1, ItemStack(Items.BONE_MEAL, 16))
      it.setItem(2, ItemStack(Items.IRON_HOE))
      it.setItem(3, ItemStack(Items.BUCKET))
      it.setItem(5, ItemStack(Items.SHEARS))
    }) {
      check(sheep.isSheared, "Sheep is not sheared")
      check(sheep.isAlive, "Sheep is dead")
    }
  }

  @GameTest(maxTicks = 1200)
  fun remoteControl(helper: GameTestHelper) = with(helper) {
    placeFloor()
    setBlock(BlockPos(2, 1, 4), Blocks.EMERALD_ORE)
    spawnWithNoFreeWill(EntityTypes.PIG, BlockPos(6, 1, 6))
    val modem = ModRegistry.Blocks.WIRELESS_MODEM_ADVANCED.get().defaultBlockState()
      .setValue(BlockStateProperties.FACING, Direction.DOWN)
    val base = placeComputer(BlockPos(6, 1, 1), script("remote_base"))
    setBlock(BlockPos(6, 2, 1), modem)

    val run = wear(
      script("remote_neural"),
      0 to ItemStack(ModRegistry.Items.WIRELESS_MODEM_ADVANCED.get()),
      5 to ItemStack(ModItems.INTROSPECTION_MODULE),
      6 to ItemStack(ModItems.SENSOR_MODULE),
      7 to ItemStack(ModItems.SCANNER_MODULE)
    )
    succeedAfter(run.second, base) { run.first.remove() }
  }

  @GameTest(maxTicks = 400)
  fun kineticPlayer(helper: GameTestHelper) = with(helper) {
    placeFloor()
    // The player is at 3, 1, 3, with their eyes at a height of 2.62
    val lever = BlockPos(3, 2, 6)
    setBlock(lever.south(), Blocks.STONE)
    setBlock(lever, Blocks.LEVER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH))
    setBlock(BlockPos(6, 2, 3), Blocks.IRON_BLOCK)
    val sheep = spawnWithNoFreeWill(EntityTypes.SHEEP, BlockPos(1, 1, 3))
    val cow = spawnWithNoFreeWill(EntityTypes.COW, BlockPos(3, 1, 1))

    val run = wear(
      script("kinetic_player"), 5 to ItemStack(ModItems.KINETIC_MODULE), 6 to ItemStack(ModItems.INTROSPECTION_MODULE)
    )
    val player = run.first.player
    player.snapTo(absoluteVec(net.minecraft.world.phys.Vec3(3.5, 1.0, 3.5)), 0f, 0f)
    player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack(Items.SHEARS))
    player.setItemInHand(InteractionHand.OFF_HAND, ItemStack(Items.COBBLESTONE, 5))
    player.inventory.setItem(9, ItemStack(Items.ARROW, 5))

    var bow = false
    onEachTick {
      if (!bow && run.second.values.containsKey("bow")) {
        bow = true
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack(Items.BOW))
      }
    }

    succeedAfter(run) {
      assertBlockProperty(lever, LeverBlock.POWERED, true)
      assertBlockPresent(Blocks.COBBLESTONE, BlockPos(5, 2, 3))
      check(sheep.isSheared, "Sheep is not sheared")
      check(cow.health < cow.maxHealth, "Cow was not hit")
      checkEquals(4, player.inventory.countItem(Items.ARROW), "Arrows left")
      checkEquals(1, player.getItemBySlot(EquipmentSlot.MAINHAND).damageValue, "Bow damage")
    }
  }

  companion object {
    private val MANIPULATOR = BlockPos(2, 1, 2)
    private val COMPUTER = BlockPos(1, 1, 2)
  }
}
