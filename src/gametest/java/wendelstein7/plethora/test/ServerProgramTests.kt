package wendelstein7.plethora.test

import com.mojang.authlib.GameProfile
import dan200.computercraft.shared.ModRegistry
import dan200.computercraft.shared.computer.blocks.AbstractComputerBlockEntity
import dan200.computercraft.shared.util.NonNegativeId
import io.netty.channel.embedded.EmbeddedChannel
import wendelstein7.plethora.api.reference.Reference
import wendelstein7.plethora.core.ContextFactory
import wendelstein7.plethora.gameplay.manipulator.ManipulatorBlockEntity
import wendelstein7.plethora.gameplay.modules.BoundPlayer
import wendelstein7.plethora.gameplay.registry.ModDataComponents
import wendelstein7.plethora.gameplay.registry.Registration.ModBlocks
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import java.util.UUID
import net.fabricmc.fabric.api.gametest.v1.GameTest
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.gametest.framework.GameTestAssertException
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.network.Connection
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.PacketFlow
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.network.CommonListenerCookie
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityTypes
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.ExperienceOrb
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.decoration.ItemFrame
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.inventory.ContainerInput
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.item.alchemy.Potions
import net.minecraft.world.level.GameType
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.BedBlock
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.ChestBlock
import net.minecraft.world.level.block.RedstoneLampBlock
import net.minecraft.world.level.block.entity.ChestBlockEntity
import net.minecraft.world.level.block.entity.JukeboxBlockEntity
import net.minecraft.world.level.block.state.properties.BedPart
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.ChestType
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3

/** Runs programs which use manipulators, generic peripherals and pocket computers. */
class ServerProgramTests {
  private fun GameTestHelper.computer(pos: BlockPos) = getBlockEntity(pos, AbstractComputerBlockEntity::class.java)

  /** Place some wired modems in a row, and connect everything which is next to them. */
  private fun GameTestHelper.placeNetwork(vararg modems: BlockPos) {
    for (pos in modems) setBlock(pos, ModRegistry.Blocks.WIRED_MODEM_FULL.get())
    for (pos in modems) useBlock(pos, makeMockPlayer(GameType.SURVIVAL))
  }

  /** Take a module out of a manipulator, or put another one in, by right-clicking it. */
  private fun GameTestHelper.useManipulator(pos: BlockPos, slot: Int, stack: ItemStack = ItemStack.EMPTY) {
    val be = getBlockEntity(pos, ManipulatorBlockEntity::class.java)
    val player = makeMockPlayer(GameType.SURVIVAL)
    player.setItemInHand(InteractionHand.MAIN_HAND, stack)
    val hit = be.manipulatorType.boxesFor(Direction.UP)[slot].center.add(Vec3.atLowerCornerOf(absolutePos(pos)))
    val inserting = !stack.isEmpty
    useBlock(pos, player, BlockHitResult(hit, Direction.UP, absolutePos(pos), true))
    checkEquals(inserting, !be.getStack(slot).isEmpty, "Module in slot $slot")
  }

  private fun GameTestHelper.addPlayer(pos: Vec3): ServerPlayer {
    val player = join(GameProfile(UUID.randomUUID(), "test-mock-player"), null)
    player.snapTo(absoluteVec(pos), 0f, 0f)
    return player
  }

  private fun GameTestHelper.removePlayer(player: ServerPlayer) = level.server.playerList.remove(player)

  @GameTest(maxTicks = 400)
  fun perimeterAlarm(helper: GameTestHelper) = with(helper) {
    placeFloor()
    val lamp = COMPUTER.south().above()
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_1, ModItems.SENSOR_MODULE)
    setBlock(COMPUTER.south(), ModBlocks.REDSTONE_INTEGRATOR)
    setBlock(lamp, Blocks.REDSTONE_LAMP)
    spawnWithNoFreeWill(EntityTypes.VILLAGER, BlockPos(5, 1, 2))

    var husk: Entity? = null
    val script = placeComputer(COMPUTER, script("perimeter_alarm"))
    onSignal(script, "ready") {
      assertBlockProperty(lamp, RedstoneLampBlock.LIT, false)
      husk = spawnWithNoFreeWill(EntityTypes.HUSK, BlockPos(5, 1, 5))
    }
    onSignal(script, "alarm") {
      assertBlockProperty(lamp, RedstoneLampBlock.LIT, true)
      husk!!.discard()
    }
    onSignal(script, "calm") { assertBlockProperty(lamp, RedstoneLampBlock.LIT, false) }
    succeedAfter(script)
  }

  @GameTest(maxTicks = 800)
  fun furnaceArray(helper: GameTestHelper) = with(helper) {
    setBlock(BlockPos(2, 2, 2), Blocks.FURNACE)
    setBlock(BlockPos(3, 2, 2), Blocks.FURNACE)
    setBlock(BlockPos(4, 2, 2), Blocks.BLAST_FURNACE)
    setBlock(BlockPos(5, 2, 2), Blocks.CHEST)
    val chest = getBlockEntity(BlockPos(5, 2, 2), ChestBlockEntity::class.java)
    chest.setItem(0, ItemStack(Items.RAW_IRON, 3))
    chest.setItem(1, ItemStack(Items.COAL, 3))
    placeNetwork(BlockPos(2, 1, 2), BlockPos(3, 1, 2), BlockPos(4, 1, 2), BlockPos(5, 1, 2))
    succeedAfter(placeComputer(COMPUTER, script("furnace_array"))) { checkEquals(3, chest.count(Items.IRON_INGOT), "Ingots") }
  }

  @GameTest(maxTicks = 1000)
  fun brewery(helper: GameTestHelper) = with(helper) {
    setBlock(BlockPos(2, 2, 2), Blocks.BREWING_STAND)
    setBlock(BlockPos(3, 2, 2), Blocks.CHEST)
    setBlock(BlockPos(4, 2, 2), Blocks.OAK_SIGN)
    val chest = getBlockEntity(BlockPos(3, 2, 2), ChestBlockEntity::class.java)
    for (i in 0..2) chest.setItem(i, PotionContents.createItemStack(Items.POTION, Potions.AWKWARD))
    chest.setItem(3, ItemStack(Items.SUGAR))
    chest.setItem(4, ItemStack(Items.BLAZE_POWDER))
    placeNetwork(BlockPos(2, 1, 2), BlockPos(3, 1, 2), BlockPos(4, 1, 2))
    succeedAfter(placeComputer(COMPUTER, script("brewery")))
  }

  @GameTest(maxTicks = 800)
  fun storageNetwork(helper: GameTestHelper) = with(helper) {
    val player = addPlayer(Vec3(6.5, 1.0, 6.5))
    for (i in 0..33) player.inventory.setItem(i, ItemStack(Items.COBBLESTONE, 64))
    player.inventory.setItem(34, ItemStack(Items.IRON_BOOTS))
    player.inventory.setItem(35, ItemStack(Items.DIAMOND, 5))

    val module = ItemStack(ModItems.INTROSPECTION_MODULE)
    module.set(ModDataComponents.BOUND_PLAYER, BoundPlayer.of(player.gameProfile))
    placeManipulator(BlockPos(2, 2, 2), ModBlocks.MANIPULATOR_MARK_1, listOf(module))
    setBlock(BlockPos(3, 2, 2), Blocks.BARREL)
    val chest = Blocks.CHEST.defaultBlockState()
    setBlock(BlockPos(5, 2, 2), chest.setValue(ChestBlock.TYPE, ChestType.LEFT))
    setBlock(BlockPos(6, 2, 2), chest.setValue(ChestBlock.TYPE, ChestType.RIGHT))
    placeNetwork(BlockPos(2, 1, 2), BlockPos(3, 1, 2), BlockPos(4, 1, 2), BlockPos(5, 1, 2))

    val script = placeComputer(COMPUTER, script("storage_network"))
    succeedAfter(script) {
      checkEquals(Items.IRON_BOOTS, player.getItemBySlot(EquipmentSlot.FEET).item, "Boots")
      checkEquals(7, player.enderChestInventory.count(Items.COBBLESTONE), "Cobblestone in the ender chest")
      checkEquals(5, player.inventory.count(Items.COBBLESTONE), "Cobblestone")
      removePlayer(player)
    }
  }

  @GameTest(maxTicks = 400)
  fun networkChanges(helper: GameTestHelper) = with(helper) {
    val manipulator = BlockPos(2, 2, 2)
    val integrator = BlockPos(3, 2, 2)
    placeManipulator(manipulator, ModBlocks.MANIPULATOR_MARK_2, ModItems.SCANNER_MODULE)
    setBlock(integrator, ModBlocks.REDSTONE_INTEGRATOR)
    val modems = arrayOf(BlockPos(2, 1, 2), BlockPos(3, 1, 2))
    for (pos in modems) setBlock(pos, ModRegistry.Blocks.WIRED_MODEM_FULL.get())
    useBlock(modems[1], makeMockPlayer(GameType.SURVIVAL))

    val script = placeComputer(COMPUTER, script("network_changes"))
    onSignal(script, "connect") { useBlock(modems[0], makeMockPlayer(GameType.SURVIVAL)) }
    onSignal(script, "module") { useManipulator(manipulator, 2, ItemStack(ModItems.SENSOR_MODULE)) }
    onSignal(script, "redstone") { setBlock(integrator.south(), Blocks.REDSTONE_BLOCK) }
    onSignal(script, "disconnect", 7) { useBlock(modems[0], makeMockPlayer(GameType.SURVIVAL)) }
    succeedAfter(script)
  }

  @GameTest(maxTicks = 800)
  fun sharedManipulator(helper: GameTestHelper) = with(helper) {
    placeFloor()
    val cow = spawnWithNoFreeWill(EntityTypes.COW, BlockPos(5, 1, 5))
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_2, ModItems.SCANNER_MODULE, ModItems.SENSOR_MODULE)
    fun code(first: Boolean) = "local cow, first = '${cow.uuid}', $first\n${script("shared_manipulator")}"
    val first = placeComputer(COMPUTER, code(true))
    val second = placeComputer(MANIPULATOR.east(), code(false))
    succeedAfter(second) {
      check(first.error == null, "First script failed: ${first.error}")
      check(first.values.containsKey("done"), "First script did not finish")
    }
  }

  @GameTest(maxTicks = 1200)
  fun manyCalls(helper: GameTestHelper) = with(helper) {
    for (x in 0..5) for (z in 0..5) {
      setBlock(BlockPos(x, 0, z), if ((x + z) % 2 == 0) Blocks.GOLD_BLOCK else Blocks.IRON_BLOCK)
    }
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_2, ModItems.SCANNER_MODULE, ModItems.LASER_MODULE)
    succeedAfter(placeComputer(COMPUTER, script("many_calls")))
  }

  @GameTest(maxTicks = 1000)
  fun reboots(helper: GameTestHelper) = with(helper) {
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_1, ModItems.LASER_MODULE)
    val script = placeComputer(COMPUTER, script("reboots"))
    onSignal(script, "turnOff", 40) { computer(COMPUTER).serverComputer!!.shutdown() }
    onSignal(script, "turnOff", 60) { computer(COMPUTER).serverComputer!!.turnOn() }
    succeedAfter(script)
  }

  @GameTest(maxTicks = 400)
  fun removeModule(helper: GameTestHelper) = with(helper) {
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_2, ModItems.SENSOR_MODULE, ModItems.LASER_MODULE)
    val script = placeComputer(COMPUTER, script("remove_module"))
    onSignal(script, "remove", 50) { useManipulator(MANIPULATOR, 1) }
    onSignal(script, "insert") { useManipulator(MANIPULATOR, 1, ItemStack(ModItems.LASER_MODULE)) }
    succeedAfter(script) { assertItemEntityCountIs(ModItems.LASER_MODULE, MANIPULATOR, 3.0, 1) }
  }

  /** The manipulator keeps working if one of two modules of the same kind is removed. */
  @GameTest(maxTicks = 400)
  fun sameModules(helper: GameTestHelper) = with(helper) {
    placeFloor()
    val cow = spawnWithNoFreeWill(EntityTypes.COW, BlockPos(5, 1, 5))
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_2, ModItems.SENSOR_MODULE, ModItems.SENSOR_MODULE)
    val script = placeComputer(COMPUTER, "local cow = '${cow.uuid}'\n${script("same_modules")}")
    onSignal(script, "remove") { useManipulator(MANIPULATOR, 0) }
    onSignal(script, "insert") { useManipulator(MANIPULATOR, 0, ItemStack(ModItems.SENSOR_MODULE)) }
    succeedAfter(script)
  }

  @GameTest(maxTicks = 400)
  fun offlineOwner(helper: GameTestHelper) = helper.offlineOwner(false)

  /** The manipulator is loaded before its owner joins, such as after restarting a server. */
  @GameTest(maxTicks = 400)
  fun ownerJoinsLater(helper: GameTestHelper) = helper.offlineOwner(true)

  private fun GameTestHelper.offlineOwner(joinsLater: Boolean) {
    var player = addPlayer(Vec3(6.5, 1.0, 6.5))
    val profile = player.gameProfile
    player.inventory.setItem(0, ItemStack(Items.COBBLESTONE, 5))
    player.inventory.setItem(1, ItemStack(Items.BREAD))
    if (joinsLater) removePlayer(player)

    val module = ItemStack(ModItems.INTROSPECTION_MODULE)
    module.set(ModDataComponents.BOUND_PLAYER, BoundPlayer.of(profile))
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_2, listOf(module, ItemStack(ModItems.SENSOR_MODULE)))
    setBlock(COMPUTER.above(), Blocks.CHEST)
    val chest = getBlockEntity(COMPUTER.above(), ChestBlockEntity::class.java)
    chest.setItem(0, ItemStack(Items.DIRT, 3))

    val script = placeComputer(COMPUTER, "local id, joinsLater = '${profile.id}', $joinsLater\n${script("offline_owner")}")
    onSignal(script, "join") { player = join(profile, player) }
    onSignal(script, "leave") { removePlayer(player) }
    onSignal(script, "rejoin") { player = join(profile, player) }
    succeedAfter(script) {
      checkEquals(2, chest.count(Items.COBBLESTONE), "Cobblestone in chest")
      checkEquals(3, chest.count(Items.DIRT), "Dirt in chest")
      checkEquals(2, player.inventory.count(Items.COBBLESTONE), "Cobblestone")
      checkEquals(0, player.inventory.count(Items.BREAD), "Bread")
      removePlayer(player)
    }
  }

  /** Lasers are fired by the wearer, rather than by the player who another module is bound to. */
  @GameTest(maxTicks = 300)
  fun boundModuleWithLaser(helper: GameTestHelper) = with(helper) {
    placeFloor()
    val other = addPlayer(Vec3(6.5, 1.0, 2.5))
    val module = ItemStack(ModItems.INTROSPECTION_MODULE)
    module.set(ModDataComponents.BOUND_PLAYER, BoundPlayer.of(other.gameProfile))
    for (x in listOf(2, 6)) setBlock(BlockPos(x, 2, 6), Blocks.STONE)

    val run = wear(
      """peripheral.wrap("back").fire(0, 0, 2) sleep(0.5)""", 5 to ItemStack(ModItems.LASER_MODULE), 6 to module
    )
    succeedAfter(run) {
      assertBlockPresent(Blocks.AIR, BlockPos(2, 2, 6))
      assertBlockPresent(Blocks.STONE, BlockPos(6, 2, 6))
      removePlayer(other)
    }
  }

  /** Add a player to the server, with the items that they had when they left. */
  private fun GameTestHelper.join(profile: GameProfile, previous: ServerPlayer?): ServerPlayer {
    val cookie = CommonListenerCookie.createInitial(profile, false)
    val player = ServerPlayer(level.server, level, profile, cookie.clientInformation())
    val connection = Connection(PacketFlow.SERVERBOUND)
    EmbeddedChannel(connection)
    level.server.playerList.placeNewPlayer(connection, player, cookie)
    player.setGameMode(GameType.SURVIVAL)
    previous?.let { player.inventory.replaceWith(it.inventory) }
    return player
  }

  /** A pocket computer keeps working while it's moved around, dropped and upgraded. */
  @GameTest(maxTicks = 1000)
  fun mobRadar(helper: GameTestHelper) = with(helper) {
    placeFloor()
    val target = spawnWithNoFreeWill(EntityTypes.HUSK, BlockPos(4, 1, 6))
    val first = addPlayer(Vec3(2.5, 1.0, 2.5))
    val second = addPlayer(Vec3(6.5, 1.0, 6.5))

    // The position is relative to the entity which is carrying the computer
    val steps = listOf(
      "start" to "2 4", "slot" to "2 4", "drop" to "0 1", "pickUp" to "-2 0", "unequip" to "no sensor", "craft" to "-2 0",
      "lectern" to "no sensor", "takeLectern" to "-2 0"
    )
    val script = installScript(
      """
      local target = '${target.uuid}'
      local steps = { ${steps.joinToString { (a, b) -> "{ '$a', '$b' }" }} }
      ${script("mob_radar")}
      """
    )
    val state = TestApi.states[script]!!

    val item = ModRegistry.Items.POCKET_COMPUTER_ADVANCED.get()
    val initial = ItemStack(item)
    initial.set(ModRegistry.DataComponents.COMPUTER_ID.get(), NonNegativeId.Computer(script))
    initial.set(ModRegistry.DataComponents.ON.get(), true)
    first.inventory.setItem(0, initial)
    first.inventory.setItem(1, ItemStack(ModItems.SENSOR_MODULE))

    onEachTick { for (player in listOf(first, second)) player.tickInventory() }
    fun ServerPlayer.takeComputer() =
      inventory.removeItemNoUpdate((0 until inventory.containerSize).first { inventory.getItem(it).item === item })
    fun pickUp(player: ServerPlayer) {
      val entity = getEntities(EntityTypes.ITEM).single { it.item.item === item }
      player.inventory.setItem(3, entity.item.copy())
      entity.discard()
    }

    onSignal(state, "slot") { first.inventory.setItem(5, first.takeComputer()) }
    onSignal(state, "drop") {
      val pos = absoluteVec(Vec3(4.5, 1.0, 5.5))
      val entity = ItemEntity(level, pos.x, pos.y, pos.z, first.takeComputer(), 0.0, 0.0, 0.0)
      entity.setNeverPickUp()
      level.addFreshEntity(entity)
    }
    onSignal(state, "pickUp") { pickUp(second) }
    onSignal(state, "craft") {
      // Combine it with the sensor in the player's own crafting grid. The computer remains on while doing so.
      val menu = second.inventoryMenu
      menu.getSlot(1).set(second.takeComputer())
      menu.getSlot(3).set(second.inventory.first { it.item === ModItems.SENSOR_MODULE }.split(1))
      menu.clicked(0, 0, ContainerInput.QUICK_MOVE, second)
    }

    val lectern = BlockPos(6, 1, 5)
    setBlock(lectern, Blocks.LECTERN)
    fun useLectern() {
      val hit = BlockHitResult(Vec3.atCenterOf(absolutePos(lectern)), Direction.UP, absolutePos(lectern), false)
      second.gameMode.useItemOn(second, level, second.mainHandItem, InteractionHand.MAIN_HAND, hit)
    }
    onSignal(state, "lectern") {
      second.setItemInHand(InteractionHand.MAIN_HAND, second.takeComputer())
      useLectern()
      check(second.mainHandItem.isEmpty, "Computer is not on the lectern")
    }
    onSignal(state, "takeLectern") {
      second.isShiftKeyDown = true
      useLectern()
      pickUp(second)
    }

    succeedAfter(state) {
      removePlayer(first)
      removePlayer(second)
    }
  }

  /** Mock players are not ticked by themselves. */
  private fun ServerPlayer.tickInventory() {
    for (i in 0 until inventory.containerSize) {
      val stack = inventory.getItem(i)
      val slot = if (i == inventory.selectedSlot) EquipmentSlot.MAINHAND else null
      if (!stack.isEmpty) stack.inventoryTick(level(), this, slot)
    }
  }

  @GameTest(maxTicks = 400)
  fun staleReferences(helper: GameTestHelper) = with(helper) {
    placeFloor()
    val zombie = spawnWithNoFreeWill(EntityTypes.HUSK, BlockPos(5, 1, 5))
    val helmet = ItemStack(Items.IRON_HELMET)
    zombie.setItemSlot(EquipmentSlot.HEAD, helmet)
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_1, ModItems.SENSOR_MODULE)

    val script = placeComputer(COMPUTER, "local ids = { zombie = '${zombie.uuid}' }\n${script("stale_references")}")
    onSignal(script, "change") { zombie.setItemSlot(EquipmentSlot.HEAD, ItemStack(Items.GOLDEN_HELMET)) }
    onSignal(script, "remove") { zombie.discard() }
    onSignal(script, "break") { setBlock(MANIPULATOR, Blocks.AIR) }
    succeedAfter(script)
  }

  @GameTest(maxTicks = 300)
  fun unusualEntities(helper: GameTestHelper) = with(helper) {
    placeFloor()
    val commands = mapOf(
      "villager" to "~5.5 ~1 ~5.5 {NoAI:1b,CustomName:\"Trader Joe\"," +
        "VillagerData:{profession:\"librarian\",level:5,type:\"plains\"}}",
      "donkey" to "~2.5 ~1 ~6.5 {NoAI:1b,Tame:1b,ChestedHorse:1b,Items:[{Slot:0b,id:\"diamond\",count:3}]," +
        "equipment:{saddle:{id:\"saddle\"}}}",
      "armor_stand" to "~4.5 ~1 ~6.5 {ShowArms:1b,equipment:{chest:{id:\"diamond_chestplate\"},mainhand:{id:\"stick\"}}}",
      "oak_boat" to "~6.5 ~1 ~2.5 {}",
      "item_frame" to "~5.5 ~1 ~3.5 {Facing:1b,Item:{id:\"clock\",count:1}}",
      "experience_orb" to "~4.5 ~1 ~4.5 {Value:5}",
      "end_crystal" to "~6.5 ~4 ~6.5 {ShowBottom:0b}",
      "tnt" to "~1.5 ~1 ~6.5 {fuse:10000}",
      "falling_block" to "~2.5 ~5 ~2.5 {NoGravity:1b,Time:-10000,BlockState:{Name:\"sand\"}}",
      "text_display" to "~2.5 ~3 ~4.5 {text:\"Hi\"}",
      "marker" to "~2.5 ~3 ~4.5 {}",
      "ender_dragon" to "~4.5 ~5 ~4.5 {NoAI:1b}",
      "wither" to "~4.5 ~4 ~4.5 {NoAI:1b,NoGravity:1b,Silent:1b}",
      "chest_minecart" to "~6.5 ~1 ~4.5 {Items:[{Slot:0b,id:\"emerald\",count:3}]}",
      "slime" to "~1.5 ~1 ~4.5 {NoAI:1b,Size:0}",
      "arrow" to "~3.5 ~1 ~5.5 {}",
    )
    val ids = commands.keys.associateWith { UUID.randomUUID() }.toMutableMap()
    fun uuid(id: UUID) = longArrayOf(id.mostSignificantBits, id.leastSignificantBits)
      .joinToString(",", "UUID:[I;", "]") { "${(it shr 32).toInt()},${it.toInt()}" }
    for ((name, command) in commands) {
      command("summon $name ${command.substringBefore("{")}{${uuid(ids[name]!!)},${command.substringAfter("{")}")
    }
    ids["boat"] = ids.remove("oak_boat")!!

    val spider = spawnWithNoFreeWill(EntityTypes.SPIDER, BlockPos(1, 1, 1))
    val skeleton = spawnWithNoFreeWill(EntityTypes.SKELETON, BlockPos(1, 1, 1))
    skeleton.startRiding(spider)
    ids["spider"] = spider.uuid
    ids["skeleton"] = skeleton.uuid

    val player = addPlayer(Vec3(5.5, 1.0, 1.5))
    player.inventory.selectedSlot = 3
    val spectator = addPlayer(Vec3(4.5, 1.0, 1.5))
    spectator.setGameMode(GameType.SPECTATOR)

    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_1, ModItems.SENSOR_MODULE)
    val table = ids.entries.joinToString { (name, id) -> "$name = '$id'" }
    val script = placeComputer(
      COMPUTER,
      "local ids, player, spectator = { $table }, '${player.uuid}', '${spectator.uuid}'\n${script("unusual_entities")}"
    )
    succeedAfter(script) {
      removePlayer(player)
      removePlayer(spectator)
      killAllEntities()
    }
  }

  /** Every single block can be scanned. */
  @GameTest(maxTicks = 600)
  fun unusualBlocks(helper: GameTestHelper) = with(helper) {
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_1, ModItems.SCANNER_MODULE)
    val script = placeComputer(COMPUTER, script("unusual_blocks"))
    val area = BlockPos.betweenClosed(3, 3, 3, 6, 6, 6).map(BlockPos::immutable)
    val batches = BuiltInRegistries.BLOCK.map { it.stateDefinition.possibleStates.last() }.chunked(area.size)
    var next = 0
    onEachTick {
      if (next > batches.size || script.values["batches"] != next.toDouble()) return@onEachTick
      val batch = batches.getOrNull(next++).orEmpty()
      area.forEachIndexed { i, pos ->
        val state = batch.getOrNull(i) ?: Blocks.AIR.defaultBlockState()
        // Many of these blocks would otherwise break or fall immediately
        level.setBlock(absolutePos(pos), state, Block.UPDATE_SKIP_ALL_SIDEEFFECTS)
      }
      val names = batch.mapIndexed { i, state ->
        val pos = area[i].subtract(MANIPULATOR)
        // Some blocks, such as frogspawn, may remove themselves when they're not in the right place
        val fragile = !state.canSurvive(level, absolutePos(area[i]))
        val name = BuiltInRegistries.BLOCK.getKey(state.block).toString()
        mapOf("x" to pos.x, "y" to pos.y, "z" to pos.z, "name" to name, "fragile" to fragile)
      }
      computer(COMPUTER).serverComputer!!.queueEvent("blocks", arrayOf(names))
    }
    succeedAfter(script)
  }

  private class Shot(
    val name: String, val yaw: Double = 0.0, val pitch: Double = 0.0, val potency: Double = 5.0,
    val setup: () -> Unit, val check: () -> Unit
  )

  /** Fire shots at various targets, one after the other. The laser starts at 3.5, 2.5, 1.5 and is fired to the south. */
  private fun GameTestHelper.shootingRange(vararg shots: Shot) {
    placeFloor()
    val manipulator = BlockPos(3, 2, 1)
    val computer = BlockPos(2, 2, 1)
    placeManipulator(manipulator, ModBlocks.MANIPULATOR_MARK_1, ModItems.LASER_MODULE)
    val script = placeComputer(computer, script("shooting_range"))

    var next = 0
    onEachTick {
      val done = next == 0 && script.values.containsKey("ready") || next > 0 && script.values.containsKey("shot$next")
      if (!done || next > shots.size) return@onEachTick
      if (next > 0) {
        val shot = shots[next - 1]
        try {
          shot.check()
        } catch (e: GameTestAssertException) {
          throw assertionException(Component.literal("${shot.name}: ${e.message}"))
        }
      }

      // Clean up everything, for the next target
      for (pos in BlockPos.betweenClosed(1, 1, 3, 6, 5, 7)) setBlock(pos, Blocks.AIR)
      getEntities(EntityTypes.ITEM).forEach { it.discard() }
      val shot = shots.getOrNull(next++)
      shot?.setup()
      val event = shot?.let { arrayOf<Any>("shot$next", it.yaw, it.pitch, it.potency) } ?: arrayOf<Any>("stop")
      computer(computer).serverComputer!!.queueEvent("shoot", event)
    }
    succeedAfter(script)
  }

  private fun GameTestHelper.countDrops(item: Item) =
    getEntities(EntityTypes.ITEM).filter { it.item.item === item }.sumOf { it.item.count }

  private fun GameTestHelper.checkDrops(vararg drops: Pair<Item, Int>) {
    for ((item, count) in drops) checkEquals(count, countDrops(item), "Dropped $item")
    checkEquals(drops.sumOf { it.second }, getEntities(EntityTypes.ITEM).sumOf { it.item.count }, "All drops")
  }

  @GameTest(maxTicks = 1500)
  fun lasersHitBlocks(helper: GameTestHelper) = with(helper) {
    val target = BlockPos(3, 2, 5)
    val behind = BlockPos(3, 2, 7)
    fun gone(vararg drops: Pair<Item, Int>) = {
      assertBlockPresent(Blocks.AIR, target)
      checkDrops(*drops)
    }

    shootingRange(
      Shot("glass", potency = 0.5, setup = { setBlock(target, Blocks.GLASS) }, check = gone()),
      Shot("too hard", potency = 1.0, setup = { setBlock(target, Blocks.STONE) }, check = {
        assertBlockPresent(Blocks.STONE, target)
      }),
      Shot("chest", setup = {
        setBlock(target, Blocks.CHEST)
        getBlockEntity(target, ChestBlockEntity::class.java).setItem(3, ItemStack(Items.DIAMOND, 7))
      }, check = gone(Items.CHEST to 1, Items.DIAMOND to 7)),
      Shot("manipulator", setup = {
        placeManipulator(target, ModBlocks.MANIPULATOR_MARK_2, ModItems.SCANNER_MODULE, ModItems.SENSOR_MODULE)
      }, check = gone(ModItems.MANIPULATOR_MARK_2 to 1, ModItems.SCANNER_MODULE to 1, ModItems.SENSOR_MODULE to 1)),
      Shot("running turtle", setup = {
        placeTurtle(target, "while true do sleep(1) end") {
          it.setItem(0, ItemStack(Items.DIRT, 9))
          it.setItem(15, ItemStack(Items.EMERALD, 2))
        }
      }, check = gone(ModRegistry.Items.TURTLE_ADVANCED.get() to 1, Items.DIRT to 9, Items.EMERALD to 2)),
      Shot("door", setup = {
        setBlock(target.below(), Blocks.STONE)
        val door = Blocks.OAK_DOOR.defaultBlockState()
        setBlock(target, door)
        setBlock(target.above(), door.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER))
      }, check = {
        assertBlockPresent(Blocks.AIR, target.above())
        gone(Items.OAK_DOOR to 1)()
      }),
      Shot("bed", setup = {
        val bed = Blocks.BED.pick(DyeColor.RED).defaultBlockState().setValue(BedBlock.FACING, Direction.EAST)
        setBlock(target, bed.setValue(BedBlock.PART, BedPart.FOOT))
        setBlock(target.east(), bed.setValue(BedBlock.PART, BedPart.HEAD))
      }, check = {
        assertBlockPresent(Blocks.AIR, target.east())
        gone(Items.BED.pick(DyeColor.RED) to 1)()
      }),
      Shot("double chest", setup = {
        val chest = Blocks.CHEST.defaultBlockState()
        setBlock(target, chest.setValue(ChestBlock.TYPE, ChestType.LEFT))
        setBlock(target.east(), chest.setValue(ChestBlock.TYPE, ChestType.RIGHT))
        getBlockEntity(target, ChestBlockEntity::class.java).setItem(0, ItemStack(Items.DIAMOND, 2))
        getBlockEntity(target.east(), ChestBlockEntity::class.java).setItem(0, ItemStack(Items.EMERALD, 2))
      }, check = {
        assertBlockPresent(Blocks.CHEST, target.east())
        gone(Items.CHEST to 1, Items.DIAMOND to 2)()
      }),
      Shot("jukebox", setup = {
        setBlock(target, Blocks.JUKEBOX)
        getBlockEntity(target, JukeboxBlockEntity::class.java).setTheItem(ItemStack(Items.MUSIC_DISC_CAT))
      }, check = gone(Items.JUKEBOX to 1, Items.MUSIC_DISC_CAT to 1)),
      Shot("water", potency = 2.0, setup = {
        setBlock(target, Blocks.WATER)
        setBlock(behind, Blocks.STONE)
      }, check = { assertBlockPresent(Blocks.AIR, behind) }),
      Shot("plants", potency = 2.0, setup = {
        setBlock(target.below(), Blocks.DIRT)
        setBlock(target, Blocks.POPPY)
        setBlock(behind, Blocks.STONE)
      }, check = {
        assertBlockPresent(Blocks.POPPY, target)
        assertBlockPresent(Blocks.AIR, behind)
      }),
      Shot("several blocks", setup = {
        for (z in 4..7) setBlock(BlockPos(3, 2, z), Blocks.STONE)
      }, check = {
        // 5 is enough for 3 blocks with a hardness of 1.5
        for (z in 4..6) assertBlockPresent(Blocks.AIR, BlockPos(3, 2, z))
        assertBlockPresent(Blocks.STONE, behind)
        checkDrops(Items.COBBLESTONE to 3)
      }),
      Shot("obsidian", potency = 5.0, setup = { setBlock(target, Blocks.OBSIDIAN) }, check = {
        assertBlockPresent(Blocks.OBSIDIAN, target)
      }),
      Shot("nether portal", setup = {
        // The bottom of the frame is part of the floor
        for (x in 2..5) for (y in 1..5) {
          if (x == 2 || x == 5 || y == 1 || y == 5) setBlock(BlockPos(x, y, 6), Blocks.OBSIDIAN)
        }
        setBlock(BlockPos(3, 2, 7), Blocks.OBSIDIAN)
      }, check = { assertBlockPresent(Blocks.NETHER_PORTAL, BlockPos(3, 2, 6)) }),
      Shot("slab", pitch = 20.0, potency = 2.0, setup = { setBlock(target.below(), Blocks.OAK_SLAB) }, check = {
        assertBlockPresent(Blocks.AIR, target.below())
        checkDrops(Items.OAK_SLAB to 1)
      }),
      // Fences are 1.5 blocks high, and this hits the part which is above the block itself
      Shot("fence", pitch = 34.1, potency = 2.0, setup = { setBlock(BlockPos(3, 0, 4), Blocks.OAK_FENCE) }, check = {
        assertBlockPresent(Blocks.AIR, BlockPos(3, 0, 4))
        checkDrops(Items.OAK_FENCE to 1)
      }),
    )
  }

  @GameTest(maxTicks = 1500)
  fun lasersHitEntities(helper: GameTestHelper) = with(helper) {
    val target = BlockPos(3, 2, 5)
    val feet = target.below()
    val behind = BlockPos(3, 2, 7)
    val player = addPlayer(Vec3(3.5, 1.0, 5.5))
    player.snapTo(absoluteVec(Vec3(0.5, 1.0, 0.5)))
    fun move() = player.snapTo(absoluteVec(Vec3(3.5, 1.0, 5.5)))
    lateinit var entity: Entity

    shootingRange(
      Shot("armour stand", setup = {
        val stand = spawn(EntityTypes.ARMOR_STAND, feet)
        stand.setItemSlot(EquipmentSlot.CHEST, ItemStack(Items.IRON_CHESTPLATE))
        entity = stand
      }, check = { entity.discard() }),
      Shot("item frame", setup = {
        setBlock(behind, Blocks.STONE)
        val frame = ItemFrame(level, absolutePos(behind.north()), Direction.NORTH)
        frame.item = ItemStack(Items.CLOCK)
        level.addFreshEntity(frame)
        entity = frame
      }, check = { entity.discard() }),
      Shot("kill", setup = {
        entity = spawnWithNoFreeWill(EntityTypes.COW, feet).also { it.health = 1f }
      }, check = {
        val cow = entity as LivingEntity
        check(cow.isDeadOrDying, "Cow is alive")
        checkEquals(OWNER.name, cow.killCredit?.name?.string, "Killer")
        checkEquals(OWNER.id, cow.killCredit?.uuid, "Killer")
        check(countDrops(Items.BEEF) + countDrops(Items.COOKED_BEEF) > 0, "No beef")
        killAllEntitiesOfClass(ExperienceOrb::class.java)
      }),
      Shot("survival player", potency = 1.0, setup = { move() }, check = {
        check(player.health < player.maxHealth, "Player is not hurt")
        player.health = player.maxHealth
        player.setGameMode(GameType.CREATIVE)
      }),
      Shot("creative player", potency = 1.0, setup = { move() }, check = {
        checkEquals(player.maxHealth, player.health, "Health")
        player.setGameMode(GameType.SPECTATOR)
      }),
      Shot("spectator", setup = {
        move()
        setBlock(behind, Blocks.STONE)
      }, check = {
        assertBlockPresent(Blocks.AIR, behind)
        removePlayer(player)
      }),
    )
  }

  @GameTest(maxTicks = 700)
  fun busyManipulator(helper: GameTestHelper) = with(helper) {
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_2, ModItems.SCANNER_MODULE, ModItems.LASER_MODULE)
    succeedAfter(placeComputer(COMPUTER, script("busy_manipulator")))
  }

  /** Signals which go through another block are turned off as well when an integrator is broken. */
  @GameTest(maxTicks = 200)
  fun brokenIntegrator(helper: GameTestHelper) = with(helper) {
    val stone = MANIPULATOR.east()
    val lamps = listOf(MANIPULATOR.north(), stone.east())
    setBlock(MANIPULATOR, ModBlocks.REDSTONE_INTEGRATOR)
    setBlock(stone, Blocks.STONE)
    for (lamp in lamps) setBlock(lamp, Blocks.REDSTONE_LAMP)
    val script = placeComputer(COMPUTER, """
      local p = peripheral.find("redstone_integrator")
      p.setOutput("east", true)
      p.setOutput("north", true)
      sleep(0.2)
      test.put("on", true)
      sleep(1)
    """)
    onSignal(script, "on") {
      for (lamp in lamps) assertBlockProperty(lamp, RedstoneLampBlock.LIT, true)
      level.destroyBlock(absolutePos(MANIPULATOR), false)
    }
    succeedAfter(script) { for (lamp in lamps) assertBlockProperty(lamp, RedstoneLampBlock.LIT, false) }
  }

  /** Manipulators have no owner if they weren't placed by a player. */
  @GameTest(maxTicks = 200)
  fun laserWithoutOwner(helper: GameTestHelper) = with(helper) {
    val target = MANIPULATOR.south(3)
    setBlock(target, Blocks.STONE)
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_1, ModItems.LASER_MODULE).setOwningProfile(null)
    succeedAfter(placeComputer(COMPUTER, """peripheral.find("manipulator").fire(0, 0, 2)""")) {
      assertBlockPresent(Blocks.AIR, target)
    }
  }

  @GameTest(maxTicks = 400)
  fun pocketModules(helper: GameTestHelper) = with(helper) {
    placeFloor()
    val player = addPlayer(Vec3(2.5, 1.0, 2.5))
    val cow = spawnWithNoFreeWill(EntityTypes.COW, BlockPos(2, 1, 6))
    val id = installScript(script("pocket_modules"))
    val script = TestApi.states[id]!!
    val pocket = ItemStack(ModRegistry.Items.POCKET_COMPUTER_ADVANCED.get())
    pocket.set(ModRegistry.DataComponents.COMPUTER_ID.get(), NonNegativeId.Computer(id))
    pocket.set(ModRegistry.DataComponents.ON.get(), true)
    with(player.inventory) {
      setItem(0, pocket)
      setItem(20, ItemStack(Items.EMERALD))
    }
    var equipped: Any? = null
    onEachTick {
      if (script.values["equip"] != equipped) {
        equipped = script.values["equip"]
        player.inventory.setItem(1, ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse("plethora:module_$equipped"))))
      }
      player.tickInventory()
    }
    succeedAfter(script) {
      check(cow.health < cow.maxHealth, "Cow is not hurt")
      checkEquals(player, cow.lastDamageSource?.entity ?: cow.killCredit, "Attacker")
      checkEquals(90f, player.yRot, "Yaw")
      check(player.deltaMovement.y > 0.4, "Player was not launched")
      removePlayer(player)
    }
  }

  /** The metadata of every item can be read. This would otherwise only log an error, and leave out all of our metadata. */
  @GameTest
  fun everyItemMeta(helper: GameTestHelper) = with(helper) {
    for (item in BuiltInRegistries.ITEM) {
      val stack = ItemStack(item)
      if (stack.isEmpty) continue
      val meta = ContextFactory.of(stack, Reference.id(stack)).baked.meta
      check(meta["rawName"] is String, "$item has no rawName")
    }
    succeed()
  }

  @GameTest(maxTicks = 400)
  fun ownerDimension(helper: GameTestHelper) = with(helper) {
    val player = addPlayer(Vec3(6.5, 1.0, 6.5))
    player.inventory.setItem(0, ItemStack(Items.COBBLESTONE, 5))
    val module = ItemStack(ModItems.INTROSPECTION_MODULE)
    module.set(ModDataComponents.BOUND_PLAYER, BoundPlayer.of(player.gameProfile))
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_2, listOf(module, ItemStack(ModItems.SENSOR_MODULE)))
    setBlock(COMPUTER.above(), Blocks.CHEST)

    val home = player.position()
    fun teleport(to: ServerLevel, pos: Vec3) {
      check(player.teleportTo(to, pos.x, pos.y, pos.z, setOf(), 0f, 0f, true), "Player can't be teleported")
    }
    val script = placeComputer(COMPUTER, "local id = '${player.uuid}'\n${script("owner_dimension")}")
    onSignal(script, "leave") { teleport(level.server.getLevel(Level.NETHER)!!, Vec3(0.5, 200.0, 0.5)) }
    onSignal(script, "return") { teleport(level, home) }
    succeedAfter(script) { removePlayer(player) }
  }

  companion object {
    private val MANIPULATOR = BlockPos(2, 1, 2)
    private val COMPUTER = BlockPos(1, 1, 2)
  }
}
