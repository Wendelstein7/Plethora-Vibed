package wendelstein7.plethora.test.client

import com.mojang.blaze3d.platform.InputConstants
import wendelstein7.plethora.Plethora
import wendelstein7.plethora.gameplay.neural.NeuralHelpers.PERIPHERAL_SIZE
import wendelstein7.plethora.gameplay.overlay.ScannerOverlayRenderer
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import wendelstein7.plethora.test.client.ClientTests.Pixels
import wendelstein7.plethora.test.hasTrinkets
import wendelstein7.plethora.util.config.ModMenuIntegration
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.CameraType
import net.minecraft.client.gui.screens.TitleScreen
import net.minecraft.client.GraphicsPreset
import net.minecraft.client.gui.screens.ChatScreen
import net.minecraft.client.gui.screens.DeathScreen
import net.minecraft.client.gui.screens.PauseScreen
import net.minecraft.client.gui.screens.WinScreen
import net.minecraft.client.gui.screens.inventory.InventoryScreen
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.item.ItemStack
import java.lang.ref.WeakReference
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.tan

/** A red rectangle on the screen, and a green box in front of the player. */
private const val MARK = """
  local c = modules().canvas() c.clear()
  c.addRectangle(10, 10, 60, 30, 0xFF0000FF)
  local o = modules().canvas3d() o.clear()
  o.create({ 0, 0, 0 }).addBox(-1, -0.4, 5, 2, 2, 0.1, 0x00FF00FF)
"""

/** Draws the canvases in all kinds of situations a player can get into. */
class SituationTests : FabricClientGameTest {
  override fun runTest(context: ClientGameTestContext) = Run(context).run()

  private class Run(context: ClientGameTestContext) : Scenes(context) {
    override fun scenes() {
      scene("death", block = ::death)
      scene("death with keep inventory", ModItems.GLASSES_MODULE, ModItems.KEYBOARD_MODULE) { deathKeepInventory() }
      command("gamerule keep_inventory false")
      scene("dimensions", block = ::dimensions)
      scene("end credits", ModItems.GLASSES_MODULE, ModItems.KEYBOARD_MODULE) { endCredits() }
      scene("rejoin", ModItems.GLASSES_MODULE, ModItems.KEYBOARD_MODULE) { rejoin() }
      scene("old levels", block = ::oldLevels)
      scene("taking off", block = ::takingOff)
      scene("changing modules", block = ::changingModules)
      scene("reboot", block = ::reboot)
      scene("window sizes", block = ::windowSizes)
      scene("views", block = ::views)
      scene("surroundings", block = ::surroundings)
      scene("screens", block = ::screens)
      scene("distances", block = ::distances)
      scene("frames", block = ::frames)
      scene("blocks in front", block = ::blocksInFront)
      scene("colours", block = ::colours)
      scene("text", block = ::text)
      scene("resource reload", block = ::resourceReload)
      scene("many frames", block = ::manyFrames)
      scene("many shapes", block = ::manyShapes)
      scene("cameras", block = ::cameras)
      scene("graphics presets", block = ::graphicsPresets)
      scene("all items", block = ::allItems)
      scene("scanner and sensor", block = ::overlays)
      scene("poses", block = ::poses)
    }

    // region Checks

    private fun Pixels.mark2d(what: String = "2D canvas") = canvas(40, 25, 0xFF0000, what, 40)
    private fun Pixels.mark3d(what: String = "3D canvas") = level(0.5, 0.6, 5.0, 0x00FF00, what, 40)
    private fun Pixels.no2d(what: String = "2D canvas") = absent(40 * image.width / 512, 25 * image.height / 288, 0xFF0000, what)
    private fun Pixels.no3d(what: String = "3D canvas") = level(0.5, 0.6, 5.0) { x, y -> absent(x, y, 0x00FF00, what) }

    /** Check something at a position relative to the player's eyes, if they are looking south. */
    private fun Pixels.level(x: Double, y: Double, z: Double, expected: Int, what: String, tolerance: Int = 24) =
      level(x, y, z) { px, py -> pixel(px, py, expected, what, tolerance) }

    private inline fun Pixels.level(x: Double, y: Double, z: Double, check: (Int, Int) -> Unit) {
      val scale = image.height / 2 / tan(35 * PI / 180) / z
      check((image.width / 2 - x * scale).toInt(), (image.height / 2 - y * scale).toInt())
    }

    private fun Pixels.absent(x: Int, y: Int, color: Int, what: String) {
      val actual = image.getPixel(x, y)
      if (listOf(16, 8, 0).all { abs((actual shr it and 0xFF) - (color shr it and 0xFF)) <= 60 }) {
        failures += "$name: $what should not be drawn"
      }
    }

    // endregion

    private fun checkKeyboard(what: String) {
      events()
      input.pressKey(InputConstants.KEY_G)
      checkEquals("key 71 false|key_up 71", events(), "keyboard $what")
    }

    private fun death() {
      command("gamerule keep_inventory false")
      lua(MARK)
      command("tp @a 0.5 -60 0.5 0 0", "kill @a")
      waitForScreen(DeathScreen::class.java)
      check(worn().isEmpty) { "Neural interface was not dropped" }
      screenshot("death") { no2d(); no3d() }
      respawn()
      screenshot("death_respawned") { no2d(); no3d() }

      // Pick it up and wear it again. By then, the computer has been turned off.
      context.waitTicks(100)
      command("tp @e[type=item] @p")
      context.waitTicks(5)
      state.values.remove("ready")
      val stack = onPlayer { player ->
        val inventory = player.inventory
        (0 until inventory.containerSize).map(inventory::getItem).firstOrNull { it.`is`(ModItems.NEURAL_INTERFACE) }?.copy()
      } ?: throw AssertionError("Neural interface was not picked up")
      command("clear @a")
      wear(stack)
      waitForStart()
      screenshot("death_worn") { no2d(); no3d() }
      lua(MARK)
      screenshot("death_redrawn") { mark2d(); mark3d() }
    }

    private fun deathKeepInventory() {
      command("gamerule keep_inventory true")
      lua(MARK)
      checkKeyboard("before dying")
      events()
      val oldPlayer = WeakReference(onPlayer { it })
      command("kill @a")
      waitForScreen(DeathScreen::class.java)
      context.waitTicks(40)
      val attached = events().split("|").count { it.startsWith("peripheral ") }
      check(attached <= 1) { "Modules were attached $attached times while dead" }
      screenshot("death_keep_inventory")
      respawn()
      lua(MARK)
      screenshot("death_keep_inventory_respawned") { mark2d(); mark3d() }
      checkKeyboard("after respawning")

      // This should keep working once the player's old entity is garbage collected
      for (i in 1..50) {
        if (oldPlayer.get() == null) break
        System.gc()
        context.waitTicks(5)
      }
      checkKeyboard("some time after respawning")
    }

    private fun dimensions() {
      command("setblock 0 99 0 minecraft:barrier", "tp @a 0.5 100 0.5 0 0")
      lua(MARK)
      screenshot("dimension_overworld") { mark2d(); mark3d() }

      command(
        "execute in minecraft:the_nether run forceload add 0 0"
      )
      context.waitTicks(40)
      command(
        "execute in minecraft:the_nether run fill -10 99 -10 10 110 14 minecraft:air",
        "execute in minecraft:the_nether run setblock 0 99 0 minecraft:barrier",
        "execute in minecraft:the_nether run tp @a 0.5 100 0.5 0 0"
      )
      context.waitFor({ it.level?.dimension()?.identifier()?.path == "the_nether" && it.gui.screen() == null }, 1200)
      world.connection.waitForChunksRender()
      screenshot("dimension_nether") { mark2d(); no3d("overworld's 3D canvas") }
      lua("root = modules().canvas3d().create({ 0, 0, 0 }) root.addBox(1.2, -0.4, 5, 1, 2, 0.1, 0x0000FFFF)")
      screenshot("dimension_nether_drawn") { level(1.7, 0.6, 5.0, 0x0000FF, "box in the nether", 40); no3d() }

      command("execute in minecraft:overworld run tp @a 0.5 100 0.5 0 0")
      context.waitFor({ it.level?.dimension()?.identifier()?.path == "overworld" && it.gui.screen() == null }, 1200)
      world.connection.waitForChunksRender()
      screenshot("dimension_returned") {
        mark2d(); mark3d()
        level(1.7, 0.6, 5.0) { x, y -> absent(x, y, 0x0000FF, "box from the nether") }
      }
      lua("root.recenter(0, 0, 0)")
      screenshot("dimension_recentered") { level(1.7, 0.6, 5.0, 0x0000FF, "recentered box", 40) }
      command("setblock 0 99 0 minecraft:air")
    }

    /** Leaving the End creates a new player, but keeps everything they were wearing. */
    private fun endCredits() {
      command("execute in minecraft:the_end run forceload add 100 100")
      context.waitTicks(40)
      command(
        "execute in minecraft:the_end run fill 95 89 95 105 95 105 minecraft:air",
        "execute in minecraft:the_end run setblock 100 90 100 minecraft:barrier",
        "execute in minecraft:the_end run tp @a 100.5 91 100.5 0 0"
      )
      context.waitFor({ it.level?.dimension()?.identifier()?.path == "the_end" && it.gui.screen() == null }, 1200)
      lua(MARK)
      screenshot("in_the_end") { mark2d(); mark3d() }
      command("execute in minecraft:the_end run setblock 100 91 100 minecraft:end_portal")
      context.waitForScreen(WinScreen::class.java)
      context.waitTicks(20)
      input.pressKey(InputConstants.KEY_ESCAPE)
      context.waitFor({ it.level?.dimension()?.identifier()?.path == "overworld" && it.gui.screen() == null }, 1200)
      command("tp @a 0.5 -60 0.5 0 0")
      world.connection.waitForChunksRender()
      lua(MARK)
      screenshot("after_credits") { mark2d(); mark3d() }
      checkKeyboard("after the credits")
    }

    private fun rejoin() {
      lua(MARK)
      state.values.remove("ready")
      val save = world.worldSave
      world.close()
      world = save.open()
      world.connection.waitForChunksRender()
      waitForStart()
      screenshot("rejoined") { no2d(); no3d() }
      lua(MARK)
      screenshot("rejoined_drawn") { mark2d(); mark3d() }
      checkKeyboard("after joining again")
    }

    /** Levels are large, so they should not stay in memory after leaving them. */
    private fun oldLevels() {
      command("setblock 2 -58 6 minecraft:diamond_ore", "summon minecraft:pig 0.5 -60 6.5 {NoAI:1b}")
      command("item replace entity @a weapon.mainhand with plethora:module_scanner", "item replace entity @a weapon.offhand with plethora:module_sensor")
      lua(MARK)
      context.waitTicks(20)
      command("item replace entity @a weapon.mainhand with minecraft:air", "item replace entity @a weapon.offhand with minecraft:air")
      val oldLevel = WeakReference(onClient { it.level })
      state.values.remove("ready")
      val save = world.worldSave
      world.close()
      world = save.open()
      world.connection.waitForChunksRender()
      waitForStart()
      for (i in 1..50) {
        if (oldLevel.get() == null) break
        System.gc()
        context.waitTicks(5)
      }
      check(oldLevel.get() == null) { "Old level is still in memory" }
    }

    private fun takingOff() {
      lua(MARK)
      val stack = worn()
      wear(ItemStack.EMPTY)
      screenshot("taken_off") { no2d(); no3d() }

      // The computer keeps running for a while, so the program can continue
      wear(stack)
      context.waitTicks(5)
      screenshot("put_on") { mark2d(); mark3d() }
      lua("modules().canvas().addRectangle(100, 10, 60, 30, 0x0000FFFF)")
      screenshot("put_on_drawn") { mark2d(); canvas(130, 25, 0x0000FF, "new object", 40) }

      wear(ItemStack.EMPTY)
      context.waitTicks(110)
      state.values.remove("ready")
      wear(stack)
      waitForStart()
      screenshot("put_on_later") { no2d(); no3d() }
      lua(MARK)
      screenshot("put_on_later_drawn") { mark2d(); mark3d() }
    }

    private fun changingModules() {
      lua(MARK + "canvas = c")
      neuralInventory { it.setItem(PERIPHERAL_SIZE + 1, ItemStack(ModItems.SENSOR_MODULE)) }
      context.waitTicks(5)
      // Modules are always attached again whenever one of them changes
      lua(MARK + "canvas = c")
      screenshot("module_added") { mark2d(); mark3d() }

      neuralInventory { it.setItem(PERIPHERAL_SIZE, ItemStack.EMPTY) }
      context.waitTicks(5)
      screenshot("module_removed") { no2d(); no3d() }
      val error = tryLua("canvas.addDot({ 1, 1 })").exceptionOrNull()
      check(error != null) { "Canvas can still be used after removing the glasses" }

      neuralInventory { it.setItem(PERIPHERAL_SIZE + 4, ItemStack(ModItems.GLASSES_MODULE)) }
      context.waitTicks(5)
      screenshot("module_returned") { no2d(); no3d() }
      lua(MARK)
      screenshot("module_returned_drawn") { mark2d(); mark3d() }
    }

    private fun reboot() {
      lua(MARK)
      state.values.remove("ready")
      onComputer { it.reboot() }
      waitForStart()
      // Objects always stayed around when rebooting, programs are expected to clear the canvas when they start
      screenshot("rebooted") { mark2d(); mark3d() }
      lua("modules().canvas().clear() modules().canvas3d().clear()")
      screenshot("rebooted_cleared") { no2d(); no3d() }
      lua(MARK)
      onComputer { it.shutdown() }
      context.waitTicks(5)
      screenshot("shut_down") { no2d(); no3d() }
      state.values.remove("ready")
      onComputer { it.turnOn() }
      waitForStart()
      lua(MARK)
      screenshot("turned_on") { mark2d(); mark3d() }
    }

    private fun windowSizes() {
      lua(MARK + """
        c.addRectangle(442, 248, 60, 30, 0x0000FFFF)
        c.addText({ 200, 10 }, "Some text", 0xFFFFFFFF)
        c.addItem({ 240, 40 }, "minecraft:diamond_block", 2)
      """)
      fun checkSize(name: String) = screenshot("window_$name", settle = 5) {
        mark2d(); mark3d()
        canvas(472, 263, 0x0000FF, "corner", 40)
      }

      for ((width, height) in listOf(320 to 240, 400 to 900, 1280 to 720, 1100 to 300)) {
        input.resizeWindow(width, height)
        checkSize("${width}x$height")
      }
      input.resizeWindow(1280, 960)
      for (scale in 1..4) {
        guiScale(scale)
        checkSize("scale$scale")
      }
      guiScale(0)
      input.resizeWindow(854, 480)
      checkSize("default")
    }

    private fun guiScale(scale: Int) = onClient {
      it.options.guiScale().set(scale)
      it.resizeGui()
    }

    private fun views() {
      lua(MARK)
      input.pressKey(InputConstants.KEY_F1)
      screenshot("hidden_hud") { no2d(); mark3d() }
      input.pressKey(InputConstants.KEY_F1)
      screenshot("shown_hud") { mark2d(); mark3d() }

      command("gamemode spectator @a")
      screenshot("spectator") { mark2d(); mark3d() }
      command("gamemode survival @a", "tp @a 0.5 -60 0.5 0 0")
      screenshot("survival") { mark2d(); mark3d() }

      onClient { it.options.cameraType = CameraType.THIRD_PERSON_BACK }
      screenshot("third_person_back") { mark2d() }
      onClient { it.options.cameraType = CameraType.THIRD_PERSON_FRONT }
      screenshot("third_person_front") { mark2d(); no3d() }
      onClient { it.options.cameraType = CameraType.FIRST_PERSON }

      // The hand is always in front
      command("item replace entity @a weapon.mainhand with minecraft:gold_block")
      lua("modules().canvas3d().create({ 0, 0, 0 }).addBox(-4, -2, 1.5, 8, 4, 0.1, 0x0000FFFF)")
      screenshot("hand", settle = 20) { pixel(300, 240, 0x0000FF, "box behind the hand", 40) }
      lua("""
        modules().canvas3d().clear()
        modules().canvas3d().create({ 0, 0, 0 }).addBox(-4, -2, 1.5, 8, 4, 0.1, 0x0000FFFF).setDepthTested(false)
      """)
      screenshot("hand_no_depth")
    }

    private fun surroundings() {
      lua(MARK + """
        local f = modules().canvas3d().create({ 0, 0, 0 }).addFrame({ 4, 3, 5 })
        f.addRectangle(0, 0, 100, 50, 0xFFFF00FF)
        f.addItem({ 110, 0 }, "minecraft:apple", 3)
      """)
      fun effect(name: String) {
        command("effect give @a minecraft:$name 1000 0 true")
        screenshot("effect_$name", settle = 40) { mark2d() }
        command("effect clear @a")
      }
      effect("blindness"); effect("darkness"); effect("night_vision"); effect("nausea"); effect("invisibility")

      command("time set midnight")
      screenshot("night", settle = 10) { mark2d(); mark3d() }
      command("time set noon")

      command("fill -5 -60 -5 5 -55 9 minecraft:glass", "fill -4 -60 -4 4 -56 8 minecraft:water")
      screenshot("underwater", settle = 20) { mark2d() }
      command("fill -4 -60 -4 4 -56 8 minecraft:air", "fill -4 -60 -4 4 -56 8 minecraft:lava")
      screenshot("lava", settle = 5) { mark2d() }
      command("fill -4 -60 -4 4 -56 8 minecraft:air", "fill -5 -60 -5 5 -55 9 minecraft:air", "tp @a 0.5 -60 0.5 0 0")

      command("summon minecraft:minecart 0.5 -60 0.5", "ride @p mount @e[type=minecart,limit=1]")
      check(onClient { it.player!!.isPassenger }) { "Player is not riding" }
      screenshot("riding") { mark2d() }
      command("ride @p dismount", "kill @e[type=minecart]", "tp @a 0.5 -60 0.5 0 0")

      command("time set midnight", "setblock 0 -60 0 minecraft:red_bed[part=head,facing=north]", "setblock 0 -60 1 minecraft:red_bed[facing=north]")
      onPlayer { it.startSleeping(BlockPos(0, -60, 0)) }
      screenshot("sleeping", settle = 40)
      onPlayer { it.stopSleepInBed(true, true) }
      command("setblock 0 -60 1 minecraft:air", "setblock 0 -60 0 minecraft:air", "time set noon", "tp @a 0.5 -60 0.5 0 0")
      context.waitTicks(20)
      screenshot("woken_up") { mark2d(); mark3d() }
    }

    private fun screens() {
      lua(MARK)
      command("gamemode survival @a", "tp @a 0.5 -60 0.5 0 0")
      input.pressKey(InputConstants.KEY_E)
      waitForScreen(InventoryScreen::class.java)
      screenshot("over_inventory")
      input.pressKey(InputConstants.KEY_ESCAPE)
      context.waitTicks(3)

      input.pressKey(InputConstants.KEY_T)
      waitForScreen(ChatScreen::class.java)
      screenshot("over_chat") { mark2d(); mark3d() }
      input.pressKey(InputConstants.KEY_ESCAPE)
      context.waitTicks(3)

      input.pressKey(InputConstants.KEY_ESCAPE)
      waitForScreen(PauseScreen::class.java)
      screenshot("over_pause")
      context.setScreen { null }
      screenshot("closed_screens") { mark2d(); mark3d() }

      input.pressKey(InputConstants.KEY_F3)
      screenshot("over_debug")
      input.pressKey(InputConstants.KEY_F3)
    }

    private fun distances() {
      lua("""
        local o = modules().canvas3d() o.clear() o = o.create({ 0, 0, 0 })
        o.addBox(-20, 10, 90, 40, 40, 1, 0x00FF00FF)
        o.addBox(-1, -0.4, -6, 2, 2, 1, 0x0000FFFF) -- Behind the camera
        local item = o.addItem({ 0, 1, -5 }, "minecraft:stone", 1)
        local f = o.addFrame({ 0, 2, -5 }) f.addText({ 0, 0 }, "Behind", 0xFFFFFFFF, 4)
      """)
      screenshot("far_away") { level(5.0, 30.0, 90.0, 0x00FF00, "far box", 40) }
      command("tp @a 0.5 -60 0.5 180 0")
      screenshot("behind") { level(-0.7, 0.6, 5.0, 0x0000FF, "box behind the player", 40) }
      command("tp @a 0.5 -60 0.5 0 0")

      // Inside of a box, and right in front of a frame
      lua("""
        local o = modules().canvas3d() o.clear() o = o.create({ 0, 0, 0 })
        o.addBox(-1, -1, -1, 2, 2, 2, 0x0000FF80)
      """)
      screenshot("inside_box") { check(image.getPixel(200, 100) and 0xFF > 180) { "Inside of the box is not drawn" } }
      lua("""
        local o = modules().canvas3d() o.clear() o = o.create({ 0, 0, 0 })
        o.addFrame({ 4, 2, 0 }).addRectangle(0, 0, 512, 288, 0xFF0000FF)
        o.addFrame({ 0.5, 0.1, 0.1 }).addRectangle(0, 0, 32, 32, 0x0000FFFF)
        o.addItem({ -0.4, 0, 0.4 }, "minecraft:stone", 1)
        o.addBox(-0.5, -0.6, -0.5, 1, 0.5, 1, 0x00FF00FF)
      """)
      screenshot("touching_camera")
      command("tp @a 400.5 -60 0.5 0 0")
      world.connection.waitForChunksRender()
      lua(MARK)
      command("tp @a 0.5 -60 0.5 0 0")
      world.connection.waitForChunksRender()
      screenshot("left_far_behind") { mark2d(); no3d() }
    }

    private fun frames() {
      // The transparent part of the front frame should not hide anything behind it
      lua("""
        local o = modules().canvas3d().create({ 0, 0, 0 })
        local front = o.addFrame({ 4, 2.3, 6 })
        front.addRectangle(0, 0, 100, 100, 0xFF0000FF)
        front.addRectangle(0, 100, 100, 100, 0xFF000080)
        local back = o.addFrame({ 4, 2.3, 6.5 })
        back.addRectangle(0, 0, 300, 250, 0x0000FFFF)
        o.addBox(-3, -0.5, 6.2, 2, 2, 0.1, 0x00FF00FF)
      """)
      screenshot("frames_overlapping") {
        frame(4.0, 2.3, 6.0, 50, 50, 0xFF0000, "front frame")
        frame(4.0, 2.3, 6.0, 200, 60, 0x0000FF, "frame behind a transparent part", 40)
      }

      lua("""
        modules().canvas3d().clear()
        local o = modules().canvas3d().create({ 0, 0, 0 })
        local f = o.addFrame({ 4, 2.3, 6 })
        f.addRectangle(0, 0, 512, 288, 0x000000FF)
        f.addRectangle(10, 10, 50, 40, 0xFF0000FF)
        f.addLine({ 10, 70 }, { 60, 70 }, 0x00FF00FF, 10)
        f.addDot({ 100, 30 }, 0x0000FFFF, 30)
        f.addTriangle({ 100, 60 }, { 70, 110 }, { 130, 110 }, 0xFF00FFFF)
        f.addPolygon({ 160, 10 }, { 140, 30 }, { 140, 60 }, { 180, 60 }, { 180, 30 }, 0x00FFFFFF)
        f.addLines({ 200, 10 }, { 200, 60 }, { 250, 60 }, { 250, 10 }, 0xFFFF00FF, 10)
        f.addItem({ 270, 10 }, "minecraft:diamond_block", 3)
        f.addItem({ 330, 10 }, "minecraft:apple", 3)
        f.addText({ 10, 130 }, "Some text", 0xFFFFFFFF, 4)
        f.addText({ 10, 170 }, "With a shadow", 0xFFFFFFFF, 4).setShadow(true)
        local g = f.addGroup({ 100, 100 }).addGroup({ 100, 100 }).addGroup({ 100, 0 })
        g.addRectangle(0, 0, 40, 40, 0xFF8800FF)
        g.addItem({ 50, 0 }, "minecraft:gold_block", 2)
        g.addText({ 100, 0 }, "Nested", 0xFF88FFFF, 2)
        f.addRectangle(270, 30, 60, 10, 0xFF0000FF) -- In front of the item
      """)
      screenshot("frame_objects") {
        fun check(x: Int, y: Int, color: Int, what: String) = frame(4.0, 2.3, 6.0, x, y, color, what, 40)
        check(35, 30, 0xFF0000, "rectangle")
        check(35, 70, 0x00FF00, "line")
        check(100, 30, 0x0000FF, "dot")
        check(100, 95, 0xFF00FF, "triangle")
        check(160, 45, 0x00FFFF, "polygon")
        check(225, 60, 0xFFFF00, "line loop")
        check(225, 10, 0xFFFF00, "line loop's last side")
        check(225, 35, 0x000000, "inside of the line loop")
        check(320, 220, 0xFF8800, "nested rectangle")
        check(280, 35, 0xFF0000, "rectangle in front of an item")
        check(500, 10, 0x000000, "corner")
        check(30, 240, 0x000000, "left side")
      }

      lua("""
        modules().canvas3d().clear()
        local o = modules().canvas3d().create({ 0, 0, 0 })
        o.addFrame({ 4, 2.3, 6 }) -- Empty
        local f = o.addFrame({ 4, 2.3, 6 })
        f.addRectangle(0, 0, 200, 200, 0x00FF0000)
        f.addText({ 220, 10 }, "Only text", 0xFF0000FF, 3)
        f.addItem({ 220, 60 }, "minecraft:apple", 3)
      """)
      screenshot("frame_transparent") { frame(4.0, 2.3, 6.0, 100, 100) { x, y -> absent(x, y, 0x00FF00, "transparent rectangle") } }
    }

    private fun Pixels.frame(x: Double, y: Double, z: Double, fx: Int, fy: Int, color: Int, what: String, tolerance: Int = 24) =
      frame(x, y, z, fx, fy) { px, py -> pixel(px, py, color, what, tolerance) }

    /** Find a position in a frame which is facing the player. */
    private inline fun Pixels.frame(x: Double, y: Double, z: Double, fx: Int, fy: Int, check: (Int, Int) -> Unit) =
      level(x - fx / 64.0, y - fy / 64.0, z, check)

    private fun blocksInFront() {
      command(
        "fill 0 -60 3 5 -57 5 minecraft:barrier", "fill 1 -60 4 4 -57 4 minecraft:water", "fill -1 -60 3 0 -57 5 minecraft:air", "fill -1 -60 4 0 -57 4 minecraft:glass",
        "fill -4 -60 4 -2 -57 4 minecraft:blue_stained_glass"
      )
      val draw = """
        modules().canvas3d().clear()
        local o = modules().canvas3d().create({ 0, 0, 0 })
        for _, z in ipairs { 2, 7 } do
          for x = -3, 3, 1.5 do
            o.addBox(x, z == 2 and -0.5 or 0.5, z, 0.5, 0.4, 0.1, 0xFF0000FF)
            o.addBox(x + 0.6, z == 2 and -0.5 or 0.5, z, 0.5, 0.4, 0.1, 0xFFFF00FF).setDepthTested(false)
          end
          local f = o.addFrame({ 3, z == 2 and 0.3 or 1.8, z })
          for x = 0, 400, 100 do f.addRectangle(x, 0, 50, 20, 0x00FF00FF) f.addText({ x + 50, 0 }, "Text", 0xFFFFFFFF, 2) end
        end
      """
      lua(draw)
      screenshot("behind_glass_and_water")
      onClient { it.options.improvedTransparency().set(true) }
      screenshot("behind_glass_and_water_improved", settle = 20)
      onClient { it.options.improvedTransparency().set(false) }
      context.waitTicks(20)
    }

    private fun colours() {
      lua("""
        local c = modules().canvas() c.clear()
        c.addRectangle(0, 0, 512, 288, 0x000000FF)
        for i = 0, 255 do
          local x, y = i % 32 * 16, math.floor(i / 32) * 16
          c.addRectangle(x, y, 14, 14, 0xFFFFFF00 + i)
          c.addText({ x, y + 130 }, "\7", 0xFFFFFF00 + i, 1.5)
        end
      """)
      screenshot("colours") {
        for (alpha in 0..255) {
          canvas(alpha % 32 * 16 + 7, alpha / 32 * 16 + 7, alpha * 0x10101, "alpha $alpha", 12)
        }
      }
    }

    private fun text() {
      lua("""
        local c = modules().canvas() c.clear()
        c.addRectangle(0, 0, 512, 288, 0x000000FF)
        c.addText({ 10, 10 }, "Latin-1: \233\232\235 \191\161 \163\176\177 \169", 0xFFFFFFFF)
        c.addText({ 10, 25 }, "Formatting: \167cred \167lbold\167r \167nunderline\167r \167mstrike\167r \167oitalic\167r normal", 0xFFFFFFFF)
        c.addText({ 10, 40 }, "Tabs:\ta\tbb\tccc\nSecond line\ta\n\nFourth line", 0xFFFFFFFF)
        c.addText({ 10, 90 }, "\167cColour\tcontinues\nnext line", 0xFFFFFFFF)
        c.addText({ 10, 120 }, utf8.char(0x20AC, 0x4E2D, 0x6587, 0x1F600), 0xFFFFFFFF)
        c.addText({ 10, 135 }, ("long "):rep(100), 0xFFFFFFFF)
        c.addText({ 10, 150 }, "Size 0.5", 0xFFFFFFFF, 0.5) c.addText({ 60, 150 }, "Size 3", 0xFFFFFFFF, 3)
        c.addText({ 10, 180 }, "Half", 0xFFFFFF80, 3) c.addText({ 110, 180 }, "Shadow", 0xFFFFFF80, 3).setShadow(true)
        local o = modules().canvas3d().create({ 0, 0, 0 })
      """)
      screenshot("text")
    }

    private fun resourceReload() {
      val draw = MARK + """
        local f = modules().canvas3d().create({ 0, 0, 0 }).addFrame({ 4, 2.3, 6 })
        f.addRectangle(0, 0, 100, 100, 0x0000FFFF) f.addText({ 110, 10 }, "Text", 0xFFFFFFFF, 4) f.addItem({ 110, 50 }, "minecraft:apple", 3)
        c.addItem({ 100, 10 }, "plethora:module_glasses", 2)
      """
      lua(draw)
      fun check(name: String) = screenshot(name) { mark2d(); mark3d(); frame(4.0, 2.3, 6.0, 50, 90, 0x0000FF, "frame", 40) }
      check("before_reload")
      val reload = onClient { it.reloadResourcePacks() }
      context.waitFor({ reload.isDone && it.gui.overlay() == null }, 2400)
      world.connection.waitForChunksRender()
      check("after_reload")
    }

    /** Spectating some mobs applies a shader to the whole level, which uses its own depth buffer. */
    private fun cameras() {
      lua("""
        local c = modules().canvas() c.clear() c.addRectangle(10, 10, 60, 30, 0xFF0000FF)
        local o = modules().canvas3d() o.clear() o = o.create({ 0, 0, 0 })
        o.addBox(-1, -1, 5, 2, 2, 0.1, 0x00FF00FF)
        o.addFrame({ 4, 2, 6 }).addRectangle(0, 0, 100, 100, 0x0000FFFF)
        o.addItem({ -3, 0, 5 }, "minecraft:stone", 1).setDepthTested(false)
      """)
      for (mob in listOf("creeper", "spider", "enderman")) {
        command("gamemode spectator @a", "summon minecraft:$mob 0.5 -60 0.5 {NoAI:1b,Rotation:[0f,0f]}", "spectate @e[type=$mob,limit=1] @p")
        screenshot("spectating_$mob", settle = 10)
        command("spectate", "gamemode creative @a", "kill @e[type=$mob]", "tp @a 0.5 -60 0.5 0 0")
      }
      command("item replace entity @a weapon.mainhand with minecraft:spyglass")
      input.holdMouse(InputConstants.MOUSE_BUTTON_RIGHT)
      screenshot("spyglass", settle = 20)
      input.releaseMouse(InputConstants.MOUSE_BUTTON_RIGHT)
      command("item replace entity @a weapon.mainhand with minecraft:air")
      input.holdKey(InputConstants.KEY_W)
      screenshot("walking", settle = 6) { mark2d() }
      input.releaseKey(InputConstants.KEY_W)
    }

    private fun graphicsPresets() {
      lua(MARK + """
        local f = modules().canvas3d().create({ 0, 0, 0 }).addFrame({ 4, 2.3, 6 })
        f.addRectangle(0, 0, 100, 100, 0x0000FFFF) f.addItem({ 110, 50 }, "minecraft:apple", 3)
      """)
      for (preset in GraphicsPreset.entries) {
        if (preset == GraphicsPreset.CUSTOM) continue
        onClient { it.options.applyGraphicsPreset(preset) }
        context.waitTicks(40)
        screenshot("preset_${preset.serializedName}", settle = 20) { mark2d(); mark3d(); frame(4.0, 2.3, 6.0, 50, 90, 0x0000FF, "frame", 40) }
      }
      context.restoreDefaultGameOptions()
    }

    /** Draw every item in the game, in all three places where items can be drawn. */
    private fun allItems() {
      val items = BuiltInRegistries.ITEM.keySet().map { it.toString() }.sorted()
      for ((page, ids) in items.chunked(32 * 18).withIndex()) {
        val list = "local items = { ${ids.joinToString(",") { "'$it'" }} }"
        val clear = "modules().canvas().clear() modules().canvas3d().clear()"
        lua("""
          $list $clear
          local c = modules().canvas()
          for i, item in ipairs(items) do i = i - 1 c.addItem({ i % 32 * 16, math.floor(i / 32) * 16 }, item, 1) end
        """)
        screenshot("items_2d_$page")
        lua("""
          $list $clear
          local f = modules().canvas3d().create({ 0, 0, 0 }).addFrame({ 4, 2.25, 4 })
          f.addRectangle(0, 0, 512, 288, 0x404040FF)
          for i, item in ipairs(items) do i = i - 1 f.addItem({ i % 32 * 16, math.floor(i / 32) * 16 }, item, 1) end
        """)
        screenshot("items_frame_$page")
        lua("""
          $list $clear
          local o = modules().canvas3d().create({ 0, 0, 0 })
          for i, item in ipairs(items) do
            i = i - 1
            o.addItem({ 4 - i % 32 / 4, 2.2 - math.floor(i / 32) / 4, 4 }, item, 0.2).setDepthTested(i % 2 == 0)
          end
        """)
        screenshot("items_3d_$page")
      }
    }

    private fun overlays() {
      command(
        "fill -4 -60 4 4 -56 4 minecraft:stone", "setblock 2 -58 6 minecraft:diamond_ore", "setblock -2 -58 6 minecraft:gold_ore",
        "summon minecraft:pig 0.5 -60 6.5 {NoAI:1b}"
      )
      screenshot("overlay_none")
      command("item replace entity @a weapon.mainhand with plethora:module_scanner")
      screenshot("overlay_scanner_hand", settle = 20)
      command("setblock 2 -58 6 minecraft:air")
      screenshot("overlay_scanner_mined", settle = 20)
      command("item replace entity @a weapon.offhand with plethora:module_sensor")
      screenshot("overlay_both", settle = 20)
      input.pressKey(InputConstants.KEY_F1)
      screenshot("overlay_hidden_hud")
      input.pressKey(InputConstants.KEY_F1)

      // A typing error in the settings used to crash the game
      val colours = Plethora.config.scanner.oreColours
      val gold = colours.put("minecraft:gold_ore", "gold")!!
      onClient { ScannerOverlayRenderer.clearCache() }
      screenshot("overlay_invalid_colour", settle = 20)
      if (FabricLoader.getInstance().isModLoaded("modmenu")) onClient { ModMenuIntegration.modConfigScreenFactory.create(TitleScreen()) }
      colours["minecraft:gold_ore"] = gold
      onClient { ScannerOverlayRenderer.clearCache() }

      command("setblock 0 99 0 minecraft:barrier", "tp @a 0.5 100 0.5 0 0")
      screenshot("overlay_nothing_nearby", settle = 20)
    }

    private fun poses() {
      command("fill -4 -60 5 4 -56 5 minecraft:white_concrete", "effect give @a minecraft:night_vision 1000 0 true")
      onClient { it.options.cameraType = CameraType.THIRD_PERSON_FRONT }
      fun pose(name: String) {
        command("tp @a 0.5 -60 0.5 30 0")
        screenshot("pose_$name", settle = 10)
      }
      pose("standing")
      input.holdShift()
      pose("sneaking")
      input.releaseShift()
      if (hasTrinkets) {
        command("item replace entity @a armor.head with minecraft:iron_helmet")
        pose("helmet")
        command("item replace entity @a armor.head with minecraft:carved_pumpkin")
        pose("pumpkin")
        command("item replace entity @a armor.head with minecraft:air")
      }
      command("effect give @a minecraft:invisibility 1000 0 true")
      pose("invisible")
      command("effect clear @a", "item replace entity @a weapon.mainhand with plethora:neural_interface",
        "item replace entity @a weapon.offhand with plethora:module_glasses")
      pose("holding")
      command("attribute @p minecraft:scale base set 2")
      pose("giant")
      command("attribute @p minecraft:scale base set 1")
    }

    private fun manyFrames() {
      fun textures(): Int {
        val textures = FRAME_TEXTURES.get(null) as List<*>
        return onClient { textures.size }
      }

      lua("""
        for i = 1, 40 do
          local o = modules().canvas3d() o.clear() o = o.create({ 0, 0, 0 })
          for j = 1, 100 do o.addFrame({ j % 10, j / 10, 10 }).addRectangle(0, 0, 10, 10, 0xFF0000FF) end
          sleep(0.05)
        end
      """)
      screenshot("many_frames")
      checkEquals(100, textures(), "textures for 100 frames")
      lua(MARK + "o.create({ 0, 0, 0 }).addFrame({ 0, 0, 10 }).addDot({ 1, 1 })")
      checkEquals(1, textures(), "textures for a single frame")
      lua(MARK)
      checkEquals(0, textures(), "textures without any frames")
      lua(MARK + "o.create({ 0, 0, 0 }).addFrame({ 0, 0, 10 }).addDot({ 1, 1 })")
      wear(ItemStack.EMPTY)
      context.waitTicks(5)
      checkEquals(0, textures(), "textures after taking off the neural interface")
    }

    /** Shapes are combined to draw them faster, which should not change their order. */
    private fun manyShapes() {
      lua("""
        local c = modules().canvas() c.clear()
        c.addRectangle(0, 0, 512, 288, 0x000000FF)

        -- Each of these covers the previous one, with things in between which can't be combined with them
        local colours = { 0xFF0000FF, 0x00FF00FF, 0x0000FFFF }
        for i = 1, 600 do
          c.addRectangle(20, 20, 60, 40, colours[i % 3 + 1])
          if i % 2 == 0 then c.addText({ 22, 22 }, "\7\7\7", 0xFFFFFFFF, 2) end
          if i % 50 == 0 then c.addItem({ 40, 30 }, "minecraft:stone") end
        end
        c.addRectangle(20, 20, 60, 40, 0xFF8000FF)

        -- Shapes of all colours and kinds next to each other
        for i = 0, 2999 do c.addRectangle(100 + i % 100 * 4, math.floor(i / 100) * 4, 4, 4, colours[math.floor(i / 100) % 3 + 1]) end
        c.addTriangle({ 20, 100 }, { 20, 160 }, { 80, 160 }, 0x00FFFFFF)
        c.addLine({ 20, 200 }, { 80, 200 }, 0xFFFF00FF, 10)

        -- A half transparent one on top of all of these, and one which is partly outside of the screen
        c.addRectangle(100, 0, 100, 120, 0xFFFFFF80)
        local g = c.addGroup({ 480, 250 }) g.addRectangle(0, 0, 500, 500, 0xFF00FFFF)
        c.addRectangle(600, 600, 10, 10, 0xFFFFFFFF)
      """)
      screenshot("many_shapes") {
        canvas(26, 26, 0xFF8000, "the last rectangle, above text")
        canvas(48, 38, 0xFF8000, "the last rectangle, above an item")
        listOf(0xFF0000, 0x00FF00, 0x0000FF).forEachIndexed { i, colour ->
          canvas(302, i * 4 + 2, colour, "row $i")
          canvas(490, i * 4 + 86, colour, "row ${i + 21}")
        }
        canvas(150, 2, 0xFF8080, "a transparent rectangle", 40)
        canvas(30, 150, 0x00FFFF, "a triangle")
        canvas(50, 200, 0xFFFF00, "a line")
        canvas(500, 270, 0xFF00FF, "a rectangle in a group")
        canvas(5, 5, 0x000000, "the background")
      }

      // As much as fits on a canvas, all on top of each other
      for (add in listOf("c.addText({ 100, 100 }, 'Text')", "c.addText({ 1, 1 }, ('\\167l\\167nW'):rep(100))", "c.addDot({ 100, 100 })")) {
        lua("local c = modules().canvas() c.clear() while pcall(function() $add end) do end")
        context.waitTicks(5)
      }
      lua("modules().canvas().clear()")
    }
  }

  private companion object {
    val FRAME_TEXTURES = Class.forName("wendelstein7.plethora.gameplay.modules.glasses.render.FrameTexture")
      .getDeclaredField("textures").apply { isAccessible = true }
  }
}
