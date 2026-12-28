package wendelstein7.plethora.test

import dan200.computercraft.shared.peripheral.diskdrive.DiskDriveBlockEntity
import dan200.computercraft.shared.ModRegistry
import dan200.computercraft.shared.util.NonNegativeId
import wendelstein7.plethora.Plethora
import wendelstein7.plethora.gameplay.neural.NeuralComputerHandler
import wendelstein7.plethora.gameplay.neural.NeuralHelpers
import wendelstein7.plethora.gameplay.neural.NeuralInterfaceInventory
import wendelstein7.plethora.gameplay.neural.NeuralInterfaceItem
import wendelstein7.plethora.gameplay.neural.NeuralInterfaceScreenHandler
import wendelstein7.plethora.gameplay.registry.ModDataComponents
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import net.fabricmc.fabric.api.gametest.v1.GameTest
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.Registries
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.TagParser
import net.minecraft.network.chat.Component
import net.minecraft.resources.RegistryOps
import net.minecraft.server.level.ServerPlayer
import net.minecraft.util.ProblemReporter
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.EntityTypes
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.inventory.ContainerInput
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.item.alchemy.Potions
import net.minecraft.world.item.enchantment.Enchantments
import net.minecraft.world.level.GameType
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.DispenserBlock
import net.minecraft.world.level.block.entity.BannerPatternLayers
import net.minecraft.world.level.block.entity.BannerPatterns
import net.minecraft.world.level.block.entity.DispenserBlockEntity
import net.minecraft.world.level.storage.TagValueInput
import net.minecraft.world.level.storage.TagValueOutput
import net.minecraft.world.phys.Vec3
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.item.component.CustomData

class NeuralInterfaceTests {
  /** Right-clicking with a neural interface should put it on, and not copy it. */
  @GameTest
  fun equipOnUse(helper: GameTestHelper) = with(helper) {
    val player = makeMockServerPlayerInLevel()
    player.setGameMode(GameType.SURVIVAL)
    val stack = ItemStack(ModItems.NEURAL_INTERFACE)
    player.setItemInHand(InteractionHand.MAIN_HAND, stack)
    player.gameMode.useItem(player, level, stack, InteractionHand.MAIN_HAND)

    check(NeuralHelpers.getStack(player).isPresent, "Neural interface is not worn")
    // This player is in creative mode, in which you would keep any other helmet
    check(player.mainHandItem.isEmpty, "Neural interface is still in the player's hand")
    level.server.playerList.remove(player)
    succeed()
  }

  /** It runs when worn as a helmet, also if Trinkets was only installed afterwards. */
  @GameTest(maxTicks = 200)
  fun wornAsHelmet(helper: GameTestHelper) = with(helper) {
    val player = makeMockServerPlayerInLevel()
    val stack = ItemStack(ModItems.NEURAL_INTERFACE)
    val id = installScript("test.put('ran', true)")
    stack.set(ModRegistry.DataComponents.COMPUTER_ID.get(), NonNegativeId.Computer(id))
    player.setItemSlot(EquipmentSlot.HEAD, stack)
    // Nothing else ticks this player, so this only runs because of the helmet slot
    onEachTick(player::aiStep)
    succeedWhen {
      check(TestApi.states[id]!!.values.containsKey("ran"), "Computer has not started")
      check(NeuralHelpers.getStack(player).orElse(null) === stack, "Neural interface is not worn")
      level.server.playerList.remove(player)
    }
  }

  /** The face slot is used first, and only one neural interface runs at a time. */
  @GameTest
  fun trinketBeforeHelmet(helper: GameTestHelper): Unit = with(helper) {
    if (!hasTrinkets) return succeed()
    val player = makeMockServerPlayerInLevel()
    val helmet = ItemStack(ModItems.NEURAL_INTERFACE)
    val trinket = ItemStack(ModItems.NEURAL_INTERFACE)
    player.setItemSlot(EquipmentSlot.HEAD, helmet)
    putOn(player, trinket)
    player.aiStep()
    check(NeuralHelpers.getStack(player).orElse(null) === trinket, "Trinket is not used")
    check(trinket.has(ModRegistry.DataComponents.COMPUTER.get()), "Trinket is not running")
    check(!helmet.has(ModRegistry.DataComponents.COMPUTER.get()), "Helmet is running")

    // The other one takes over once this is taken off
    putOn(player, ItemStack.EMPTY)
    player.aiStep()
    check(NeuralHelpers.getStack(player).orElse(null) === helmet, "Helmet is not used")
    check(helmet.has(ModRegistry.DataComponents.COMPUTER.get()), "Helmet is not running")
    level.server.playerList.remove(player)
    succeed()
  }

  /** It only fits in the helmet slot without Trinkets, and only players can use it. */
  @GameTest
  fun whoCanWearIt(helper: GameTestHelper) = with(helper) {
    val player = makeMockServerPlayerInLevel()
    val zombie = spawnWithNoFreeWill(EntityTypes.ZOMBIE, BlockPos(4, 1, 4))
    val stack = ItemStack(ModItems.NEURAL_INTERFACE)
    checkEquals(!hasTrinkets, player.isEquippableInSlot(stack, EquipmentSlot.HEAD), "Fits as a helmet")
    checkEquals(!hasTrinkets, player.canEquipWithDispenser(stack), "Dispenser and player")
    checkEquals(false, zombie.isEquippableInSlot(stack, EquipmentSlot.HEAD), "Zombie")
    checkEquals(false, zombie.canEquipWithDispenser(stack), "Dispenser and zombie")

    zombie.setItemSlot(EquipmentSlot.HEAD, stack)
    zombie.aiStep()
    check(!stack.has(ModRegistry.DataComponents.COMPUTER.get()), "It runs on a zombie")

    // Shift-clicking it in the inventory puts it on
    player.inventory.setItem(9, ItemStack(ModItems.NEURAL_INTERFACE))
    player.inventoryMenu.clicked(9, 0, ContainerInput.QUICK_MOVE, player)
    check(NeuralHelpers.getStack(player).isPresent, "Shift-clicking did not put it on")
    check(player.inventory.getItem(9).isEmpty, "Neural interface was duplicated")
    level.server.playerList.remove(player)
    succeed()
  }

  /** Mobs and armour stands can hold on to a neural interface, but it does nothing. */
  @GameTest
  fun onlyRunsOnPlayers(helper: GameTestHelper) = with(helper) {
    for (type in listOf(EntityTypes.ZOMBIE, EntityTypes.PIGLIN, EntityTypes.ARMOR_STAND, EntityTypes.HORSE)) {
      val entity = spawn(type, BlockPos(4, 1, 4)) as LivingEntity
      val stack = ItemStack(ModItems.NEURAL_INTERFACE)
      entity.setItemSlot(EquipmentSlot.HEAD, stack)
      entity.aiStep()
      check(entity.getItemBySlot(EquipmentSlot.HEAD) === stack, "$type lost it")
      check(NeuralHelpers.getStack(entity).isEmpty, "$type is wearing it")
      check(!stack.has(ModRegistry.DataComponents.COMPUTER.get()), "It runs on $type")
      entity.discard()
    }
    succeed()
  }

  /** A worn neural interface is still there after leaving and joining the game. */
  @GameTest
  fun savedWithPlayer(helper: GameTestHelper) = with(helper) {
    fun transfer(from: ServerPlayer, to: ServerPlayer) = ProblemReporter.ScopedCollector(Plethora.log).use { problems ->
      val output = TagValueOutput.createWithContext(problems, level.registryAccess())
      from.saveWithoutId(output)
      to.load(TagValueInput.create(problems, level.registryAccess(), output.buildResult().also { it.remove("UUID") }))
    }
    fun newInterface() = ItemStack(ModItems.NEURAL_INTERFACE).also {
      NeuralInterfaceInventory(it, level.registryAccess()).setItem(5, ItemStack(ModItems.SCANNER_MODULE))
    }

    for (asHelmet in listOf(false, true)) {
      val player = makeMockServerPlayerInLevel()
      val other = makeMockServerPlayerInLevel()
      val stack = newInterface()
      if (asHelmet) player.setItemSlot(EquipmentSlot.HEAD, stack) else putOn(player, stack)
      transfer(player, other)
      val loaded = NeuralHelpers.getStack(other).orElse(ItemStack.EMPTY)
      check(ItemStack.matches(stack, loaded), "Got $loaded, as helmet: $asHelmet")
      level.server.playerList.remove(player)
      level.server.playerList.remove(other)
    }
    succeed()
  }

  /** A player who wore one as a trinket can still join if Trinkets was removed. The item is lost, but nothing else is. */
  @GameTest
  fun trinketsRemoved(helper: GameTestHelper): Unit = with(helper) {
    if (hasTrinkets) return succeed()
    val player = makeMockServerPlayerInLevel()
    val nbt = TagParser.parseCompoundFully(
      """{trinkets: {__version: 1, "head/face": {Items: [{Slot: 0b, id: "plethora:neural_interface", count: 1}]}},
        Inventory: [{Slot: 3b, id: "minecraft:diamond", count: 2}]}"""
    )
    ProblemReporter.ScopedCollector(Plethora.log).use { problems ->
      player.load(TagValueInput.create(problems, level.registryAccess(), nbt))
    }
    player.aiStep()
    check(NeuralHelpers.getStack(player).isEmpty, "Neural interface is worn")
    checkEquals(2, player.inventory.countItem(Items.DIAMOND), "Diamonds")
    level.server.playerList.remove(player)
    succeed()
  }

  /** Right-clicking swaps it with a helmet. With Trinkets you can wear both. */
  @GameTest
  fun equipWithHelmet(helper: GameTestHelper) = with(helper) {
    val player = makeMockServerPlayerInLevel()
    val stack = ItemStack(ModItems.NEURAL_INTERFACE)
    player.setItemSlot(EquipmentSlot.HEAD, ItemStack(Items.IRON_HELMET))
    player.setItemInHand(InteractionHand.MAIN_HAND, stack)
    player.gameMode.useItem(player, level, stack, InteractionHand.MAIN_HAND)
    check(NeuralHelpers.getStack(player).isPresent, "Neural interface is not worn")
    checkEquals(hasTrinkets, player.getItemBySlot(EquipmentSlot.HEAD).`is`(Items.IRON_HELMET), "Still wears the helmet")
    checkEquals(!hasTrinkets, player.mainHandItem.`is`(Items.IRON_HELMET), "Holds the helmet")
    level.server.playerList.remove(player)
    succeed()
  }

  /** Dispensers put it on a player if it is a helmet, and otherwise drop it. */
  @GameTest(maxTicks = 40)
  fun dispenser(helper: GameTestHelper) = with(helper) {
    val player = makeMockServerPlayerInLevel()
    player.snapTo(absoluteVec(Vec3(2.5, 1.0, 3.5)), 0f, 0f)
    val pos = BlockPos(2, 1, 2)
    setBlock(pos, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.SOUTH))
    getBlockEntity(pos, DispenserBlockEntity::class.java).setItem(0, ItemStack(ModItems.NEURAL_INTERFACE))
    setBlock(pos.above(), Blocks.REDSTONE_BLOCK)
    runAtTickTime(20) {
      check(getBlockEntity(pos, DispenserBlockEntity::class.java).isEmpty, "Nothing was dispensed")
      checkEquals(!hasTrinkets, NeuralHelpers.getStack(player).isPresent, "Worn")
      assertItemEntityCountIs(ModItems.NEURAL_INTERFACE, BlockPos(2, 1, 4), 5.0, if (hasTrinkets) 1 else 0)
      level.server.playerList.remove(player)
      succeed()
    }
  }

  /** Copying the item in creative mode gives two of the same computer. These have to share it. */
  @GameTest(maxTicks = 200)
  fun copiedItem(helper: GameTestHelper) = with(helper) {
    val run = wear(
      """
      local p = peripheral.wrap("back")
      test.put("ready", true)
      for i = 1, 20 do pcall(p.scan) sleep(0) end
      """,
      5 to ItemStack(ModItems.SCANNER_MODULE)
    )
    val other = makeMockServerPlayerInLevel()
    onSignal(run.second, "ready") { putOn(other, run.first.stack.copy()) }
    onEachTick(other::aiStep)
    succeedAfter(run) {
      val computer = NeuralComputerHandler.tryGetServer(run.first.stack, run.first.player)
      check(computer != null, "Computer is not running")
      check(NeuralComputerHandler.tryGetServer(NeuralHelpers.getStack(other).get(), other) === computer, "There are two computers")
      level.server.playerList.remove(other)
    }
  }

  /** A program can replace the helmet, which is the neural interface it runs on. Nothing should get lost. */
  @GameTest(maxTicks = 200)
  fun replacesItself(helper: GameTestHelper): Unit = with(helper) {
    if (hasTrinkets) return succeed()
    val run = wear(
      """
      local p = peripheral.wrap("back")
      p.canvas().addText({ 1, 1 }, "Hello")
      p.use(0)
      """,
      0 to ItemStack(ModRegistry.Items.SPEAKER.get()),
      5 to ItemStack(ModItems.KINETIC_MODULE), 6 to ItemStack(ModItems.GLASSES_MODULE)
    )
    val player = run.first.player
    player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack(Items.IRON_HELMET))
    var ticks = 0
    onEachTick {
      if (NeuralHelpers.getStack(player).isPresent || ticks++ != 5) return@onEachTick
      check(player.getItemBySlot(EquipmentSlot.HEAD).`is`(Items.IRON_HELMET), "Helmet was not put on")
      checkEquals(1, player.inventory.countItem(ModItems.NEURAL_INTERFACE), "Neural interfaces")
      val stack = player.inventory.first { it.`is`(ModItems.NEURAL_INTERFACE) }
      val inventory = NeuralInterfaceInventory(stack, level.registryAccess())
      checkEquals(3, (0 until inventory.containerSize).count { !inventory.getItem(it).isEmpty }, "Items inside")
      run.first.remove()
      succeed()
    }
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
      local worn = $hasTrinkets and owner.trinkets.head.face[1] or owner.armor.helmet
      expect(worn.getMetadata().name, "plethora:neural_interface", "worn")
      expect(next(owner.trinkets) ~= nil, $hasTrinkets, "trinkets")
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
      expect(p.getEquipment().getItemDetail(6).material, ${if (hasTrinkets) "\"iron\"" else "nil"}, "helmet")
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
    if (hasTrinkets) run.first.player.setItemSlot(EquipmentSlot.HEAD, ItemStack(Items.IRON_HELMET))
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
      putOn(wearer.player, loaded)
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

  /** The data of modules is part of the item, so it can contain anything. It should not crash the game. */
  @GameTest(maxTicks = 200)
  fun invalidModuleData(helper: GameTestHelper) = with(helper) {
    val run = wear("peripheral.wrap('back').scan()", 5 to ItemStack(ModItems.SCANNER_MODULE))
    val data = CompoundTag()
    data.put("Not an ID!", CompoundTag())
    run.first.stack.set(ModDataComponents.MODULE_DATA, CustomData.of(data))
    succeedAfter(run)
  }

  /** The ID of the canvas is saved and removed together with the module, also when it is attached from another thread. */
  @GameTest(maxTicks = 300)
  fun canvasData(helper: GameTestHelper) = with(helper) {
    fun Wearer.canvas() = stack.get(ModDataComponents.MODULE_DATA)?.copyTag()
      ?.getCompound("plethora:glasses")?.flatMap { it.getInt("id") }?.orElse(null)

    val run = wear("""
      test.put("ready", true)
      while peripheral.isPresent("back") do os.sleep(0) end
    """, 5 to ItemStack(ModItems.GLASSES_MODULE))
    var id: Int? = null
    onSignal(run.second, "ready", 10) {
      id = run.first.canvas()
      check(id != null, "Canvas has no ID")
      NeuralInterfaceInventory(run.first.stack, level.registryAccess()).setItem(5, ItemStack.EMPTY)
    }
    succeedAfter(run) {
      check(id != null, "Module was not removed")
      checkEquals(null, run.first.canvas(), "ID of the removed canvas")
    }
  }

  /** Spectators can't do anything, so neither can their programs. */
  @GameTest(maxTicks = 200)
  fun spectator(helper: GameTestHelper) = with(helper) {
    val cow = spawnWithNoFreeWill(EntityTypes.COW, BlockPos(2, 1, 4))
    cow.isNoGravity = true
    val run = wear("""
      local p = peripheral.wrap("back")
      p.look(0, 30)
      expect(p.use(0), false, "use")
      expect(p.swing(), false, "swing")
    """, 5 to ItemStack(ModItems.KINETIC_MODULE))
    run.first.player.setGameMode(GameType.SPECTATOR)
    succeedAfter(run) { checkEquals(cow.maxHealth, cow.health, "Cow's health") }
  }
}
