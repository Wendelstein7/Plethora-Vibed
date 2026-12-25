package wendelstein7.plethora.test

import net.fabricmc.fabric.api.gametest.v1.GameTest
import net.minecraft.core.BlockPos
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.Blocks
import wendelstein7.plethora.gameplay.manipulator.ManipulatorBlockEntity
import wendelstein7.plethora.gameplay.neural.NeuralHelpers
import wendelstein7.plethora.gameplay.registry.Registration.ModBlocks
import wendelstein7.plethora.gameplay.registry.Registration.ModItems

private val MANIPULATOR = BlockPos(2, 1, 1)
private val COMPUTER = BlockPos(3, 1, 1)

/**
 * The clock, daylight sensor and note block as modules, in every place they fit. The time, weather and sounds are part of the
 * client tests, as these would get in the way of other tests here.
 */
class MinecraftModuleTests {
  private val items = listOf(Items.CLOCK, Items.DAYLIGHT_DETECTOR, Items.NOTE_BLOCK)

  /** Uses all methods of a peripheral, and checks that these do something sensible. */
  private val useAll = """
    local function useClock(p)
      local time = p.getTime()
      expect(time >= 0 and time < 24000 and time % 1 == 0, true, "getTime " .. time)
      expect(p.getDay() >= 0, true, "getDay")
      local angle = p.getCelestialAngle()
      expect(angle >= 0 and angle < 360, true, "getCelestialAngle " .. angle)
      local moon = p.getMoonPhase()
      expect(moon >= 0 and moon <= 7 and moon % 1 == 0, true, "getMoonPhase " .. moon)
    end
    local function useSensor(p, light)
      expect(p.hasSky(), true, "hasSky")
      local sky = p.getSkyLight()
      expect(sky >= 0 and sky <= 15, true, "getSkyLight " .. sky)
      expect(p.getBlockLight(), light, "getBlockLight")
      local weather = p.getWeather()
      expect(weather == "clear" or weather == "rain" or weather == "thunder", true, "getWeather " .. weather)
    end
    local function useNotes(p)
      expect(select("#", p.playNote("harp", 12)), 0, "playNote")
      p.playNote(0, 0, 0.1)
      p.playNote("pling", 24, 5)
      p.playSound("minecraft:block.anvil.land")
      p.playSound("entity.cow.ambient", 2, 0.1)

      expectError("Unknown instrument 'piano'", p.playNote, "piano", 1)
      expectError("Unknown instrument 'custom_head'", p.playNote, "custom_head", 1)
      expectError("Instrument out of bounds (between 0 and", p.playNote, -1, 1)
      expectError("bad argument #1 (string or number expected, got boolean)", p.playNote, true, 1)
      expectError("bad argument #2 (number expected", p.playNote, "harp")
      expectError("Pitch out of bounds (between 0 and 24)", p.playNote, "harp", 25)
      expectError("Volume out of bounds (between 0.1 and 5.0)", p.playNote, "harp", 1, 6)
      expectError("No such sound 'nothing'", p.playSound, "nothing")
      expectError("No such sound 'Not A Name'", p.playSound, "Not A Name")
      expectError("Pitch out of bounds (between 0.0 and 2.0)", p.playSound, "block.anvil.land", 3)
    end
  """

  /** Put them in by right-clicking the manipulator, and take them out again. */
  @GameTest(maxTicks = 400)
  fun manipulator(helper: GameTestHelper) = with(helper) {
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_2, ModItems.SCANNER_MODULE)
    setBlock(MANIPULATOR.south(), Blocks.GLOWSTONE)
    items.forEachIndexed { i, item -> useManipulator(MANIPULATOR, i + 1, ItemStack(item)) }

    val script = placeComputer(COMPUTER, """
      $useAll
      local p = peripheral.find("manipulator")
      local modules = p.listModules()
      table.sort(modules)
      expect(table.concat(modules, " "), "minecraft:clock minecraft:daylight_detector minecraft:note_block plethora:scanner", "modules")
      expect(p.hasModule("minecraft:clock"), true, "hasModule")
      expect(type(p.getDocs("playNote")), "string", "getDocs")
      sleep(0.5) -- Wait for the light
      useClock(p) useSensor(p, 14) useNotes(p)

      -- The scanner gives the light as well
      local light = p.getBlockMeta(0, 1, 0).light
      expect(light.block, 13, "light.block")
      expect(light.sky, p.getSkyLight(), "light.sky")

      test.put("remove", true)
      sleep(0.5)
      p = peripheral.find("manipulator")
      expect(p.getSkyLight, nil, "getSkyLight")
      expect(p.getBlockMeta(0, 1, 0).light, nil, "light without a daylight sensor")
      useClock(p) useNotes(p)
    """)
    onSignal(script, "remove") { useManipulator(MANIPULATOR, 2) }
    succeedAfter(script) {
      assertItemEntityCountIs(Items.DAYLIGHT_DETECTOR, MANIPULATOR, 3.0, 1)
      val manipulator = getBlockEntity(MANIPULATOR, ManipulatorBlockEntity::class.java)
      check(manipulator.getStack(1).`is`(Items.CLOCK) && manipulator.getStack(3).`is`(Items.NOTE_BLOCK), "Other modules are gone")
    }
  }

  /** A stack is not used up at once, and dirt still does not fit. */
  @GameTest
  fun insertsOne(helper: GameTestHelper) = with(helper) {
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_1, emptyList())
    val stack = ItemStack(Items.NOTE_BLOCK, 5)
    useManipulator(MANIPULATOR, 0, stack)
    checkEquals(4, stack.count, "Remaining note blocks")
    checkEquals(1, getBlockEntity(MANIPULATOR, ManipulatorBlockEntity::class.java).getStack(0).count, "Inserted note blocks")
    assertBlockPresent(Blocks.AIR, MANIPULATOR.above())
    succeed()
  }

  @GameTest(maxTicks = 400)
  fun turtle(helper: GameTestHelper) = with(helper) {
    succeedAfter(placeTurtle(COMPUTER, """
      $useAll
      local uses = { useClock, function(p) useSensor(p, 0) end, useNotes }
      for slot, name in ipairs { "clock", "daylight_detector", "note_block" } do
        turtle.select(slot)
        expect(turtle.equipLeft(), true, "equip " .. name)
        expect(peripheral.getType("left"), "minecraft:" .. name, "type")
        uses[slot](peripheral.wrap("left"))
        expect(turtle.equipLeft(), true, "unequip " .. name)
        expect(turtle.getItemDetail(slot).name, "minecraft:" .. name, "item")
      end
    """) { turtle -> items.forEachIndexed { i, item -> turtle.setItem(i, ItemStack(item)) } })
  }

  @GameTest(maxTicks = 400)
  fun neuralInterface(helper: GameTestHelper) = with(helper) {
    val registries = level.registryAccess()
    for (item in items) {
      check(NeuralHelpers.isItemValid(registries, NeuralHelpers.PERIPHERAL_SIZE, ItemStack(item)), "$item does not fit as a module")
      check(!NeuralHelpers.isItemValid(registries, 0, ItemStack(item)), "$item fits as a peripheral")
    }
    check(!NeuralHelpers.isItemValid(registries, NeuralHelpers.PERIPHERAL_SIZE, ItemStack(Items.DIRT)), "Dirt fits as a module")

    succeedAfter(wear("""
      $useAll
      local p = peripheral.wrap("back")
      useClock(p) useSensor(p, 0) useNotes(p)
    """, *items.mapIndexed { i, item -> NeuralHelpers.PERIPHERAL_SIZE + i to ItemStack(item) }.toTypedArray()))
  }

  /** The blocks themselves are a peripheral as well, both directly and on a network. */
  @GameTest(maxTicks = 400)
  fun blocks(helper: GameTestHelper) = with(helper) {
    setBlock(COMPUTER.east(), Blocks.NOTE_BLOCK)
    setBlock(COMPUTER.south(), dan200.computercraft.shared.ModRegistry.Blocks.WIRED_MODEM_FULL.get())
    val sensor = COMPUTER.south(2)
    setBlock(sensor, Blocks.DAYLIGHT_DETECTOR)
    placeNetwork(COMPUTER.south())

    val script = placeComputer(COMPUTER, """
      $useAll
      local notes, sensor = peripheral.find("minecraft:note_block"), peripheral.find("minecraft:daylight_detector")
      expect(notes ~= nil, true, "note block") expect(sensor ~= nil, true, "daylight sensor")
      useNotes(notes) useSensor(sensor, 0)
      expect(sensor.playNote, nil, "playNote of the sensor")
      expect(notes.listModules()[1], "minecraft:note_block", "listModules")

      test.put("remove", true)
      sleep(0.5)
      expect(peripheral.find("minecraft:note_block"), nil, "removed note block")
      expect(sensor.getBlockLight(), 0, "sensor")
    """)
    onSignal(script, "remove") { setBlock(COMPUTER.east(), Blocks.AIR) }
    succeedAfter(script)
  }

  /** Chords are played at once, but large numbers of notes have to wait. */
  @GameTest(maxTicks = 400)
  fun manyNotes(helper: GameTestHelper) = with(helper) {
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_1, listOf(ItemStack(Items.NOTE_BLOCK)))
    succeedAfter(placeComputer(COMPUTER, """
      local p = peripheral.find("manipulator")
      -- Nothing yields here, as another event would be lost otherwise
      os.queueEvent("before")
      for i = 1, 8 do p.playNote("harp", i) end
      expect(os.pullEvent(), "before", "event")

      sleep(0.2)
      -- This counts ticks. The actual time says nothing, as the tests may be running on a slow machine.
      local start = os.clock()
      for i = 1, 80 do p.playNote("harp", i % 25) end
      local time = os.clock() - start
      expect(time > 0.3, true, "time for 80 notes (" .. time .. "s)")

      local done, tasks = 0, {}
      for i = 1, 60 do tasks[i] = function() p.playSound("block.anvil.land", 1, 0.1) done = done + 1 end end
      parallel.waitForAll(table.unpack(tasks))
      expect(done, 60, "parallel sounds")
    """))
  }
}
