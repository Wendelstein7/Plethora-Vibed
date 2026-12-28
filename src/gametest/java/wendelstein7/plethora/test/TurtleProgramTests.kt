package wendelstein7.plethora.test

import dan200.computercraft.shared.ModRegistry
import dan200.computercraft.shared.turtle.blocks.TurtleBlockEntity
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import net.fabricmc.fabric.api.gametest.v1.GameTest
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.EntitySpawnReason
import net.minecraft.world.entity.EntityTypes
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.GameType
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3

/** Runs programs for turtles which have been upgraded with modules. */
class TurtleProgramTests {
  private fun TurtleBlockEntity.setItems(vararg items: ItemStack) = items.forEachIndexed(::setItem)
  private fun TurtleBlockEntity.setItems(vararg items: Item) = setItems(*items.map(::ItemStack).toTypedArray())

  @GameTest(maxTicks = 1500)
  fun treeFarm(helper: GameTestHelper) = with(helper) {
    placeFloor()
    val turtle = BlockPos(3, 1, 2)
    setBlock(turtle.south().below(), Blocks.DIRT)
    succeedAfter(placeTurtle(turtle, script("tree_farm")) {
      it.setItems(
        ItemStack(ModItems.KINETIC_MODULE), ItemStack(Items.DIAMOND_AXE), ItemStack(Items.OAK_SAPLING, 2),
        ItemStack(Items.BONE_MEAL, 64)
      )
    }) { assertBlockPresent(Blocks.OAK_SAPLING, turtle.south()) }
  }

  @GameTest(maxTicks = 1500)
  fun quarry(helper: GameTestHelper) = with(helper) {
    val home = BlockPos(3, 1, 1)
    val area = BlockPos.betweenClosed(2, 1, 2, 4, 4, 5).map(BlockPos::immutable)
      .filter { (it.x + it.y * 5 + it.z * 3) % 4 == 0 }
    area.forEachIndexed { i, pos ->
      setBlock(pos, when (i) {
        3 -> Blocks.DIAMOND_ORE
        7 -> Blocks.EMERALD_ORE
        else -> if (i % 2 == 0) Blocks.STONE else Blocks.DIRT
      })
    }

    succeedAfter(placeTurtle(home, "local blocks = ${area.size}\n${script("quarry")}") {
      it.setItems(ModItems.SCANNER_MODULE, Items.DIAMOND_PICKAXE)
    }) {
      for (pos in area) assertBlockPresent(Blocks.AIR, pos)
      assertBlockPresent(ModRegistry.Blocks.TURTLE_ADVANCED.get(), home)
    }
  }

  @GameTest(maxTicks = 1500)
  fun hunter(helper: GameTestHelper) = with(helper) {
    placeFloor()
    spawnWithNoFreeWill(EntityTypes.COW, BlockPos(1, 1, 5))
    spawnWithNoFreeWill(EntityTypes.PIG, BlockPos(6, 1, 6))
    spawnWithNoFreeWill(EntityTypes.CHICKEN, BlockPos(6, 1, 1))
    val sheep = spawnWithNoFreeWill(EntityTypes.SHEEP, BlockPos(1, 1, 1))

    val script = placeTurtle(BlockPos(4, 1, 3), script("hunter")) {
      it.setItems(ModItems.SENSOR_MODULE, ModItems.KINETIC_MODULE, Items.IRON_SWORD)
    }
    succeedAfter(script) {
      checkEquals(sheep.maxHealth, sheep.health, "Sheep's health")
      // An iron sword does 6 damage: the cow and pig need 2 hits, the chicken needs one.
      checkEquals(5.0, script.values["damage"], "Sword damage")
    }
  }

  /** Lasers can hit blocks from every side. */
  @GameTest(maxTicks = 800)
  fun laserTunnel(helper: GameTestHelper) = with(helper) {
    val turtle = BlockPos(3, 3, 3)
    val targets = mapOf(
      "south" to turtle.south(2), "west" to turtle.west(2), "north" to turtle.north(2), "east" to turtle.east(2),
      "up" to turtle.above(2), "down" to turtle.below(2)
    )
    for (pos in targets.values) setBlock(pos, Blocks.STONE)

    val script = placeTurtle(turtle, script("laser_tunnel")) { it.setItems(ModItems.LASER_MODULE) }
    for ((name, pos) in targets) onSignal(script, name) { assertBlockPresent(Blocks.AIR, pos) }
    onSignal(script, "down") {
      for (z in 5..7) for (x in 2..4) for (y in 1..4) setBlock(BlockPos(x, y, z), Blocks.STONE)
    }
    succeedAfter(script) { assertBlockPresent(ModRegistry.Blocks.TURTLE_ADVANCED.get(), turtle.south(4)) }
  }

  @GameTest(maxTicks = 800)
  fun upgradeSwap(helper: GameTestHelper) = with(helper) {
    placeFloor()
    setBlock(BlockPos(2, 1, 5), Blocks.GOLD_BLOCK)
    val pig = spawnWithNoFreeWill(EntityTypes.PIG, BlockPos(6, 1, 6))
    succeedAfter(placeTurtle(BlockPos(2, 1, 2), "local pig = '${pig.uuid}'\n${script("upgrade_swap")}") {
      it.setItems(ModItems.SCANNER_MODULE, ModItems.SENSOR_MODULE, ModItems.SENSOR_MODULE)
    })
  }

  /** Upgrades are kept when a turtle is broken and placed again. */
  @GameTest(maxTicks = 600)
  fun replacedTurtle(helper: GameTestHelper) = with(helper) {
    placeFloor()
    val old = BlockPos(2, 1, 2)
    val new = BlockPos(5, 1, 5)
    setBlock(new.south(), Blocks.EMERALD_BLOCK)
    val script = placeTurtle(old, script("replaced_turtle")) {
      it.setItems(ModItems.SCANNER_MODULE, ModItems.INTROSPECTION_MODULE)
    }

    onSignal(script, "break", 10) { level.destroyBlock(absolutePos(old), true) }
    onSignal(script, "break", 20) {
      val item = level.getEntitiesOfClass(ItemEntity::class.java, absoluteAABB(AABB(old).inflate(1.5)))
        .single { it.item.item === ModRegistry.Items.TURTLE_ADVANCED.get() }
      val stack = item.item.copy()
      item.discard()
      val player = makeMockPlayer(GameType.SURVIVAL)
      player.setItemInHand(InteractionHand.MAIN_HAND, stack)
      placeAt(player, stack, new.below(), Direction.UP)
    }
    onSignal(script, "break", 25) { getBlockEntity(new, TurtleBlockEntity::class.java).createServerComputer().turnOn() }
    succeedAfter(script)
  }

  @GameTest(maxTicks = 1000)
  fun cropField(helper: GameTestHelper) = with(helper) {
    placeFloor()
    val home = BlockPos(3, 2, 1)
    fun crop(x: Int, z: Int): BlockState = when ((x + z) % 3) {
      0 -> Blocks.WHEAT.defaultBlockState().setValue(BlockStateProperties.AGE_7, 7)
      1 -> Blocks.CARROTS.defaultBlockState().setValue(BlockStateProperties.AGE_7, 3)
      else -> Blocks.BEETROOTS.defaultBlockState().setValue(BlockStateProperties.AGE_3, 1)
    }
    for (x in 1..5) for (z in 2..5) {
      setBlock(BlockPos(x, 0, z), Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE, 7))
      setBlock(BlockPos(x, 1, z), crop(x, z))
    }

    succeedAfter(placeTurtle(home, script("crop_field")) {
      it.setItems(
        ItemStack(ModItems.SCANNER_MODULE), ItemStack(Items.DIAMOND_HOE), ItemStack(Items.WHEAT_SEEDS, 8),
        ItemStack(Items.CARROT, 8), ItemStack(Items.BEETROOT_SEEDS, 8)
      )
    }) { check(getBlockEntity(home, TurtleBlockEntity::class.java).count(Items.WHEAT) >= 7, "Wheat was not collected") }
  }

  /**
   * Put all sorts of things in front of a turtle, which then uses and hits these. [place] returns the arguments of an
   * event.
   */
  private fun <T> GameTestHelper.tryEverything(
    things: List<T>, place: (T, BlockPos) -> Array<Any>, clear: () -> Unit
  ): ScriptState {
    placeFloor()
    val turtle = BlockPos(3, 1, 3)
    val script = placeTurtle(turtle, script("try_everything")) {
      it.setItems(ModItems.KINETIC_MODULE, ModItems.SENSOR_MODULE)
    }
    var next = 0
    onEachTick {
      if (next > things.size || script.values["next"] != next.toDouble()) return@onEachTick
      clear()
      val event = things.getOrNull(next++)?.let { place(it, turtle.south()) } ?: arrayOf<Any>("stop")
      getBlockEntity(turtle, TurtleBlockEntity::class.java).serverComputer!!.queueEvent("target", event)
    }
    return script
  }

  private fun GameTestHelper.tryBlocks(index: Int) {
    val blocks = BuiltInRegistries.BLOCK.distinctBy { it.javaClass }.filterIndexed { i, _ -> i % 4 == index }
    val area = BlockPos.betweenClosed(1, 1, 4, 6, 3, 6).map(BlockPos::immutable)
    tryEverything(blocks, { block, pos ->
      level.setBlock(absolutePos(pos), block.defaultBlockState(), Block.UPDATE_SKIP_ALL_SIDEEFFECTS)
      arrayOf(BuiltInRegistries.BLOCK.getKey(block).toString())
    }) {
      for (pos in area) level.setBlock(absolutePos(pos), Blocks.AIR.defaultBlockState(), Block.UPDATE_SKIP_ALL_SIDEEFFECTS)
      killAllEntities()
    }.let { succeedAfter(it) }
  }

  @GameTest(maxTicks = 1500)
  fun everyBlock1(helper: GameTestHelper) = helper.tryBlocks(0)

  @GameTest(maxTicks = 1500)
  fun everyBlock2(helper: GameTestHelper) = helper.tryBlocks(1)

  @GameTest(maxTicks = 1500)
  fun everyBlock3(helper: GameTestHelper) = helper.tryBlocks(2)

  @GameTest(maxTicks = 1500)
  fun everyBlock4(helper: GameTestHelper) = helper.tryBlocks(3)

  @GameTest(maxTicks = 6000)
  fun everyEntity1(helper: GameTestHelper) = helper.tryEntities(0)

  @GameTest(maxTicks = 6000)
  fun everyEntity2(helper: GameTestHelper) = helper.tryEntities(1)

  private fun GameTestHelper.tryEntities(index: Int) {
    val types = BuiltInRegistries.ENTITY_TYPE.filter { it.canSummon() }.filterIndexed { i, _ -> i % 2 == index }
    tryEverything(types, { type, pos ->
      val entity = type.create(level, EntitySpawnReason.COMMAND)!!
      entity.snapTo(absoluteVec(Vec3.atBottomCenterOf(pos)))
      entity.isNoGravity = true
      (entity as? Mob)?.isNoAi = true
      level.addFreshEntity(entity)
      arrayOf(BuiltInRegistries.ENTITY_TYPE.getKey(type).toString(), entity.uuid.toString())
    }) { killAllEntities() }.let { script ->
      succeedAfter(script) {
        val seen = script.values["seen"] as Double
        check(seen > types.size - 10, "Only $seen entities were seen, and not ${script.values["missing"]}")
      }
    }
  }

  /** Turtles can't trade, so should not keep others from doing so. */
  @GameTest(maxTicks = 300)
  fun useVillager(helper: GameTestHelper) = with(helper) {
    placeFloor()
    val turtle = BlockPos(3, 1, 3)
    command("summon villager ~3.5 ~1 ~4.5 {NoAI:1b,VillagerData:{profession:\"farmer\",level:2,type:\"plains\"}}")
    succeedAfter(placeTurtle(turtle, """
      turtle.equipLeft()
      peripheral.call("left", "use")
      sleep(0.2)
    """) { it.setItems(ModItems.KINETIC_MODULE) }) {
      check(!getEntities(EntityTypes.VILLAGER).single().isTrading, "Villager is trading with the turtle")
    }
  }

  private fun GameTestHelper.tryItems(index: Int) {
    placeFloor()
    val turtle = BlockPos(3, 1, 3)
    val items = BuiltInRegistries.ITEM.distinctBy { it.javaClass }.filterIndexed { i, _ -> i % 2 == index }
    val script = placeTurtle(turtle, script("try_items")) { it.setItems(ModItems.KINETIC_MODULE) }
    var next = 0
    onEachTick {
      if (next > items.size || script.values["next"] != next.toDouble()) return@onEachTick
      val be = getBlockEntity(turtle, TurtleBlockEntity::class.java)
      for (pos in BlockPos.betweenClosed(1, 1, 1, 6, 4, 6)) if (pos != turtle) setBlock(pos, Blocks.AIR)
      killAllEntities()
      be.clearContent()
      setBlock(turtle.south().below(), Blocks.GRASS_BLOCK)
      setBlock(turtle.south(), Blocks.SHORT_GRASS)

      val item = items.getOrNull(next++)
      if (item != null) be.setItem(4, ItemStack(item, 2.coerceAtMost(item.defaultMaxStackSize)))
      be.serverComputer!!.queueEvent("target", arrayOf(item?.toString() ?: "stop"))
    }
    succeedAfter(script) { killAllEntities() }
  }

  @GameTest(maxTicks = 2500)
  fun everyItem1(helper: GameTestHelper) = helper.tryItems(0)

  @GameTest(maxTicks = 2500)
  fun everyItem2(helper: GameTestHelper) = helper.tryItems(1)

  @GameTest(maxTicks = 600)
  fun kineticTool(helper: GameTestHelper) = with(helper) {
    val turtle = BlockPos(3, 3, 3)
    for (pos in listOf(turtle.above(), turtle.below(), turtle.west())) setBlock(pos, Blocks.STONE)
    val cow = spawnWithNoFreeWill(EntityTypes.COW, turtle.north())
    cow.isNoGravity = true
    succeedAfter(placeTurtle(turtle, script("kinetic_tool")) {
      it.setItems(ModItems.KINETIC_MODULE)
      it.setItem(8, ItemStack(Items.DIAMOND_PICKAXE))
      it.setItem(9, ItemStack(Items.IRON_SWORD))
      it.setItem(15, ItemStack(Items.DIRT, 64))
    }) { checkEquals(cow.maxHealth - 6, cow.health, "Cow's health") }
  }
}
