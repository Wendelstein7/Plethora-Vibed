package wendelstein7.plethora.test.client

import com.mojang.blaze3d.platform.InputConstants
import com.mojang.blaze3d.platform.NativeImage
import dan200.computercraft.shared.ModRegistry
import dan200.computercraft.shared.util.NonNegativeId
import wendelstein7.plethora.Plethora
import wendelstein7.plethora.gameplay.client.gui.NeuralInterfaceScreen
import wendelstein7.plethora.gameplay.client.gui.ViewSwapButton
import wendelstein7.plethora.gameplay.modules.glasses.canvas.CanvasClientHandler
import wendelstein7.plethora.gameplay.neural.NeuralComputerHandler
import wendelstein7.plethora.gameplay.neural.NeuralHelpers
import wendelstein7.plethora.gameplay.neural.NeuralInterfaceInventory
import wendelstein7.plethora.gameplay.neural.NeuralInterfaceScreenFactory
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import wendelstein7.plethora.test.TestApi
import wendelstein7.plethora.test.hasTrinkets
import wendelstein7.plethora.test.installScript
import wendelstein7.plethora.test.putOn
import wendelstein7.plethora.test.script
import wendelstein7.plethora.util.config.ModMenuIntegration
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.CameraType
import net.minecraft.client.gui.screens.TitleScreen
import net.minecraft.client.input.KeyEvent
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import org.spongepowered.asm.mixin.MixinEnvironment
import java.nio.file.Files
import kotlin.math.abs

/**
 * Draws a bit of everything, and checks that the right colours end up in the right places.
 *
 * All screenshots are saved in `build/run/clientGameTest/screenshots`, so they can also be checked by eye.
 */
class ClientTests : FabricClientGameTest {
  override fun runTest(context: ClientGameTestContext) {
    MixinEnvironment.getCurrentEnvironment().audit() // Check that all mixins can be applied

    context.worldBuilder().create().use { world -> Run(context, world).run() }
  }

  private class Run(val context: ClientGameTestContext, val world: TestSingleplayerContext) {
    private val server = world.server
    private var computer = 0

    /** Problems with screenshots. These are only reported at the end, so that we always have all screenshots. */
    private val failures = mutableListOf<String>()

    fun run() {
      world.connection.waitForChunksRender()
      setup()

      canvas2d()
      canvas3d()
      overlays()
      blocks()
      worn()
      laser()
      neuralInterfaceScreen()
      keyboard()
      hud()
      weirdValues()
      stress()
      kinetic()
      oreXray()
      radar()
      statusHud()
      jetpack()
      if (FabricLoader.getInstance().isModLoaded("modmenu")) configScreen()

      if (failures.isNotEmpty()) throw AssertionError(failures.joinToString("\n"))
    }

    // region Scenes

    private fun setup() {
      command(
        "gamerule send_command_feedback false", "time set noon", "gamemode creative @a",
        "tp @a 0.5 -60 0.5 0 0",
        "fill -8 -60 7 8 -56 7 minecraft:smooth_stone",
        "setblock -4 -60 4 minecraft:diamond_ore", "setblock 4 -59 5 minecraft:iron_ore",
        "setblock -5 -58 5 minecraft:gold_ore",
        "summon minecraft:sheep 2.5 -60 5.5 {NoAI:1b}", "summon minecraft:cow -2.5 -60 5.5 {NoAI:1b}",
        "item replace entity @a hotbar.0 with minecraft:diamond_sword"
      )

      server.runOnServer<RuntimeException> { server ->
        val player = server.playerList.players.first()
        computer = installScript(server, script("client"), *listOf("ore_xray", "radar", "status_hud", "jetpack").map { "examples/$it" }.toTypedArray())

        val stack = ItemStack(ModItems.NEURAL_INTERFACE)
        stack.set(ModRegistry.DataComponents.COMPUTER_ID.get(), NonNegativeId.Computer(computer))
        val inventory = NeuralInterfaceInventory(stack, player.registryAccess())
        listOf(
          ModItems.GLASSES_MODULE, ModItems.KEYBOARD_MODULE, ModItems.SCANNER_MODULE, ModItems.SENSOR_MODULE,
          ModItems.LASER_MODULE
        ).forEachIndexed { i, module -> inventory.setItem(NeuralHelpers.PERIPHERAL_SIZE + i, ItemStack(module)) }

        putOn(player, stack)
      }

      waitForValue("ready")
    }

    private fun canvas2d() {
      stage("2d")
      screenshot("hud2d") {
        canvas(20, 20, 0xFF0000, "rectangle")
        canvas(100, 40, 0x00FF00, "translucent rectangle", tolerance = 140)
        canvas(55, 75, 0xFFFF00, "diagonal line")
        canvas(50, 95, 0x00FFFF, "horizontal line")
        canvas(130, 20, 0xFF00FF, "dot")
        canvas(130, 90, 0x0000FF, "triangle")
        canvas(190, 90, 0xFF8800, "polygon")
        canvas(250, 60, 0xFFFFFF, "closing side of the line loop")
        canvas(250, 100, 0xFFFFFF, "horizontal side of the line loop")
        canvas(330, 95, 0x8800FF, "group")
        canvas(130, 150, 0x0000FF, "reversed triangle")
        canvas(190, 150, 0xFF8800, "reversed polygon")
        canvas(250, 160, 0xFFFFFF, "reversed line loop")
        canvas(70, 145, 0xFF0000, "rectangle with a negative size")
        canvas(395, 80, 0x800000, "side of the thick line loop")
        canvas(392, 103, 0x800000, "outside of the thick line loop's corner")
        canvas(398, 97, 0x800000, "inside of the thick line loop's corner")
        canvas(336, 18, 0x5F9040, "item", tolerance = 60)
      }
    }

    private fun canvas3d() {
      stage("3d")
      screenshot("world3d") { world3d() }

      // The level is drawn in a different way when using improved transparency
      improvedTransparency(true)
      screenshot("world3d_improved_transparency") { world3d() }
      improvedTransparency(false)

      command("tp @a 0.5 -60 0.5 25 15")
      screenshot("world3d_angle")
      command("tp @a 0.5 -60 0.5 0 0")
      stage("clear")
    }

    private fun Pixels.world3d() {
      pixel(510, 180, 0x00FF00, "box")
      pixel(408, 215, 0x0000FF, "box behind the wall")
      pixel(590, 210, 0xD02020, "translucent box", tolerance = 70)
      pixel(350, 70, 0x202020, "frame")
      // Minecraft's vignette makes this a little darker
      pixel(307, 63, 0xFF0000, "dot in frame", tolerance = 48)
    }

    private fun improvedTransparency(enabled: Boolean) {
      context.runOnClient<RuntimeException> { it.options.improvedTransparency().set(enabled) }
      context.waitTicks(20)
    }

    private fun overlays() {
      command("item replace entity @a weapon.offhand with plethora:module_scanner")
      context.waitTicks(15)
      screenshot("overlay_scanner")

      command("item replace entity @a weapon.offhand with plethora:module_sensor")
      screenshot("overlay_sensor")
      command("item replace entity @a weapon.offhand with minecraft:air")
    }

    private fun blocks() {
      fun items(vararg modules: String) = modules.withIndex()
        .joinToString(",") { (i, name) -> "{Slot:${i}b,id:\"plethora:module_$name\",count:1}" }

      command(
        "setblock -2 -60 4 plethora:manipulator_mark_1[facing=down]{type:0,Items:[${items("laser")}]}",
        "setblock 0 -60 4 plethora:manipulator_mark_2[facing=down]{type:1,Items:[" +
          "${items("scanner", "sensor", "introspection", "kinetic", "glasses")}]}",
        "setblock 2 -60 4 plethora:redstone_integrator",
        "setblock 1 -60 4 computercraft:computer_advanced",
        "setblock -1 -60 4 computercraft:turtle_advanced[facing=north]" +
          "{LeftUpgrade:{id:\"plethora:laser\"},RightUpgrade:{id:\"plethora:kinetic\"}}",
        "tp @a 0.5 -59 1.2 0 35"
      )
      context.waitTicks(20)
      screenshot("blocks")

      // Look at a single slot of the manipulator
      command("tp @a 0.5 -60 3.2 0 37.5")
      screenshot("manipulator_outline")
      command("tp @a -0.5 -60 2.5 0 40")
      screenshot("turtle")
      command("tp @a 0.5 -60 0.5 0 0")
    }

    private fun worn() {
      context.runOnClient<RuntimeException> { it.options.cameraType = CameraType.THIRD_PERSON_FRONT }
      screenshot("worn_front")
      context.runOnClient<RuntimeException> { it.options.cameraType = CameraType.FIRST_PERSON }
    }

    private fun laser() {
      command("fill -8 -60 3 8 -56 7 minecraft:air")
      stage("fire", settle = 2)
      screenshot("laser", settle = 0)
      context.waitTicks(40)
    }

    private fun neuralInterfaceScreen() {
      onPlayer { player ->
        val slot = NeuralHelpers.getSlot(player).get()
        val computer = NeuralComputerHandler.getServer(slot.get(), player, slot)
        player.openMenu(NeuralInterfaceScreenFactory(player, slot.get(), computer))
      }
      context.waitForScreen(NeuralInterfaceScreen::class.java)
      screenshot("screen_neural")

      // Swap to the modules
      context.input.setCursorPos(0.0, 0.0)
      context.runOnClient<RuntimeException> { mc ->
        val button = mc.gui.screen()!!.children().filterIsInstance<ViewSwapButton>().single()
        button.onPress(KeyEvent(InputConstants.KEY_RETURN, InputConstants.KEY_RETURN, 0, false))
      }
      screenshot("screen_neural_modules")

      // The canvas gets a new ID when the modules change, which the client has to know about even with a screen open.
      fun canvasId() = context.computeOnClient<Int?, RuntimeException> { CanvasClientHandler.getCanvas(it.player!!)?.id }
      val oldId = canvasId()
      onPlayer {
        val inventory = NeuralInterfaceInventory(NeuralHelpers.getStack(it).get(), it.registryAccess())
        inventory.setItem(NeuralHelpers.PERIPHERAL_SIZE + 2, ItemStack.EMPTY)
      }
      context.waitTicks(5)
      val newId = canvasId()
      check(newId != null && newId != oldId) { "Canvas is not visible after removing a module: was $oldId, now $newId" }

      context.runOnClient<RuntimeException> { it.player!!.closeContainer() }
      context.waitTicks(5)
    }

    private fun keyboard() {
      // Keys pressed while walking around
      sendStage("keys")
      waitForValue("keys_ready")
      context.input.pressKey(InputConstants.KEY_G)
      context.waitTicks(2) // Events are sent once per tick, grouped by their kind
      context.input.typeChars("g")
      context.waitTicks(2)
      context.input.holdKeyFor(InputConstants.KEY_RETURN, 3)
      val keys = waitForValue("keys") as String
      check(keys == "key 71 false|key_up 71|char g|key 257 false|key_up 257") { "Wrong key events: $keys" }
    }

    /** A program which constantly changes its objects. */
    private fun hud() {
      stage("hud", settle = 10)
      screenshot("hud_program") {
        canvas(100, 205, 0xFF0000, "bar")
        canvas(200, 240, 0x00FF00, "dot")
      }
    }

    /** Programs can use any number as a position or size, which should not break the client. */
    private fun weirdValues() {
      stage("weird", settle = 20)
      screenshot("weird_values") { canvas(410, 210, 0x00FF00, "rectangle in 200 groups") }
      stage("clear")
      screenshot("cleared")
    }

    private fun stress() {
      fun fps(): Int {
        context.waitTicks(40)
        return context.computeOnClient<Int, RuntimeException> { it.fps }
      }

      val before = fps()
      stage("stress")
      val during = fps()
      screenshot("stress")
      stage("clear")
      Plethora.log.info("Frame rate with an empty canvas: {}, with 2800 objects: {}", before, during)
    }

    /** Swap some modules while the computer is on, and then control the player with them. */
    private fun kinetic() {
      onPlayer { player ->
        val inventory = NeuralInterfaceInventory(NeuralHelpers.getStack(player).get(), player.registryAccess())
        inventory.setItem(NeuralHelpers.PERIPHERAL_SIZE + 2, ItemStack(ModItems.KINETIC_MODULE))
      }
      context.waitTicks(5)

      stage("look")
      val (yaw, pitch) = context.computeOnClient<Pair<Float, Float>, RuntimeException> { it.player!!.yRot to it.player!!.xRot }
      check(abs(yaw + 120) < 0.1 && abs(pitch - 35) < 0.1) { "Player looks at $yaw, $pitch" }

      val start = context.computeOnClient<Double, RuntimeException> { it.player!!.y }
      sendStage("fly")
      waitForValue("stage_fly")
      context.waitTicks(5)
      val end = context.computeOnClient<Double, RuntimeException> { it.player!!.y }
      check(end > start + 2) { "Player was not launched: went from $start to $end" }
      context.waitTicks(40)
    }

    /** Replace all modules of the neural interface. */
    private fun modules(vararg modules: Item) {
      onPlayer { player ->
        val inventory = NeuralInterfaceInventory(NeuralHelpers.getStack(player).get(), player.registryAccess())
        for (i in 0 until 5) {
          inventory.setItem(NeuralHelpers.PERIPHERAL_SIZE + i, modules.getOrNull(i)?.let(::ItemStack) ?: ItemStack.EMPTY)
        }
      }
      context.waitTicks(5)
    }

    /** A program which shows ores inside a mountain. */
    private fun oreXray() {
      modules(ModItems.GLASSES_MODULE, ModItems.SCANNER_MODULE, ModItems.SENSOR_MODULE, ModItems.INTROSPECTION_MODULE)
      command(
        "gamemode creative @a", "kill @e[type=!player]", "tp @a 0.5 -60 0.5 0 0",
        "fill -7 -60 4 7 -53 14 stone", "fill -7 -60 10 7 -53 14 deepslate",
        "setblock 0 -59 8 diamond_ore", "setblock 4 -58 7 iron_ore", "setblock -3 -57 7 gold_ore",
        "setblock -2 -60 6 redstone_ore", "setblock 5 -56 8 emerald_ore", "fill -6 -55 6 -4 -55 6 coal_ore",
        "setblock 2 -56 5 deepslate_lapis_ore", "setblock 6 -60 5 copper_ore"
      )
      stage("ore_xray", settle = 10)
      screenshot("ore_xray")

      // Look straight at some ores, all of which are inside the mountain. The box should be right on top of them.
      fun lookAt(x: Double, y: Double, z: Double, colour: Int, what: String) {
        command("execute as @a at @s anchored eyes run tp @s ~ ~ ~ facing $x $y $z")
        screenshot("ore_xray_$what", settle = 10) {
          for ((dx, dy) in listOf(10 to 10, -10 to 10, 10 to -10, -10 to -10)) {
            pixel(image.width / 2 + dx, image.height / 2 + dy, colour, what, tolerance = 60)
          }
        }
      }
      lookAt(0.5, -58.5, 8.5, 0x43AEAE, "diamond")
      lookAt(4.5, -57.5, 7.5, 0xAA9383, "iron")
      lookAt(-2.5, -56.5, 7.5, 0xBEB65B, "gold")

      // It should follow the player when they move to somewhere else, also when that isn't the middle of a block
      command("tp @a 3.2 -60 1.9 0 0")
      lookAt(0.5, -58.5, 8.5, 0x43AEAE, "diamond_after_moving")

      command("setblock 0 -59 8 stone")
      context.waitTicks(10)
      screenshot("ore_xray_mined")
      stage("stop")
    }

    private fun radar() {
      command(
        "fill -7 -60 4 7 -53 14 air", "tp @a 0.5 -60 0.5 0 0",
        "summon husk 0.5 -60 8.5 {NoAI:1b}", "summon cow 8.5 -60 0.5 {NoAI:1b,CustomName:\"Bessie\"}",
        "summon sheep -5.5 -60 6.5 {NoAI:1b}", "summon creeper 3.5 -60 -5.5 {NoAI:1b}"
      )
      stage("radar", settle = 10)
      // The radar is 64x64, centred at 472, 40. We look south, so a mob in the south is at the top.
      screenshot("radar") {
        canvas(472, 24, 0xFF0000, "husk in front of us", tolerance = 60)
        canvas(456, 40, 0x00FF00, "cow to our left", tolerance = 60)
        canvas(466, 51, 0xFF0000, "creeper behind us", tolerance = 60)
        canvas(490, 55, 0x2E4E40, "background", tolerance = 60)
      }
      command("tp @a 0.5 -60 0.5 -90 0") // Now we look east
      screenshot("radar_turned", settle = 10) {
        canvas(488, 40, 0xFF0000, "husk to our right", tolerance = 60)
        canvas(472, 24, 0x00FF00, "cow in front of us", tolerance = 60)
      }
      command("gamemode spectator @a")
      screenshot("radar_spectator") { canvas(488, 40, 0xFF0000, "husk to our right, as a spectator", tolerance = 60) }
      command("gamemode creative @a", "kill @e[type=husk]")
      screenshot("radar_killed", settle = 30)
      stage("stop")
    }

    private fun statusHud() {
      command(
        "tp @a 0.5 -60 0.5 0 0", "gamemode survival @a", "damage @p 7",
        "item replace entity @a armor.chest with elytra",
        "item replace entity @a armor.feet with golden_boots",
        "item replace entity @a hotbar.0 with diamond_sword[damage=780]"
      )
      if (hasTrinkets) command("item replace entity @a armor.head with diamond_helmet")
      stage("status_hud", settle = 10)
      screenshot("status_hud")
      command("item replace entity @a hotbar.0 with bread 12", "item replace entity @a armor.feet with air")
      screenshot("status_hud_changed", settle = 10)
      stage("stop")
      command("gamemode creative @a", "kill @e[type=!player]")
    }

    /** Fly by holding a key, and land without getting hurt. */
    private fun jetpack() {
      modules(ModItems.KINETIC_MODULE, ModItems.KEYBOARD_MODULE, ModItems.SENSOR_MODULE, ModItems.INTROSPECTION_MODULE)
      command("tp @a 0.5 -60 0.5 0 -45", "gamemode survival @a", "effect give @a instant_health 1 10")
      stage("jetpack")

      fun height() = context.computeOnClient<Double, RuntimeException> { it.player!!.y }
      fun health() = context.computeOnClient<Float, RuntimeException> { it.player!!.health }
      val health = health()
      context.input.holdKeyFor(InputConstants.KEY_SPACE, 40)
      check(height() > -50) { "Player is only at a height of ${height()}" }
      context.waitFor({ it.player!!.onGround() }, 400)
      check(health() >= health) { "Player was hurt: had $health, now ${health()}" }
      stage("stop")
      command("gamemode creative @a", "tp @a 0.5 -60 0.5 0 0")
    }

    /** Open the config screen, change an option and save it. */
    private fun configScreen() {
      world.connection.waitForChunksRender() // No more chunks arrive once the screen pauses the game
      context.setScreen { ModMenuIntegration.modConfigScreenFactory.create(TitleScreen()) }
      screenshot("config", settle = 20)
      context.clickScreenButton("text.cloth-config.save_and_done")
      context.waitTicks(5)
      context.runOnClient<RuntimeException> { check(it.gui.screen() is TitleScreen) { "Config screen is still open: ${it.gui.screen()}" }
        it.gui.setScreen(null) }
    }

    // endregion

    private fun command(vararg commands: String) {
      commands.forEach(server::runCommand)
      context.waitTicks(3)
    }

    private fun onPlayer(block: (ServerPlayer) -> Unit) =
      server.runOnServer<RuntimeException> { block(it.playerList.players.first()) }

    /** Run part of our script. */
    private fun sendStage(name: String) = onPlayer { player ->
      val stack = NeuralHelpers.getStack(player).get()
      NeuralComputerHandler.tryGetServer(stack, player)!!.queueEvent("stage", arrayOf(name))
    }

    private fun stage(name: String, settle: Int = 5) {
      sendStage(name)
      waitForValue("stage_$name")
      context.waitTicks(settle)
    }

    private fun waitForValue(name: String): Any {
      val state = TestApi.states[computer]!!
      context.waitFor { state.finished || state.values.containsKey(name) }
      state.error?.let { throw AssertionError("Script failed: $it") }
      return state.values[name] ?: throw AssertionError("Script finished before setting $name")
    }

    private fun screenshot(name: String, settle: Int = 5, checks: Pixels.() -> Unit = {}) {
      context.waitTicks(settle)
      world.connection.waitForChunksRender()
      context.runOnClient<RuntimeException> { it.gui.toastManager().clear() } // These would cover our canvas
      val path = context.takeScreenshot(TestScreenshotOptions.of(name).disableCounterPrefix())
      Files.newInputStream(path).use(NativeImage::read).use { Pixels(name, it, failures).checks() }
    }
  }

  class Pixels(val name: String, val image: NativeImage, val failures: MutableList<String>) {
    fun pixel(x: Int, y: Int, expected: Int, what: String, tolerance: Int = 24) {
      val actual = image.getPixel(x, y)
      val matches = listOf(16, 8, 0).all { abs((actual shr it and 0xFF) - (expected shr it and 0xFF)) <= tolerance }
      if (!matches) {
        failures += "$name: wrong colour for $what at $x, $y: expected %06x, got %06x"
          .format(expected, actual and 0xFFFFFF)
      }
    }

    /** Check a pixel, using the coordinates of the 2D canvas. */
    fun canvas(x: Int, y: Int, expected: Int, what: String, tolerance: Int = 24) =
      pixel(x * image.width / 512, y * image.height / 288, expected, what, tolerance)
  }
}
