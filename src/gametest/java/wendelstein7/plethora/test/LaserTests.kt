package wendelstein7.plethora.test

import dan200.computercraft.shared.ModRegistry
import wendelstein7.plethora.gameplay.registry.Registration.ModBlocks
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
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

  companion object {
    private val MANIPULATOR = BlockPos(2, 1, 1)
    private val COMPUTER = BlockPos(1, 1, 1)
    private val TARGET = BlockPos(2, 1, 6)
  }
}
