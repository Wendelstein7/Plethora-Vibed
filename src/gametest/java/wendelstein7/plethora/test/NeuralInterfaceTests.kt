package wendelstein7.plethora.test

import dan200.computercraft.shared.peripheral.diskdrive.DiskDriveBlockEntity
import dan200.computercraft.shared.ModRegistry
import dan200.computercraft.shared.util.NonNegativeId
import eu.pb4.trinkets.api.TrinketsApi
import wendelstein7.plethora.gameplay.neural.NeuralComputerHandler
import wendelstein7.plethora.gameplay.neural.NeuralHelpers
import wendelstein7.plethora.gameplay.neural.NeuralInterfaceInventory
import wendelstein7.plethora.gameplay.neural.NeuralInterfaceItem
import wendelstein7.plethora.gameplay.neural.NeuralInterfaceScreenHandler
import wendelstein7.plethora.gameplay.registry.ModDataComponents
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import net.fabricmc.fabric.api.gametest.v1.GameTest
import net.minecraft.core.BlockPos
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.Registries
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.nbt.NbtOps
import net.minecraft.network.chat.Component
import net.minecraft.resources.RegistryOps
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.EntityTypes
import net.minecraft.world.inventory.ContainerInput
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.item.alchemy.Potions
import net.minecraft.world.item.enchantment.Enchantments
import net.minecraft.world.level.GameType
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.entity.BannerPatternLayers
import net.minecraft.world.level.block.entity.BannerPatterns
import net.minecraft.world.phys.Vec3

class NeuralInterfaceTests {
  /** Right-clicking with a neural interface should put it on. */
  @GameTest
  fun equipOnUse(helper: GameTestHelper) = with(helper) {
    val player = makeMockServerPlayerInLevel()
    player.setGameMode(GameType.SURVIVAL)
    val stack = ItemStack(ModItems.NEURAL_INTERFACE)
    player.setItemInHand(InteractionHand.MAIN_HAND, stack)
    player.gameMode.useItem(player, level, stack, InteractionHand.MAIN_HAND)

    check(NeuralHelpers.getStack(player).isPresent, "Neural interface is not worn")
    check(player.mainHandItem.isEmpty, "Neural interface is still in the player's hand")
    level.server.playerList.remove(player)
    succeed()
  }

  @GameTest(maxTicks = 300)
  fun modules(helper: GameTestHelper) = with(helper) {
    val enchantments = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
    val patterns = level.registryAccess().lookupOrThrow(Registries.BANNER_PATTERN)
    setBlock(BlockPos(2, 1, 5), Blocks.DIAMOND_ORE)

    val run = wear(
      """
      local p = peripheral.wrap("back")
      expect(#p.listModules(), 5, "listModules")
      expect(type(p.getID()), "string", "getID")

      local owner = p.getMetaOwner()
      expect(owner.food.hunger, 20, "hunger")
      expect(owner.isAlive, true, "isAlive")
      expect(owner.trinkets.head.face[1].getMetadata().name, "plethora:neural_interface", "trinkets")
      expect(owner.potionEffects[1], "Speed", "potionEffects")

      local inv = p.getInventory()
      expect(inv.size(), 36, "size")
      local sword = inv.getItemDetail(1)
      expect(sword.material, "diamond", "material")
      expect(sword.damage, 10, "damage")
      expect(sword.enchantments[1].name, "minecraft:sharpness", "enchantment")
      expect(sword.rawName, "item.minecraft.diamond_sword", "rawName")
      local potion = inv.getItemDetail(2)
      expect(potion.potion, "minecraft:swiftness", "potion")
      expect(potion.effects[1].name, "Speed", "effect")
      expect(potion.effects[1].duration, 180, "duration")
      expect(potion.rawName, "item.minecraft.potion.effect.swiftness", "rawName")
      local banner = inv.getItemDetail(3)
      expect(banner.banner[1].id, "cr", "banner")
      expect(banner.banner[1].colour, "red", "banner colour")
      expect(inv.getItemDetail(4).hunger, 5, "hunger")

      expect(p.getEquipment().size(), 6, "equipment")
      expect(p.getEquipment().list()[1].name, "minecraft:diamond_sword", "held item")
      expect(p.getEquipment().getItemDetail(6).material, "iron", "helmet")
      expect(p.getEnder().size(), 27, "ender")

      local ores, orePos = 0
      for _, b in pairs(p.scan()) do if b.name == "minecraft:diamond_ore" then ores = ores + 1 orePos = b.x .. "," .. b.y .. "," .. b.z end end
      expect(ores, 1, "ores")
      -- Positions are relative to the player's head
      expect(orePos, "0,-1,3", "ore position")
      expect(p.getBlockMeta(0, -1, 3).name, "minecraft:diamond_ore", "getBlockMeta")

      -- 2D canvas
      local c = p.canvas()
      local w, h = c.getSize()
      expect(w, 512, "width") expect(h, 288, "height")
      local r = c.addRectangle(1, 2, 3, 4, 0xFF0000FF)
      expect(r.getColour(), 0xFF0000FF, "colour")
      r.setSize(10, 20)
      local rw, rh = r.getSize()
      expect(rw, 10, "width") expect(rh, 20, "height")
      local poly = c.addPolygon({ 1, 2 }, { 3, 4 }, { 5, 6 })
      expect(poly.getPointCount(), 3, "points")
      poly.insertPoint(7, 8)
      local x, y = poly.getPoint(4)
      expect(x, 7, "x") expect(y, 8, "y")
      poly.insertPoint(1, 9, 10)
      expect(poly.getPoint(1), 9, "x")
      local t = c.addText({ 1, 1 }, "Hello")
      t.setShadow(true)
      expect(t.hasShadow(), true, "shadow")
      local i = c.addItem({ 1, 1 }, "minecraft:diamond")
      expect(i.getItem(), "minecraft:diamond", "item")
      expect(pcall(i.setItem, "Not an item"), false, "invalid item")
      r.remove()
      expect(pcall(r.getColour), false, "removed")
      c.clear()

      -- 3D canvas
      local o = p.canvas3d().create({ 0, 0, 0 })
      local b = o.addBox(0, 0, 0, 1, 1, 1, 0xFF0000A0)
      b.setDepthTested(false)
      expect(b.isDepthTested(), false, "depth tested")
      local f = o.addFrame({ 0, 1, 0 })
      f.addText({ 0, 0 }, "text")
      o.recenter(1, 1, 1)
      o.remove()

      -- Laser. Costs energy, so may block for a while.
      p.fire(0, -90, 0.5)
      """,
      5 to ItemStack(ModItems.GLASSES_MODULE),
      6 to ItemStack(ModItems.INTROSPECTION_MODULE),
      7 to ItemStack(ModItems.SCANNER_MODULE),
      8 to ItemStack(ModItems.SENSOR_MODULE),
      9 to ItemStack(ModItems.LASER_MODULE),
    )

    with(run.first.player.inventory) {
      setItem(0, ItemStack(Items.DIAMOND_SWORD).also {
        it.damageValue = 10
        it.enchant(enchantments.getOrThrow(Enchantments.SHARPNESS), 3)
      })
      setItem(1, PotionContents.createItemStack(Items.POTION, Potions.SWIFTNESS))
      setItem(2, ItemStack(Items.BANNER.pick(DyeColor.WHITE)).also {
        it.set(
          DataComponents.BANNER_PATTERNS,
          BannerPatternLayers.Builder().add(patterns.getOrThrow(BannerPatterns.CROSS), DyeColor.RED).build()
        )
      })
      setItem(3, ItemStack(Items.BREAD, 5))
    }
    run.first.player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, ItemStack(Items.IRON_HELMET))
    run.first.player.addEffect(net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SPEED, 1000))

    succeedAfter(run)
  }

  @GameTest(maxTicks = 200)
  fun kineticModule(helper: GameTestHelper) = with(helper) {
    val run = wear(
      """
      local p = peripheral.wrap("back")
      p.look(90, 30)
      p.launch(0, -90, 1)
      """,
      5 to ItemStack(ModItems.KINETIC_MODULE)
    )
    succeedAfter(run) {
      val player = run.first.player
      checkEquals(90f, player.yRot, "Yaw")
      checkEquals(30f, player.xRot, "Pitch")
      check(player.deltaMovement.y > 0.4, "Player was not launched: ${player.deltaMovement}")
    }
  }

  /** Peripherals work, and can be swapped while the computer is on. */
  @GameTest(maxTicks = 300)
  fun peripherals(helper: GameTestHelper) = with(helper) {
    val run = wear(
      """
      expect(peripheral.getType("bottom"), "modem", "bottom")
      expect(peripheral.call("bottom", "isWireless"), true, "isWireless")
      peripheral.call("bottom", "open", 1)
      expect(peripheral.call("bottom", "isOpen", 1), true, "isOpen")
      expect(peripheral.getType("back"), nil, "back")
      test.put("ready", true)

      local _, side = os.pullEvent("peripheral")
      expect(side, "front", "attached side")
      expect(peripheral.getType("front"), "speaker", "front")
      -- The modem has not been touched
      expect(peripheral.call("bottom", "isOpen", 1), true, "isOpen")
      test.put("ready2", true)

      local _, side = os.pullEvent("peripheral_detach")
      expect(side, "bottom", "detached side")
      expect(peripheral.getType("bottom"), nil, "bottom")
      test.put("ready3", true)

      local _, side = os.pullEvent("peripheral")
      expect(side, "back", "modules")
      expect(peripheral.call("back", "hasModule", "plethora:sensor"), true, "hasModule")
      """,
      0 to ItemStack(ModRegistry.Items.WIRELESS_MODEM_ADVANCED.get())
    )

    var stage = 0
    onEachTick {
      if (!run.first.active) return@onEachTick
      if (stage == 0 && run.second.values.containsKey("ready")) {
        run.first.inventory.setItem(2, ItemStack(ModRegistry.Items.SPEAKER.get()))
        stage++
      } else if (stage == 1 && run.second.values.containsKey("ready2")) {
        run.first.inventory.setItem(0, ItemStack.EMPTY)
        stage++
      } else if (stage == 2 && run.second.values.containsKey("ready3")) {
        run.first.inventory.setItem(5, ItemStack(ModItems.SENSOR_MODULE))
        stage++
      }
    }

    succeedAfter(run)
  }

  /** Items can be inserted and removed using the screen, and survive the neural interface being saved. */
  @GameTest(maxTicks = 200)
  fun screenKeepsItems(helper: GameTestHelper) = with(helper) {
    val run = wear("""os.setComputerLabel("My label") sleep(0.2)""")
    val (wearer, script) = run
    val player = wearer.player
    wearer.tick()

    val computer = NeuralComputerHandler.tryGetServer(wearer.stack, player)
      ?: throw assertionException(Component.literal("Computer is not running"))

    fun open() = NeuralInterfaceScreenHandler.of(1, player.inventory, player, wearer.stack, computer)

    // Shift click everything into the neural interface
    player.inventory.setItem(9, ItemStack(ModItems.SCANNER_MODULE, 2))
    player.inventory.setItem(10, ItemStack(ModRegistry.Items.SPEAKER.get()))
    player.inventory.setItem(11, ItemStack(Items.DIRT))
    var menu = open()
    check(menu.stillValid(player), "Menu is not valid")
    for (i in 9..11) {
      val slot = menu.slots.first { it.container === player.inventory && it.containerSlot == i }
      menu.clicked(slot.index, 0, ContainerInput.QUICK_MOVE, player)
    }
    menu.removed(player)

    checkEquals(Items.DIRT, player.inventory.getItem(11).item, "Dirt should not move")
    check(player.inventory.getItem(10).isEmpty, "Speaker did not move")
    check(wearer.inventory.any { it.item === ModItems.SCANNER_MODULE }, "Module was not saved")
    check(wearer.inventory.any { it.item === ModRegistry.Items.SPEAKER.get() }, "Speaker was not saved")
    check(wearer.stack.has(ModDataComponents.NEURAL_INVENTORY), "Inventory was not saved")

    // Save and load it
    val ops = RegistryOps.create(NbtOps.INSTANCE, level.registryAccess())
    val saved = ItemStack.CODEC.encodeStart(ops, wearer.stack).getOrThrow()
    val loaded = ItemStack.CODEC.parse(ops, saved).getOrThrow()
    val loadedInventory = NeuralInterfaceInventory(loaded, level.registryAccess())
    for (i in 0 until loadedInventory.containerSize) {
      check(ItemStack.matches(wearer.inventory.getItem(i), loadedInventory.getItem(i)), "Slot $i was not saved")
    }
    checkEquals(NeuralInterfaceItem.getComputerID(wearer.stack), NeuralInterfaceItem.getComputerID(loaded), "ID")

    // Take everything out again
    menu = open()
    for (slot in menu.slots.filter { it.container !== player.inventory }) {
      menu.clicked(slot.index, 0, ContainerInput.QUICK_MOVE, player)
    }
    menu.removed(player)
    check(wearer.inventory.isEmpty, "Neural interface is not empty")
    checkEquals(2, player.inventory.countItem(ModItems.SCANNER_MODULE), "Modules")
    checkEquals(1, player.inventory.countItem(ModRegistry.Items.SPEAKER.get()), "Speakers")

    succeedAfter(run) { checkEquals("My label", wearer.stack.hoverName.string, "Label") }
  }

  /** Data stored by modules is saved on the neural interface. */
  @GameTest(maxTicks = 200)
  fun glassesHaveCanvas(helper: GameTestHelper) = with(helper) {
    val run = wear("""peripheral.wrap("back").canvas().addText({ 1, 1 }, "Hello")""", 5 to ItemStack(ModItems.GLASSES_MODULE))
    succeedAfter(run) {
      val data = run.first.stack.get(ModDataComponents.MODULE_DATA)?.copyTag()?.getCompoundOrEmpty("plethora:glasses")
      check(data?.getInt("id")?.isPresent == true, "Canvas ID was not saved")
    }
  }

  /** Calls to modules either succeed or error when the wearer dies, rather than hanging. */
  @GameTest(maxTicks = 300)
  fun survivesDeath(helper: GameTestHelper) = with(helper) {
    spawnWithNoFreeWill(EntityTypes.COW, BlockPos(4, 1, 4))
    val run = wear(
      """
      local p = peripheral.wrap("back")
      p.sense()
      test.put("ready", true)
      -- Continue to make calls until the player dies. These should either succeed or error, but not hang.
      local timer = os.startTimer(3)
      local calls = 0
      parallel.waitForAny(function()
        while true do pcall(p.sense) calls = calls + 1 os.sleep(0) end
      end, function() os.sleep(3) end)
      test.put("calls", calls)
      if calls < 20 then error("Only " .. calls .. " calls") end
      """,
      5 to ItemStack(ModItems.SENSOR_MODULE)
    )
    var killed = false
    onEachTick {
      if (!killed && run.first.active && run.second.values.containsKey("ready")) {
        killed = true
        run.first.player.health = 0f
      }
    }
    succeedAfter(run)
  }
  /** Other computers can use the files of a neural interface, just like those of a pocket computer. */
  @GameTest(maxTicks = 200)
  fun diskDrive(helper: GameTestHelper) = with(helper) {
    val stack = ItemStack(ModItems.NEURAL_INTERFACE)
    stack.set(ModRegistry.DataComponents.COMPUTER_ID.get(), NonNegativeId.Computer(installScript("")))
    val drive = BlockPos(2, 1, 1)
    setBlock(drive, ModRegistry.Blocks.DISK_DRIVE.get())
    getBlockEntity(drive, DiskDriveBlockEntity::class.java).setItem(0, stack)
    succeedAfter(placeComputer(BlockPos(1, 1, 1), """
      local drive = peripheral.find("drive")
      while not drive.hasData() do sleep(0) end
      expect(fs.exists(fs.combine(drive.getMountPath(), "startup.lua")), true, "file of the neural interface")
    """))
  }


  /** Peripherals can save data and change their item. This is kept after a restart, until the item is taken out. */
  @GameTest(maxTicks = 600)
  fun upgradeData(helper: GameTestHelper) = with(helper) {
    val run = wear(
      """
      local book = peripheral.wrap("bottom")
      local note = book.read()
      if note == nil and not fs.exists("restarted") then
        book.write("Buy milk")
        book.rename("Notes")
        expect(book.read(), "Buy milk", "after writing")
        expect(peripheral.call("top", "read"), nil, "other book")
        fs.open("restarted", "w").close()
        test.put("written", true)
        sleep(1000)
      end

      expect(note, "Buy milk", "after restarting")
      test.put("restarted", true)
      -- The test takes out the book, and puts it back in
      os.pullEvent("peripheral_detach")
      os.pullEvent("peripheral")
      expect(peripheral.call("bottom", "read"), nil, "after taking it out")
      peripheral.call("top", "write", "Something else")
      expect(peripheral.call("top", "read"), "Something else", "other book")
      """,
      0 to ItemStack(Items.BOOK), 1 to ItemStack(Items.BOOK)
    )
    val (wearer, script) = run

    onSignal(script, "written", 2) {
      checkEquals("Notes", wearer.inventory.getItem(0).hoverName.string, "Renamed book")
      checkEquals("Book", wearer.inventory.getItem(1).hoverName.string, "Other book")

      // Save and load the item, and start a new computer
      NeuralComputerHandler.tryGetServer(wearer.stack, wearer.player)!!.close()
      val ops = RegistryOps.create(NbtOps.INSTANCE, level.registryAccess())
      val loaded = ItemStack.CODEC.parse(ops, ItemStack.CODEC.encodeStart(ops, wearer.stack).getOrThrow()).getOrThrow()
      loaded.remove(ModRegistry.DataComponents.COMPUTER.get())
      wearer.slot.inventory().setItem(0, loaded)
    }
    var book = ItemStack.EMPTY
    onSignal(script, "restarted", 5) { book = wearer.inventory.removeItem(0, 1) }
    onSignal(script, "restarted", 15) { wearer.inventory.setItem(0, book) }
    succeedAfter(run) { checkEquals("Notes", wearer.inventory.getItem(0).hoverName.string, "Book") }
  }

  /** Peripherals can remove themselves. This should not bring back the item if the screen is open. */
  @GameTest(maxTicks = 400)
  fun upgradeRemovesItself(helper: GameTestHelper) = with(helper) {
    val run = wear(
      """
      test.put("ready", true)
      sleep(0.5)
      peripheral.call("bottom", "write", "Bye")
      peripheral.call("bottom", "useUp")
      expect(peripheral.getType("bottom"), nil, "bottom")
      expect(peripheral.getType("top"), "notebook", "top")
      test.put("removed", true)
      sleep(0.5)
      expect(peripheral.call("bottom", "read"), nil, "new book")
      """,
      0 to ItemStack(Items.BOOK), 1 to ItemStack(Items.BOOK)
    )
    val (wearer, script) = run
    val player = wearer.player
    var menu: NeuralInterfaceScreenHandler? = null
    onSignal(script, "ready") {
      menu = NeuralInterfaceScreenHandler.of(
        1, player.inventory, player, wearer.stack, NeuralComputerHandler.tryGetServer(wearer.stack, player)!!
      )
    }
    onSignal(script, "removed", 2) {
      val slots = menu!!.slots
      check(slots[0].item.isEmpty, "The screen still has ${slots[0].item}")
      check(slots[1].hasItem(), "The screen does not have the other book")

      // Changing something else should not put it back
      player.inventory.setItem(9, ItemStack(ModItems.SCANNER_MODULE))
      menu!!.clicked(slots.first { it.container === player.inventory && it.containerSlot == 9 }.index, 0, ContainerInput.QUICK_MOVE, player)
      check(wearer.inventory.getItem(0).isEmpty, "The book is back")
      check(wearer.inventory.getItem(1).`is`(Items.BOOK), "The other book is gone")
      check(wearer.inventory.getItem(5).`is`(ModItems.SCANNER_MODULE), "The scanner was not inserted")
      wearer.inventory.setItem(0, ItemStack(Items.BOOK))
    }
    succeedAfter(run)
  }

  /** The module with the longest range is used, no matter where it is. */
  @GameTest(maxTicks = 200)
  fun longestRange(helper: GameTestHelper) = with(helper) {
    fun scanner(level: Int) = ItemStack(ModItems.SCANNER_MODULE).also { it.set(ModDataComponents.MODULE_LEVEL, level) }
    val script = """
      expectError("between -14 and 14", peripheral.call, "back", "getBlockMeta", 100, 0, 0)
    """
    val first = wear(script, 5 to scanner(2), 6 to scanner(0), 7 to scanner(1))
    val last = wear(script, 5 to scanner(0), 6 to scanner(1), 7 to scanner(2))
    succeedAfter(first.second, last.second) {
      first.first.remove()
      last.first.remove()
    }
  }
}
