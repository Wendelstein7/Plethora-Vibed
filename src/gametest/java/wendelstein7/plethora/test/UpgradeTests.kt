package wendelstein7.plethora.test

import dan200.computercraft.shared.ModRegistry
import dan200.computercraft.shared.util.NonNegativeId
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import net.fabricmc.fabric.api.gametest.v1.GameTest
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.world.entity.EntityTypes
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.LeverBlock
import net.minecraft.world.level.block.state.properties.AttachFace
import net.fabricmc.fabric.api.event.player.AttackBlockCallback
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents
import net.minecraft.world.InteractionResult

class UpgradeTests {
  @GameTest(maxTicks = 300)
  fun turtleEquip(helper: GameTestHelper) = with(helper) {
    setBlock(BlockPos(2, 2, 2), Blocks.STONE)

    succeedAfter(placeTurtle(TURTLE, """
      expect(turtle.equipLeft(), true, "equipLeft")
      expect(turtle.getItemCount(1), 0, "item 1")
      expect(peripheral.getType("left"), "plethora:scanner", "type")
      local found
      for _, block in pairs(peripheral.call("left", "scan")) do
        if block.x == 0 and block.y == 1 and block.z == 0 then found = block.name end
      end
      expect(found, "minecraft:stone", "scan")

      -- Unequipping returns the module
      expect(turtle.equipLeft(), true, "unequip")
      expect(turtle.getItemDetail(1).name, "plethora:module_scanner", "item 1")

      for slot, module in ipairs { "scanner", "sensor", "introspection", "laser", "kinetic" } do
        turtle.select(slot)
        expect(turtle.equipRight(), true, "equip " .. module)
        expect(peripheral.getType("right"), "plethora:" .. module, "type")
        expect(turtle.equipRight(), true, "unequip " .. module)
      end
    """) {
      it.setItem(0, ItemStack(ModItems.SCANNER_MODULE))
      it.setItem(1, ItemStack(ModItems.SENSOR_MODULE))
      it.setItem(2, ItemStack(ModItems.INTROSPECTION_MODULE))
      it.setItem(3, ItemStack(ModItems.LASER_MODULE))
      it.setItem(4, ItemStack(ModItems.KINETIC_MODULE))
    })
  }

  /** The kinetic augment can dig blocks, using the tool in any slot, without losing or duplicating any items. */
  @GameTest(maxTicks = 400)
  fun turtleKineticSwing(helper: GameTestHelper) = with(helper) {
    setBlock(TURTLE.south(), Blocks.STONE)
    val script = placeTurtle(TURTLE, """
      turtle.equipLeft()
      turtle.select(12)
      local p = peripheral.wrap("left")
      local last
      for i = 1, 60 do
        local ok, what = p.swing()
        last = tostring(ok) .. " " .. tostring(what)
        if not turtle.detect() then break end
        sleep(0)
      end
      expect(turtle.detect(), false, "detect " .. last)
      expect(turtle.getItemDetail(12).name, "minecraft:diamond_pickaxe", "tool")
      expect(turtle.getItemDetail(3).count, 10, "other items")
      expect(turtle.getItemDetail(12, true).damage, 1, "durability")
    """) {
      it.setItem(0, ItemStack(ModItems.KINETIC_MODULE))
      it.setItem(2, ItemStack(Items.DIRT, 10))
      it.setItem(11, ItemStack(Items.DIAMOND_PICKAXE))
    }

    succeedAfter(script) { assertItemEntityPresent(Items.COBBLESTONE, TURTLE.south(), 3.0) }
  }

  @GameTest(maxTicks = 200)
  fun turtleKineticUse(helper: GameTestHelper) = with(helper) {
    val chest = TURTLE.south()
    setBlock(chest, Blocks.LEVER.defaultBlockState())
    setBlock(chest.south(), Blocks.STONE)
    val cow = spawnWithNoFreeWill(EntityTypes.SHEEP, BlockPos(6, 1, 6))

    succeedAfter(placeTurtle(TURTLE, """
      turtle.equipLeft()
      local ok, what = peripheral.call("left", "use")
      expect(ok, true, "use " .. tostring(what))
      expect(what, "block", "use")
    """) { it.setItem(0, ItemStack(ModItems.KINETIC_MODULE)) }) {
      check(getBlockState(chest).getValue(net.minecraft.world.level.block.LeverBlock.POWERED), "Lever is not on")
      check(cow.isAlive, "Sheep is dead")
    }
  }

  /** It uses the block in front, even if that is not in the middle, and not the one behind it. */
  @GameTest(maxTicks = 200)
  fun turtleKineticUseLow(helper: GameTestHelper) = with(helper) {
    val turtle = BlockPos(3, 2, 3)
    fun lever(pos: BlockPos, face: AttachFace, facing: Direction, support: BlockPos): BlockPos {
      setBlock(support, Blocks.STONE)
      setBlock(pos, Blocks.LEVER.defaultBlockState().setValue(LeverBlock.FACE, face).setValue(LeverBlock.FACING, facing))
      return pos
    }
    val levers = listOf(
      lever(turtle.south(), AttachFace.FLOOR, Direction.NORTH, turtle.south().below()),
      lever(turtle.west(), AttachFace.CEILING, Direction.NORTH, turtle.west().above()),
      lever(turtle.north(), AttachFace.WALL, Direction.EAST, turtle.north().west())
    )
    val behind = lever(turtle.south(2), AttachFace.WALL, Direction.NORTH, turtle.south(3))
    // An entity is still used before the block it stands on
    setBlock(turtle.east().below(), Blocks.STONE)
    setBlock(turtle.east(), Blocks.MOSS_CARPET)
    val sheep = spawnWithNoFreeWill(EntityTypes.SHEEP, turtle.east())

    succeedAfter(placeTurtle(turtle, """
      turtle.equipLeft()
      local kinetic = peripheral.wrap("left")
      turtle.select(2)
      for _, name in ipairs { "floor", "ceiling", "side" } do
        expectAll(name, { true, "block" }, kinetic.use())
        turtle.turnRight()
      end
      expectAll("sheep", { true, "entity" }, kinetic.use())
    """) {
      it.setItem(0, ItemStack(ModItems.KINETIC_MODULE))
      it.setItem(1, ItemStack(Items.SHEARS))
    }) {
      for (lever in levers) assertBlockProperty(lever, LeverBlock.POWERED, true)
      assertBlockProperty(behind, LeverBlock.POWERED, false)
      check(sheep.isSheared, "Sheep is not sheared")
    }
  }

  /** The same goes for digging, both by itself and as a normal tool. */
  @GameTest(maxTicks = 400)
  fun turtleKineticDigLow(helper: GameTestHelper) = with(helper) {
    val turtle = BlockPos(3, 2, 3)
    val sides = listOf(Direction.SOUTH, Direction.WEST)
    for (side in sides) {
      setBlock(turtle.relative(side).below(), Blocks.STONE)
      setBlock(turtle.relative(side), Blocks.MOSS_CARPET)
      setBlock(turtle.relative(side, 2), Blocks.DIRT)
    }
    // The turtle looks down at this one, which is on the side of the block
    setBlock(turtle.below().west(), Blocks.STONE)
    setBlock(turtle.below(), Blocks.LEVER.defaultBlockState().setValue(LeverBlock.FACING, Direction.EAST))

    succeedAfter(placeTurtle(turtle, """
      turtle.equipLeft()
      turtle.select(2)
      local function dig(name, dig, detect)
        expect(detect(), true, name .. " before")
        for i = 1, 60 do
          if not detect() then return end
          dig()
          sleep(0)
        end
        error("Could not dig " .. name)
      end
      dig("swing", peripheral.wrap("left").swing, turtle.detect)
      turtle.turnRight()
      dig("dig", turtle.dig, turtle.detect)
      dig("digDown", turtle.digDown, turtle.detectDown)
    """) { it.setItem(0, ItemStack(ModItems.KINETIC_MODULE)) }) {
      for (side in sides) assertBlockPresent(Blocks.DIRT, turtle.relative(side, 2))
    }
  }

  /** Items which have to be held work in the same way as for players. */
  @GameTest(maxTicks = 800)
  fun turtleKineticHold(helper: GameTestHelper) = with(helper) {
    placeFloor()
    val target = spawnWithNoFreeWill(EntityTypes.IRON_GOLEM, TURTLE.south(3))
    val script = placeTurtle(TURTLE, """
      turtle.equipLeft()
      local kinetic = peripheral.wrap("left")
      local function count(slot) return turtle.getItemCount(slot) end

      turtle.select(2)
      expectAll("bow", { true, "item" }, kinetic.use(20))
      expect(turtle.getItemDetail(2, true).damage, 1, "damage of the bow")
      expect(count(3), 9, "arrows")

      -- Holding a crossbow loads it, and using it again fires it
      turtle.select(5)
      expectAll("load crossbow", { true, "item" }, kinetic.use(30))
      expect(count(3), 8, "arrows after loading")
      expect(turtle.getItemDetail(5, true).damage, 0, "damage of the loaded crossbow")
      expectAll("fire crossbow", { true, "item" }, kinetic.use())
      expect(turtle.getItemDetail(5, true).damage, 1, "damage of the crossbow")

      -- Selecting something else stops drawing the bow
      turtle.select(2)
      local result
      parallel.waitForAll(function() result = kinetic.use(20) end, function() sleep(0.3) turtle.select(4) end)
      expect(result, false, "selected something else")
      expect(count(2), 1, "bow") expect(count(3), 8, "arrows") expect(count(4), 7, "dirt")

      -- A bow needs arrows
      turtle.select(3) turtle.drop() turtle.select(2)
      expect(kinetic.use(20), false, "no arrows")
      expect(turtle.getItemDetail(2, true).damage, 1, "damage of the bow without arrows")
    """) {
      it.setItem(0, ItemStack(ModItems.KINETIC_MODULE))
      it.setItem(1, ItemStack(Items.BOW))
      it.setItem(2, ItemStack(Items.ARROW, 10))
      it.setItem(3, ItemStack(Items.DIRT, 7))
      it.setItem(4, ItemStack(Items.CROSSBOW))
    }
    succeedAfter(script) { check(target.health < target.maxHealth, "Golem was not hit") }
  }

  /** Breaking a turtle while it draws a bow should not fire it, or duplicate anything. */
  @GameTest(maxTicks = 300)
  fun turtleBrokenWhileHolding(helper: GameTestHelper) = with(helper) {
    placeFloor()
    val script = placeTurtle(TURTLE, """
      turtle.equipLeft()
      turtle.select(2)
      test.put("holding", true)
      peripheral.call("left", "use", 40)
      error("Should have been broken")
    """) {
      it.setItem(0, ItemStack(ModItems.KINETIC_MODULE))
      it.setItem(1, ItemStack(Items.BOW))
      it.setItem(2, ItemStack(Items.ARROW, 10))
    }
    onSignal(script, "holding", 10) { level.destroyBlock(absolutePos(TURTLE), true) }
    onSignal(script, "holding", 80) {
      assertItemEntityCountIs(Items.BOW, TURTLE, 3.0, 1)
      assertItemEntityCountIs(Items.ARROW, TURTLE, 3.0, 10)
      assertEntityNotPresent(EntityTypes.ARROW)
      script.finished = true
      succeed()
    }
  }

  @GameTest(maxTicks = 200)
  fun turtleKineticAttack(helper: GameTestHelper) = with(helper) {
    setBlock(TURTLE.south().below(), Blocks.STONE)
    val cow = spawnWithNoFreeWill(EntityTypes.COW, TURTLE.south())

    succeedAfter(placeTurtle(TURTLE, """
      turtle.equipLeft()
      turtle.select(2)
      local ok, what = peripheral.call("left", "swing")
      expect(ok, true, "swing " .. tostring(what))
      expect(what, "entity", "swing")
    """) {
      it.setItem(0, ItemStack(ModItems.KINETIC_MODULE))
      it.setItem(1, ItemStack(Items.DIAMOND_SWORD))
    }) {
      // A diamond sword does 7 damage, rather than 1 with your fists.
      checkEquals(cow.maxHealth - 7f, cow.health, "Health")
    }
  }

  @GameTest(maxTicks = 200)
  fun pocketUpgrade(helper: GameTestHelper) = with(helper) {
    val player = makeMockServerPlayerInLevel()
    player.setPos(absoluteVec(net.minecraft.world.phys.Vec3(2.5, 1.0, 2.5)))
    setBlock(BlockPos(2, 1, 4), Blocks.GOLD_BLOCK)

    val script = installScript("""
      expect(pocket.equipBack(), true, "equipBack")
      expect(peripheral.getType("back"), "plethora:scanner", "type")
      local found
      for _, block in pairs(peripheral.call("back", "scan")) do
        if block.name == "minecraft:gold_block" then found = block end
      end
      expect(found ~= nil, true, "scan")
      expect(pocket.unequipBack(), true, "unequipBack")
    """)
    val pocket = ItemStack(ModRegistry.Items.POCKET_COMPUTER_ADVANCED.get())
    pocket.set(ModRegistry.DataComponents.COMPUTER_ID.get(), NonNegativeId.Computer(script))
    pocket.set(ModRegistry.DataComponents.ON.get(), true)
    player.inventory.selectedSlot = 0
    player.inventory.setItem(0, pocket)
    player.inventory.setItem(1, ItemStack(ModItems.SCANNER_MODULE))

    var done = false
    onEachTick {
      if (done) return@onEachTick
      val stack = player.inventory.getItem(0)
      stack.inventoryTick(level, player, EquipmentSlot.MAINHAND)
    }

    succeedAfter(TestApi.states[script]!!) {
      check(player.inventory.any { it.item === ModItems.SCANNER_MODULE }, "Module was lost")
      done = true
      level.server.playerList.remove(player)
    }
  }

  /** If someone else doesn't let us break a block, the program should know. */
  @GameTest(maxTicks = 200)
  fun turtleDigProtected(helper: GameTestHelper) = with(helper) {
    val turtle = BlockPos(3, 2, 3)
    val target = turtle.south()
    val absolute = absolutePos(target)
    AttackBlockCallback.EVENT.register { _, world, _, pos, _ ->
      if (world === level && pos == absolute) InteractionResult.FAIL else InteractionResult.PASS
    }
    setBlock(target, Blocks.DIRT)
    succeedAfter(placeTurtle(turtle, """
      turtle.equipLeft()
      local ok, message = peripheral.wrap("left").swing()
      expect(ok, false, "swing")
      expect(message, "Cannot break protected block", "message")
    """) { it.setItem(0, ItemStack(ModItems.KINETIC_MODULE)) }) { assertBlockPresent(Blocks.DIRT, target) }
  }

  /** Most mods only stop us at the moment when the block would break, which takes a while. */
  @GameTest(maxTicks = 400)
  fun turtleDigClaimed(helper: GameTestHelper) = with(helper) {
    val turtle = BlockPos(3, 2, 3)
    val target = turtle.south()
    val absolute = absolutePos(target)
    PlayerBlockBreakEvents.BEFORE.register { world, _, pos, _, _ -> world !== level || pos != absolute }
    setBlock(target, Blocks.DIRT)
    succeedAfter(placeTurtle(turtle, """
      turtle.equipLeft()
      local ok, message
      for i = 1, 60 do
        ok, message = peripheral.wrap("left").swing()
        if not ok then break end
        sleep(0)
      end
      expect(ok, false, "swing")
      expect(message, "Cannot break protected block", "message")
    """) { it.setItem(0, ItemStack(ModItems.KINETIC_MODULE)) }) { assertBlockPresent(Blocks.DIRT, target) }
  }

  /** turtle.dig digs several times for each call, so we may only be stopped after the first of them. */
  @GameTest(maxTicks = 400)
  fun turtleDigCommandClaimed(helper: GameTestHelper) = with(helper) {
    val turtle = BlockPos(3, 2, 3)
    val target = turtle.south()
    val absolute = absolutePos(target)
    PlayerBlockBreakEvents.BEFORE.register { world, _, pos, _, _ -> world !== level || pos != absolute }
    setBlock(target, Blocks.DIRT)
    setBlock(turtle.above(), Blocks.DIRT)
    succeedAfter(placeTurtle(turtle, """
      turtle.equipLeft()
      local ok, message
      for i = 1, 10 do
        ok, message = turtle.dig()
        if not ok then break end
      end
      expect(ok, false, "dig")
      expect(message, "Cannot break protected block", "message")
      -- Blocks which are not protected can still be broken
      for i = 1, 10 do
        if not turtle.detectUp() then break end
        expect(turtle.digUp(), true, "digUp")
      end
      expect(turtle.detectUp(), false, "detectUp")
    """) { it.setItem(0, ItemStack(ModItems.KINETIC_MODULE)) }) { assertBlockPresent(Blocks.DIRT, target) }
  }

  companion object {
    private val TURTLE = BlockPos(2, 1, 2)
  }
}
