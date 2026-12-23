package io.sc3.plethora.test

import com.mojang.authlib.GameProfile
import dan200.computercraft.shared.ModRegistry
import dan200.computercraft.shared.computer.blocks.AbstractComputerBlockEntity
import dan200.computercraft.shared.turtle.blocks.TurtleBlockEntity
import io.sc3.plethora.gameplay.manipulator.ManipulatorBlock
import io.sc3.plethora.gameplay.manipulator.ManipulatorBlockEntity
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.network.chat.Component
import net.minecraft.server.MinecraftServer
import net.minecraft.world.InteractionHand
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.GameType
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.storage.LevelResource
import net.minecraft.world.phys.BlockHitResult
import java.nio.file.Files
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger
import kotlin.io.path.writeText

private val nextId = AtomicInteger(5000)

val OWNER = GameProfile(UUID.fromString("d3156e4b-c712-4fd3-87b0-b24b8ca94209"), "PlethoraOwner")

fun GameTestHelper.check(condition: Boolean, message: String) {
  if (!condition) throw assertionException(Component.literal(message))
}

fun GameTestHelper.checkEquals(expected: Any?, actual: Any?, what: String) =
  check(expected == actual, "$what: expected $expected, got $actual")

/** Install a script on a new computer, returning its ID. */
fun GameTestHelper.installScript(script: String): Int = installScript(level.server, script)

fun installScript(server: MinecraftServer, script: String): Int {
  val id = nextId.getAndIncrement()
  TestApi.states[id] = ScriptState()

  val dir = server.getWorldPath(LevelResource.ROOT).resolve("computercraft/computer/$id")
  Files.createDirectories(dir)
  dir.resolve("startup.lua").writeText(
    """
      |local function expect(actual, expected, what)
      |  if actual ~= expected then
      |    error((what or "value") .. ": expected " .. tostring(expected) .. ", got " .. tostring(actual), 2)
      |  end
      |end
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

/** Place a manipulator, and insert each module by right-clicking it. */
fun GameTestHelper.placeManipulator(pos: BlockPos, block: Block, vararg modules: Item): ManipulatorBlockEntity {
  setBlock(pos, block.defaultBlockState().setValue(ManipulatorBlock.FACING, Direction.DOWN))
  val be = getBlockEntity(pos, ManipulatorBlockEntity::class.java)
  be.setOwningProfile(OWNER)

  val absolute = absolutePos(pos)
  val boxes = be.manipulatorType.boxesFor(Direction.UP)
  modules.forEachIndexed { slot, module ->
    val player = makeMockPlayer(GameType.SURVIVAL)
    player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack(module))

    val hit = boxes[slot].center.add(absolute.x.toDouble(), absolute.y.toDouble(), absolute.z.toDouble())
    useBlock(pos, player, BlockHitResult(hit, Direction.UP, absolute, true))

    check(player.mainHandItem.isEmpty, "$module was not inserted into slot $slot")
    check(be.getStack(slot).item === module, "Slot $slot does not contain $module")
  }

  return be
}

/** Succeed once the script has, and the other checks pass. */
fun GameTestHelper.succeedAfter(vararg scripts: ScriptState, checks: () -> Unit = {}) = succeedWhen {
  for (script in scripts) {
    script.error?.let { throw assertionException(Component.literal("Script failed: $it")) }
    check(script.finished, "Script has not finished")
  }
  checks()
}
