package wendelstein7.plethora.test

import dan200.computercraft.shared.ModRegistry
import wendelstein7.plethora.gameplay.registry.Registration.ModBlocks
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents
import net.fabricmc.fabric.api.gametest.v1.GameTest
import net.minecraft.core.BlockPos
import net.minecraft.core.component.DataComponents
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.EntityTypes
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.level.block.PitcherCropBlock
import net.minecraft.world.level.GameType
import net.minecraft.util.ProblemReporter
import net.minecraft.world.level.storage.TagValueInput
import net.minecraft.world.level.storage.TagValueOutput
import net.minecraft.world.phys.Vec3
import wendelstein7.plethora.Plethora
import wendelstein7.plethora.gameplay.PlethoraFakePlayer
import wendelstein7.plethora.gameplay.modules.laser.LaserEntity
import wendelstein7.plethora.gameplay.registry.Registration

class LaserTests {
  private fun GameTestHelper.fire(potency: Double = 5.0): ScriptState {
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_1, ModItems.LASER_MODULE)
    return placeComputer(COMPUTER, """peripheral.find("manipulator").fire(0, 0, $potency)""")
  }

  private fun GameTestHelper.breaks(block: Block, drop: ItemStack, count: Int = 1) {
    setBlock(TARGET, block)
    succeedAfter(fire()) {
      assertBlockPresent(Blocks.AIR, TARGET)
      assertItemEntityCountIs(drop.item, TARGET, 4.0, count)
    }
  }

  @GameTest(maxTicks = 200)
  fun breaksStone(helper: GameTestHelper) = helper.breaks(Blocks.STONE, ItemStack(Items.COBBLESTONE))

  /** Computers should drop exactly one item. */
  @GameTest(maxTicks = 200)
  fun breaksComputer(helper: GameTestHelper) =
    helper.breaks(ModRegistry.Blocks.COMPUTER_NORMAL.get(), ItemStack(ModRegistry.Items.COMPUTER_NORMAL.get()))

  @GameTest(maxTicks = 200)
  fun breaksTurtle(helper: GameTestHelper) =
    helper.breaks(ModRegistry.Blocks.TURTLE_NORMAL.get(), ItemStack(ModRegistry.Items.TURTLE_NORMAL.get()))

  @GameTest(maxTicks = 200)
  fun breaksShulkerBox(helper: GameTestHelper) = with(helper) {
    setBlock(TARGET, Blocks.SHULKER_BOX)
    getBlockEntity(TARGET, ShulkerBoxBlockEntity::class.java).setItem(0, ItemStack(Items.DIAMOND, 3))
    succeedAfter(fire()) {
      assertBlockPresent(Blocks.AIR, TARGET)
      assertItemEntityCountIs(Items.SHULKER_BOX, TARGET, 4.0, 1)
      assertItemEntityNotPresent(Items.DIAMOND, TARGET, 4.0)
    }
  }

  /** Animals run away when hit by a laser, rather than just standing there. */
  @GameTest(maxTicks = 400)
  fun scaresAnimals(helper: GameTestHelper) = with(helper) {
    placeFloor()
    val cow = spawn(EntityTypes.COW, TARGET)
    val start = cow.position()
    cow.isNoAi = true // It could have wandered off before we fire
    onEachTick { if (cow.health < cow.maxHealth) cow.isNoAi = false }
    succeedAfter(fire(0.5)) {
      check(cow.health < cow.maxHealth, "Cow was not hit")
      check(cow.position().distanceTo(start) > 2, "Cow did not flee")
    }
  }

  /** Calls which are still in progress when the peripheral is removed should fail, rather than wait forever. */
  @GameTest(maxTicks = 400)
  fun removedDuringCall(helper: GameTestHelper) = with(helper) {
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_1, ModItems.LASER_MODULE)
    val script = placeComputer(
      COMPUTER,
      """
      local laser = peripheral.find("manipulator")
      local ok, err
      test.put("started", true)
      -- This soon runs out of energy, after which we spend most of the time waiting for more
      repeat ok, err = pcall(laser.fire, 0, -90, 5) until not ok
      if not err:find("attached") then error("Wrong error: " .. err, 0) end
      """
    )
    onSignal(script, "started", 60) { setBlock(MANIPULATOR, Blocks.AIR) }
    succeedAfter(script)
  }

  @GameTest(maxTicks = 200)
  fun ignitesTnt(helper: GameTestHelper) = with(helper) {
    setBlock(TARGET, Blocks.TNT)
    val script = fire()
    succeedWhen {
      check(script.finished, "Not fired")
      assertBlockPresent(Blocks.AIR, TARGET)
      assertEntityPresent(EntityTypes.TNT)
      killAllEntities()
    }
  }

  @GameTest(maxTicks = 200)
  fun doesNotBreakBedrock(helper: GameTestHelper) = with(helper) {
    setBlock(TARGET, Blocks.BEDROCK)
    val script = fire()
    runAfterDelay(100) {
      check(script.finished, "Not fired")
      assertBlockPresent(Blocks.BEDROCK, TARGET)
      succeed()
    }
  }

  @GameTest(maxTicks = 200)
  fun damagesEntities(helper: GameTestHelper) = with(helper) {
    val cow = spawnWithNoFreeWill(EntityTypes.COW, TARGET)
    succeedAfter(fire(1.0)) {
      check(cow.health < cow.maxHealth, "Cow is not damaged")
      check(cow.isAlive, "Cow is dead")
      checkEquals("laser", cow.lastDamageSource?.msgId?.substringAfterLast('.'), "Damage type")
      checkEquals(OWNER.name, cow.lastDamageSource?.entity?.name?.string, "Attacker")
    }
  }

  @GameTest(maxTicks = 200)
  fun healsBlazes(helper: GameTestHelper) = with(helper) {
    val blaze = spawnWithNoFreeWill(EntityTypes.BLAZE, TARGET)
    blaze.isNoGravity = true
    blaze.health = 5f
    succeedAfter(fire(2.0)) {
      check(blaze.health > 5f, "Blaze is not healed")
      check(blaze.hasEffect(MobEffects.STRENGTH), "Blaze is not stronger")
    }
  }

  /** Fire at a block while another mod protects [protected], and check that nothing happens to it. */
  private fun GameTestHelper.respectsClaim(block: Block, protected: BlockPos = TARGET) {
    val absolute = absolutePos(protected)
    var asked = 0
    var cancelled = 0
    PlayerBlockBreakEvents.BEFORE.register { world, player, pos, _, _ ->
      if (world !== level || pos != absolute) return@register true
      checkEquals(OWNER.id, player.uuid, "Player who fired")
      asked++
      false
    }
    PlayerBlockBreakEvents.CANCELED.register { world, _, pos, _, _ -> if (world === level && pos == absolute) cancelled++ }

    setBlock(TARGET, block)
    val behind = TARGET.south()
    setBlock(behind, Blocks.DIRT)
    var burned = false
    onEachTick { if (getBlockState(TARGET.north()).`is`(Blocks.FIRE)) burned = true }

    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_1, ModItems.LASER_MODULE)
    succeedAfter(placeComputer(COMPUTER, "peripheral.find('manipulator').fire(0, 0, 5) os.sleep(1)")) {
      checkEquals(1, asked, "Times asked")
      checkEquals(1, cancelled, "Times cancelled")
      assertBlockPresent(block, TARGET)
      assertBlockPresent(Blocks.DIRT, behind)
      check(!burned, "Laser made a fire")
      assertItemEntityNotPresent(block.asItem(), TARGET, 4.0)
      assertEntityNotPresent(EntityTypes.TNT)
    }
  }

  @GameTest(maxTicks = 200)
  fun claimedStone(helper: GameTestHelper) = helper.respectsClaim(Blocks.STONE)

  /** This would drop itself before it is broken. */
  @GameTest(maxTicks = 200)
  fun claimedComputer(helper: GameTestHelper) = helper.respectsClaim(ModRegistry.Blocks.COMPUTER_NORMAL.get())

  @GameTest(maxTicks = 200)
  fun claimedTnt(helper: GameTestHelper) = helper.respectsClaim(Blocks.TNT)

  @GameTest(maxTicks = 200)
  fun claimedObsidian(helper: GameTestHelper) = helper.respectsClaim(Blocks.OBSIDIAN)

  /** Only the place where the fire would be is protected. */
  @GameTest(maxTicks = 200)
  fun claimedFire(helper: GameTestHelper) = helper.respectsClaim(Blocks.OBSIDIAN, TARGET.north())

  /** Mods which keep a log of all broken blocks should know about ours. */
  @GameTest(maxTicks = 200)
  fun reportsBrokenBlock(helper: GameTestHelper) = with(helper) {
    val absolute = absolutePos(TARGET)
    val broken = mutableListOf<Any>()
    PlayerBlockBreakEvents.AFTER.register { world, player, pos, state, blockEntity ->
      if (world === level && pos == absolute) broken.add(listOf(player.uuid, state.block, blockEntity is ShulkerBoxBlockEntity))
    }
    setBlock(TARGET, Blocks.SHULKER_BOX)
    succeedAfter(fire()) {
      assertBlockPresent(Blocks.AIR, TARGET)
      checkEquals(listOf(listOf(OWNER.id, Blocks.SHULKER_BOX, true)), broken, "Broken blocks")
    }
  }

  /** Lasers start on the line on which they fly, no matter the angle. */
  @GameTest(maxTicks = 400)
  fun startsInDirection(helper: GameTestHelper) = with(helper) {
    val manipulator = BlockPos(3, 3, 4)
    val backwards = BlockPos(3, 3, 1)
    val diagonal = BlockPos(3, 5, 6)
    val targets = listOf(backwards, manipulator.above(), manipulator.below(), diagonal)
    val others = listOf(backwards.below(), backwards.above(), diagonal.below(), diagonal.above())
    for (pos in targets + others) setBlock(pos, Blocks.STONE)

    placeManipulator(manipulator, ModBlocks.MANIPULATOR_MARK_1, ModItems.LASER_MODULE)
    // The potency is only enough for a single block
    val script = placeComputer(manipulator.west(), """
      local laser = peripheral.find("manipulator")
      laser.fire(0, 180, 2)
      laser.fire(0, -90, 2)
      laser.fire(0, 90, 2)
      laser.fire(0, -45, 2)
    """)
    succeedAfter(script) {
      for (pos in targets) assertBlockPresent(Blocks.AIR, pos)
      for (pos in others) assertBlockPresent(Blocks.STONE, pos)
      assertBlockPresent(ModBlocks.MANIPULATOR_MARK_1, manipulator)
    }
  }

  /** Tall plants drop themselves in another way than other blocks, which should not happen twice. */
  @GameTest(maxTicks = 200)
  fun breaksPitcherCrop(helper: GameTestHelper) = with(helper) {
    val manipulator = BlockPos(3, 5, 3)
    val crop = BlockPos(3, 2, 3)
    setBlock(crop.below(), Blocks.FARMLAND)
    setBlock(crop, Blocks.PITCHER_CROP.defaultBlockState().setValue(PitcherCropBlock.AGE, 1))
    placeManipulator(manipulator, ModBlocks.MANIPULATOR_MARK_1, ModItems.LASER_MODULE)
    val script = placeComputer(manipulator.west(), "peripheral.find('manipulator').fire(0, 90, 5) os.sleep(1)")
    succeedAfter(script) {
      assertBlockPresent(Blocks.AIR, crop)
      assertItemEntityCountIs(Items.PITCHER_POD, crop, 4.0, 1)
    }
  }

  /** Players in adventure mode can't break blocks, so neither can their lasers. */
  @GameTest(maxTicks = 200)
  fun adventureMode(helper: GameTestHelper) = with(helper) {
    val target = BlockPos(2, 2, 6)
    setBlock(target, Blocks.DIRT)
    val run = wear("""
      peripheral.wrap("back").fire(0, 0, 5)
      os.sleep(1)
    """, 5 to ItemStack(ModItems.LASER_MODULE))
    run.first.player.setGameMode(GameType.ADVENTURE)
    succeedAfter(run) { assertBlockPresent(Blocks.DIRT, target) }
  }

  /** The above, to make sure that it does hit this block. */
  @GameTest(maxTicks = 200)
  fun survivalMode(helper: GameTestHelper) = with(helper) {
    val target = BlockPos(2, 2, 6)
    setBlock(target, Blocks.DIRT)
    val run = wear("""
      peripheral.wrap("back").fire(0, 0, 5)
      os.sleep(1)
    """, 5 to ItemStack(ModItems.LASER_MODULE))
    succeedAfter(run) { assertBlockPresent(Blocks.AIR, target) }
  }

  /** Lasers are saved and loaded when they go through a portal. That should not change what they can break. */
  private fun GameTestHelper.breaksAfterLoading(mode: GameType, breaks: Boolean) {
    val target = BlockPos(2, 2, 6)
    setBlock(target, Blocks.DIRT)
    val player = makeMockServerPlayerInLevel()
    player.setGameMode(mode)
    player.snapTo(absoluteVec(Vec3(2.5, 1.0, 2.5)), 0f, 0f)
    val laser = LaserEntity(Registration.LASER_ENTITY, level)
    ProblemReporter.ScopedCollector(Plethora.log).use { problems ->
      val output = TagValueOutput.createWithContext(problems, level.registryAccess())
      LaserEntity(level, player, 0f, 5f).saveWithoutId(output)
      laser.load(TagValueInput.create(problems, level.registryAccess(), output.buildResult().also { it.remove("UUID") }))
    }
    level.server.playerList.remove(player)
    level.addFreshEntity(laser)
    runAfterDelay(20) {
      check(laser.isRemoved, "Laser is still flying")
      assertBlockPresent(if (breaks) Blocks.AIR else Blocks.DIRT, target)
      succeed()
    }
  }

  @GameTest(maxTicks = 40)
  fun adventureModeAfterLoading(helper: GameTestHelper) = helper.breaksAfterLoading(GameType.ADVENTURE, false)

  @GameTest(maxTicks = 40)
  fun survivalModeAfterLoading(helper: GameTestHelper) = helper.breaksAfterLoading(GameType.SURVIVAL, true)

  /** Machines don't depend on the game mode which new players get. Fabric takes care of this. */
  @GameTest
  fun defaultGameMode(helper: GameTestHelper) = with(helper) {
    val previous = level.server.defaultGameType
    try {
      for (mode in GameType.entries) {
        level.server.setDefaultGameType(mode)
        val actual = PlethoraFakePlayer(level, null, OWNER).gameMode.gameModeForPlayer
        checkEquals(GameType.SURVIVAL, actual, "Game mode if the default is $mode")
      }
    } finally {
      level.server.setDefaultGameType(previous)
    }
    succeed()
  }

  companion object {
    private val MANIPULATOR = BlockPos(2, 1, 1)
    private val COMPUTER = BlockPos(1, 1, 1)
    private val TARGET = BlockPos(2, 1, 6)
  }
}
