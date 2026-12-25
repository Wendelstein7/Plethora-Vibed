package wendelstein7.plethora.test

import com.mojang.authlib.GameProfile
import dan200.computercraft.shared.ModRegistry
import dan200.computercraft.shared.computer.blocks.AbstractComputerBlockEntity
import dan200.computercraft.shared.turtle.blocks.TurtleBlockEntity
import dan200.computercraft.shared.util.NonNegativeId
import eu.pb4.trinkets.api.TrinketsApi
import wendelstein7.plethora.gameplay.manipulator.ManipulatorBlock
import wendelstein7.plethora.gameplay.manipulator.ManipulatorBlockEntity
import wendelstein7.plethora.gameplay.neural.NeuralHelpers
import wendelstein7.plethora.gameplay.neural.NeuralInterfaceInventory
import wendelstein7.plethora.gameplay.neural.NeuralInterfaceItem
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import wendelstein7.plethora.integration.trinkets.TrinketsIntegration
import java.nio.file.Files
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger
import kotlin.io.path.writeText
import net.minecraft.commands.ParseContext
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.network.chat.Component
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.Container
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.GameType
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.storage.LevelResource
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3

private val nextId = AtomicInteger(5000)

private val PRELUDE = script("prelude")

/** Read one of the scripts in `resources/scripts`. */
fun script(name: String) = (TestApi::class.java.getResource("/scripts/$name.lua")
  ?: throw IllegalArgumentException("No such script $name")).readText()

val OWNER = GameProfile(UUID.fromString("d3156e4b-c712-4fd3-87b0-b24b8ca94209"), "PlethoraOwner")

fun GameTestHelper.check(condition: Boolean, message: String) {
  if (!condition) throw assertionException(Component.literal(message))
}

fun GameTestHelper.checkEquals(expected: Any?, actual: Any?, what: String) =
  check(expected == actual, "$what: expected $expected, got $actual")

/** Install a script on a new computer, returning its ID. */
fun GameTestHelper.installScript(script: String): Int = installScript(level.server, script)

/** Install a script on a new computer, together with some of the scripts in `resources/scripts`. */
fun installScript(server: MinecraftServer, script: String, vararg files: String): Int {
  val id = nextId.getAndIncrement()
  TestApi.states[id] = ScriptState()

  val dir = server.getWorldPath(LevelResource.ROOT).resolve("computercraft/computer/$id")
  dir.toFile().deleteRecursively() // Files of a previous run
  Files.createDirectories(dir)
  for (file in files) dir.resolve("${file.substringAfterLast('/')}.lua").writeText(script(file))
  dir.resolve("startup.lua").writeText(
    """
      |$PRELUDE
      |local function run() $script
      |end
      |local ok, err = xpcall(run, debug.traceback)
      |test.finish(not ok and tostring(err) or nil)
    """.trimMargin()
  )

  return id
}

/** Place a computer (or turtle) which runs a script. */
fun GameTestHelper.placeComputer(
  pos: BlockPos,
  script: String,
  state: BlockState = ModRegistry.Blocks.COMPUTER_ADVANCED.get().defaultBlockState(),
  configure: (AbstractComputerBlockEntity) -> Unit = {}
): ScriptState {
  setBlock(pos, state)
  val be = getBlockEntity(pos, AbstractComputerBlockEntity::class.java)

  val id = installScript(script)
  be.computerID = id
  configure(be)
  be.createServerComputer().turnOn()
  return TestApi.states[id]!!
}

fun GameTestHelper.placeTurtle(
  pos: BlockPos,
  script: String,
  configure: (TurtleBlockEntity) -> Unit = {}
): ScriptState = placeComputer(
  pos, script, ModRegistry.Blocks.TURTLE_ADVANCED.get().defaultBlockState()
) {
  val turtle = it as TurtleBlockEntity
  turtle.direction = Direction.SOUTH
  turtle.access.fuelLevel = 1000
  configure(turtle)
}

fun GameTestHelper.placeManipulator(pos: BlockPos, block: Block, vararg modules: Item): ManipulatorBlockEntity =
  placeManipulator(pos, block, modules.map(::ItemStack))

/** Place a manipulator, and insert each module by right-clicking it. */
fun GameTestHelper.placeManipulator(pos: BlockPos, block: Block, modules: List<ItemStack>): ManipulatorBlockEntity {
  setBlock(pos, block.defaultBlockState().setValue(ManipulatorBlock.FACING, Direction.DOWN))
  val be = getBlockEntity(pos, ManipulatorBlockEntity::class.java)
  be.setOwningProfile(OWNER)

  val absolute = absolutePos(pos)
  val boxes = be.manipulatorType.boxesFor(Direction.UP)
  modules.forEachIndexed { slot, module ->
    val player = makeMockPlayer(GameType.SURVIVAL)
    player.setItemInHand(InteractionHand.MAIN_HAND, module.copy())

    val hit = boxes[slot].center.add(absolute.x.toDouble(), absolute.y.toDouble(), absolute.z.toDouble())
    useBlock(pos, player, BlockHitResult(hit, Direction.UP, absolute, true))

    check(player.mainHandItem.isEmpty, "$module was not inserted into slot $slot")
    check(be.getStack(slot).item === module.item, "Slot $slot does not contain $module")
  }

  return be
}

/** Succeed once the script has, and the other checks pass. */
fun GameTestHelper.succeedAfter(vararg scripts: ScriptState, checks: () -> Unit = {}) = succeedWhen {
  // Others may be waiting for one which failed, so look at the errors first
  scripts.firstNotNullOfOrNull { it.error }?.let { throw assertionException(Component.literal("Script failed: $it")) }
  for (script in scripts) {
    check(script.finished, "Script has not finished")
  }
  checks()
}

/** Place a floor, so that entities do not fall out of the test. */
fun GameTestHelper.placeFloor() {
  for (pos in BlockPos.betweenClosed(0, 0, 0, 7, 0, 7)) setBlock(pos, Blocks.SMOOTH_STONE)
}

/** Run a command, with positions being relative to the test. */
fun GameTestHelper.command(command: String) {
  val source = level.server.createCommandSourceStack(level)
    .withPosition(Vec3.atLowerCornerOf(absolutePos(BlockPos.ZERO))).withSuppressedOutput()
  level.server.commands.parseBox().parse(command, ParseContext.of(source)).unpack().executeAll(source) { _, _, _ -> }
}

/** Whether neural interfaces are worn as a trinket, instead of as a helmet. */
val hasTrinkets get() = TrinketsIntegration.isLoaded

/** Wear a neural interface, or take it off if [stack] is empty. */
fun putOn(player: Player, stack: ItemStack) {
  if (hasTrinkets) {
    val face = TrinketsApi.getAttachment(player).inventory["head"]?.get("face") ?: throw AssertionError("Player has no face slot")
    face.setItem(0, stack)
  } else {
    player.setItemSlot(EquipmentSlot.HEAD, stack)
  }
}

class Wearer(val helper: GameTestHelper, val player: ServerPlayer) {
  val slot get() = NeuralHelpers.getSlot(player).orElseThrow { AssertionError("Neural interface is not worn") }
  val stack: ItemStack get() = slot.get()
  val inventory get() = NeuralInterfaceInventory(stack, player.registryAccess())
  var active = true

  fun tick() {
    if (active && NeuralHelpers.getSlot(player).isPresent) (ModItems.NEURAL_INTERFACE as NeuralInterfaceItem).tick(stack, slot, player)
  }

  fun remove() {
    active = false
    player.level().server.playerList.remove(player)
  }
}

/** Create a player wearing a neural interface, which runs a script. */
fun GameTestHelper.wear(script: String, vararg items: Pair<Int, ItemStack>): Pair<Wearer, ScriptState> {
  val player = makeMockServerPlayerInLevel()
  player.setGameMode(GameType.SURVIVAL)
  player.snapTo(absoluteVec(Vec3(2.5, 1.0, 2.5)), 0f, 0f)

  val id = installScript(script)
  val stack = ItemStack(ModItems.NEURAL_INTERFACE)
  stack.set(ModRegistry.DataComponents.COMPUTER_ID.get(), NonNegativeId.Computer(id))
  val inventory = NeuralInterfaceInventory(stack, level.registryAccess())
  for ((slot, item) in items) inventory.setItem(slot, item)

  putOn(player, stack)

  val wearer = Wearer(this, player)
  onEachTick(wearer::tick)
  return Pair(wearer, TestApi.states[id]!!)
}

fun GameTestHelper.succeedAfter(run: Pair<Wearer, ScriptState>, checks: () -> Unit = {}) =
  succeedAfter(run.second) {
    checks()
    run.first.remove()
  }

/** Run an action once a script has called `test.put` with this name, or some ticks after that. */
fun GameTestHelper.onSignal(script: ScriptState, name: String, delay: Int = 0, action: () -> Unit) {
  var ticks = 0
  onEachTick { if (script.values.containsKey(name) && ticks++ == delay) action() }
}

fun Container.count(item: Item): Int = (0 until containerSize).map(::getItem).filter { it.item === item }.sumOf { it.count }

/** Place some wired modems in a row, and connect everything which is next to them. */
fun GameTestHelper.placeNetwork(vararg modems: BlockPos) {
  for (pos in modems) setBlock(pos, ModRegistry.Blocks.WIRED_MODEM_FULL.get())
  for (pos in modems) useBlock(pos, makeMockPlayer(GameType.SURVIVAL))
}

/** Take a module out of a manipulator, or put another one in, by right-clicking it. */
fun GameTestHelper.useManipulator(pos: BlockPos, slot: Int, stack: ItemStack = ItemStack.EMPTY) {
  val be = getBlockEntity(pos, ManipulatorBlockEntity::class.java)
  val player = makeMockPlayer(GameType.SURVIVAL)
  player.setItemInHand(InteractionHand.MAIN_HAND, stack)
  val hit = be.manipulatorType.boxesFor(Direction.UP)[slot].center.add(Vec3.atLowerCornerOf(absolutePos(pos)))
  val inserting = !stack.isEmpty
  useBlock(pos, player, BlockHitResult(hit, Direction.UP, absolutePos(pos), true))
  checkEquals(inserting, !be.getStack(slot).isEmpty, "Module in slot $slot")
}
