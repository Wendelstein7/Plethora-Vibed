package wendelstein7.plethora.test.client

import com.mojang.blaze3d.platform.InputConstants
import com.mojang.blaze3d.platform.NativeImage
import dan200.computercraft.shared.ModRegistry
import dan200.computercraft.shared.util.NonNegativeId
import eu.pb4.trinkets.api.TrinketsApi
import wendelstein7.plethora.Plethora
import wendelstein7.plethora.gameplay.neural.NeuralComputer
import wendelstein7.plethora.gameplay.neural.NeuralComputerHandler
import wendelstein7.plethora.gameplay.neural.NeuralHelpers
import wendelstein7.plethora.gameplay.neural.NeuralInterfaceInventory
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import wendelstein7.plethora.test.ScriptState
import wendelstein7.plethora.test.TestApi
import wendelstein7.plethora.test.installScript
import wendelstein7.plethora.test.script
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.DeathScreen
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.MouseButtonInfo
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import java.nio.file.Files

/**
 * Runs a number of independent scenes in a single world.
 *
 * At the start of every scene, the player wears a new neural interface. Its computer runs any code given to [lua].
 */
abstract class Scenes(protected val context: ClientGameTestContext) {
  protected lateinit var world: TestSingleplayerContext
  protected val server get() = world.server
  protected val input get() = context.input

  private var computer = 0
  private var nextRun = 0

  /** Everything which went wrong. This is only reported at the end, so one problem doesn't hide the others. */
  protected val failures = mutableListOf<String>()

  protected abstract fun scenes()

  fun run() {
    world = context.worldBuilder().create()
    try {
      world.connection.waitForChunksRender()
      command("gamerule send_command_feedback false", "gamerule advance_time false", "gamerule spawn_mobs false")
      scenes()
    } finally {
      world.close()
    }
    if (failures.isNotEmpty()) throw AssertionError(failures.joinToString("\n", "\n"))
  }

  protected fun scene(name: String, vararg modules: Item = arrayOf(ModItems.GLASSES_MODULE), block: () -> Unit) {
    Plethora.log.info("Scene: {}", name)
    try {
      reset(modules.toList())
      block()
    } catch (e: Throwable) {
      Plethora.log.error("Scene $name failed", e)
      failures += "$name: ${e.message ?: e}"
    }
  }

  private fun reset(modules: List<Item>) {
    if (onClient { it.player!!.isDeadOrDying }) respawn() else onClient { it.player!!.closeContainer() }
    context.setScreen { null }
    context.runOnClient<RuntimeException> {
      it.options.cameraType = CameraType.FIRST_PERSON
      if (it.gui.hud.isHidden) it.gui.hud.toggle()
    }
    command(
      "gamemode creative @a", "effect clear @a", "clear @a", "time set noon", "weather clear",
      "execute in minecraft:overworld run tp @a 0.5 -60 0.5 0 0",
      "fill -10 -60 -10 10 -50 14 minecraft:air", "kill @e[type=!player]"
    )
    wear(newInterface(*modules.toTypedArray()))
    waitForStart()
  }

  // region Neural interface

  /** Create a neural interface with a new computer. */
  protected fun newInterface(vararg modules: Item): ItemStack = server.computeOnServer<ItemStack, RuntimeException> { server ->
    computer = installScript(server, script("console"))
    val stack = ItemStack(ModItems.NEURAL_INTERFACE)
    stack.set(ModRegistry.DataComponents.COMPUTER_ID.get(), NonNegativeId.Computer(computer))
    val inventory = NeuralInterfaceInventory(stack, server.registryAccess())
    modules.forEachIndexed { i, module -> inventory.setItem(NeuralHelpers.PERIPHERAL_SIZE + i, ItemStack(module)) }
    stack
  }

  protected fun wear(stack: ItemStack) =
    onPlayer { player -> TrinketsApi.getAttachment(player).inventory["head"]!!["face"]!!.setItem(0, stack) }

  protected fun worn(): ItemStack =
    onPlayer { NeuralHelpers.getStack(it).orElse(ItemStack.EMPTY) }

  /** Get the inventory of the worn neural interface. This is a copy, so do not keep it. */
  protected fun <T> neuralInventory(block: (NeuralInterfaceInventory) -> T): T =
    onPlayer { block(NeuralInterfaceInventory(NeuralHelpers.getStack(it).get(), it.registryAccess())) }

  protected val state: ScriptState get() = TestApi.states[computer]!!

  /** Wait until the computer has (re)started. */
  protected fun waitForStart() {
    context.waitFor { state.values.containsKey("ready") }
    state.values.remove("ready")
    context.waitTicks(3)
  }

  protected fun <T> onComputer(block: (NeuralComputer) -> T): T = onPlayer { player ->
    val computer = NeuralComputerHandler.tryGetServer(NeuralHelpers.getStack(player).get(), player)
    block(computer ?: throw AssertionError("Computer is not running"))
  }

  /** Run some code on the neural interface, returning what it returned or the error it threw. */
  protected fun tryLua(code: String): Result<Any?> {
    val id = "run_${nextRun++}"
    onComputer { it.queueEvent("run", arrayOf(id, code)) }
    context.waitFor({ state.values.containsKey(id) }, 400)
    val result = state.values.remove(id) as Map<*, *>
    return if (result["ok"] == true) Result.success(result["value"]) else Result.failure(AssertionError("${result["value"]}"))
  }

  /** Run some code, and wait until the client knows about anything it has drawn. */
  protected fun lua(code: String): Any? = tryLua(code).getOrThrow().also { context.waitTicks(3) }

  protected fun events(): String {
    context.waitTicks(3)
    return lua("return takeEvents()") as String
  }

  // endregion

  // region Helpers

  protected fun command(vararg commands: String, wait: Int = 3) {
    commands.forEach(server::runCommand)
    if (wait > 0) context.waitTicks(wait)
  }

  protected fun <T> onPlayer(block: (ServerPlayer) -> T): T =
    server.computeOnServer<T, RuntimeException> { block(it.playerList.players.first()) }

  protected fun <T> onClient(block: (Minecraft) -> T): T = context.computeOnClient<T, RuntimeException> { block(it) }

  protected fun respawn() {
    waitForScreen(DeathScreen::class.java)
    context.waitTicks(25) // The button is disabled at first
    context.clickScreenButton("deathScreen.respawn")
    context.waitFor { it.gui.screen() == null && it.player!!.isAlive }
    command("tp @a 0.5 -60 0.5 0 0")
    world.connection.waitForChunksRender()
    context.waitTicks(10)
  }

  protected fun waitForScreen(screen: Class<out Screen>) {
    context.waitForScreen(screen)
    context.waitTicks(2)
  }

  /** Click on a position, given in the coordinates of the current screen. */
  protected fun click(x: Int, y: Int, button: Int = InputConstants.MOUSE_BUTTON_LEFT) {
    moveTo(x, y)
    input.pressMouse(button)
    context.waitTicks(3)
  }

  /** Click while holding shift, which the normal test input doesn't tell the mouse about. */
  protected fun shiftClick(x: Int, y: Int) {
    moveTo(x, y)
    for (action in listOf(InputConstants.PRESS, InputConstants.RELEASE)) {
      onClient {
        val button = MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, InputConstants.MOD_SHIFT)
        it.mouseHandler.onButton(it.window.handle(), button, action)
      }
    }
    context.waitTicks(3)
  }

  protected fun moveTo(x: Int, y: Int) {
    val scale = onClient { it.window.guiScale }
    input.setCursorPos(x.toDouble() * scale, y.toDouble() * scale)
    context.waitTicks(1)
  }

  protected fun check(condition: Boolean, message: () -> String) {
    if (!condition) failures += message()
  }

  protected fun checkEquals(expected: Any?, actual: Any?, what: String) =
    check(expected == actual) { "$what: expected $expected, got $actual" }

  protected fun screenshot(name: String, settle: Int = 3, checks: ClientTests.Pixels.() -> Unit = {}) {
    context.waitTicks(settle)
    val path = context.takeScreenshot(TestScreenshotOptions.of("situation_$name").disableCounterPrefix())
    Files.newInputStream(path).use(NativeImage::read).use { ClientTests.Pixels(name, it, failures).checks() }
  }

  // endregion
}
