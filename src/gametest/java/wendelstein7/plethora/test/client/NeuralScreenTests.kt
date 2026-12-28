package wendelstein7.plethora.test.client

import com.mojang.blaze3d.platform.InputConstants
import dan200.computercraft.shared.ModRegistry
import dan200.computercraft.shared.computer.blocks.AbstractComputerBlockEntity
import dan200.computercraft.shared.computer.inventory.AbstractComputerMenu
import eu.pb4.trinkets.impl.slots.SurvivalTrinketSlot
import wendelstein7.plethora.gameplay.client.gui.NeuralInterfaceScreen
import wendelstein7.plethora.gameplay.client.gui.ViewSwapButton
import wendelstein7.plethora.gameplay.modules.keyboard.KeyboardComputerScreen
import wendelstein7.plethora.gameplay.neural.NeuralHelpers.INV_SIZE
import wendelstein7.plethora.gameplay.neural.NeuralHelpers.PERIPHERAL_SIZE
import wendelstein7.plethora.gameplay.neural.NeuralInterfaceScreenHandler
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import wendelstein7.plethora.test.ScriptState
import wendelstein7.plethora.test.TestApi
import wendelstein7.plethora.test.hasTrinkets
import wendelstein7.plethora.test.installScript
import wendelstein7.plethora.test.script
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext
import net.fabricmc.fabric.api.client.creativetab.v1.FabricCreativeModeInventoryScreen
import net.minecraft.client.gui.components.inventory.SlotGroup
import net.minecraft.client.gui.components.inventory.SlotWidget
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.ChatScreen
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen
import net.minecraft.client.gui.screens.inventory.InventoryScreen
import net.minecraft.client.input.KeyEvent
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.inventory.ContainerInput
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.CreativeModeTabs
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import java.lang.reflect.Method

private const val MODEM = "computercraft:wireless_modem_advanced"

/** The first slot of the player's inventory and their hotbar, in the screen of the neural interface. */
private const val MAIN = INV_SIZE
private const val HOTBAR = MAIN + 27

/** Uses the neural interface's screen, the player's inventory and the keyboard with real mouse and keyboard input. */
class NeuralScreenTests : FabricClientGameTest {
  override fun runTest(context: ClientGameTestContext) = Run(context).run()

  private class Run(context: ClientGameTestContext) : Scenes(context) {
    override fun scenes() {
      scene("moving modules", modules = arrayOf(), block = ::movingModules)
      scene("moving peripherals", modules = arrayOf(), block = ::movingPeripherals)
      scene("client predictions", modules = arrayOf(), block = ::predictions)
      scene("hidden slots", ModItems.GLASSES_MODULE) { hiddenSlots() }
      scene("hotbar keys", ModItems.GLASSES_MODULE) { hotbarKeys() }
      scene("screen and computer", ModItems.GLASSES_MODULE) { screenAndComputer() }
      scene("equipping", block = ::equipping)
      scene("keyboard and screens", ModItems.KEYBOARD_MODULE) { keyboardAndScreens() }
      scene("keyboard on computers", block = ::keyboardOnComputers)
      scene("creative inventory", block = ::creativeInventory)
      scene("tooltips", block = ::tooltips)
    }

    // region Helpers

    /** Open the screen in the way players do, by right-clicking with a neural connector. */
    private fun openScreen() {
      command("item replace entity @a hotbar.8 with plethora:neural_connector")
      input.pressKey(InputConstants.KEY_9)
      context.waitTicks(3)
      input.pressMouse(InputConstants.MOUSE_BUTTON_RIGHT)
      waitForScreen(NeuralInterfaceScreen::class.java)
    }

    private fun <T> onScreen(block: (AbstractContainerScreen<*>) -> T): T =
      onClient { block(it.gui.screen() as? AbstractContainerScreen<*> ?: throw AssertionError("Wrong screen: ${it.gui.screen()}")) }

    private fun swapView() {
      val (x, y) = onScreen { screen ->
        val button = screen.children().filterIsInstance<ViewSwapButton>().single()
        Pair(button.x + 8, button.y + 8)
      }
      click(x, y)
    }

    private fun slotPosition(index: Int): Pair<Int, Int> = onScreen {
      val slot = it.menu.slots[index]
      Pair(LEFT.getInt(it) + slot.x + 8, TOP.getInt(it) + slot.y + 8)
    }

    private fun hover(index: Int) = slotPosition(index).let { (x, y) -> moveTo(x, y) }.also { context.waitTicks(2) }

    private fun clickSlot(index: Int, button: Int = InputConstants.MOUSE_BUTTON_LEFT) =
      slotPosition(index).let { (x, y) -> click(x, y, button) }

    private fun shiftClickSlot(index: Int) = slotPosition(index).let { (x, y) -> shiftClick(x, y) }

    private fun hoveredSlot(): Slot? = onScreen { (HOVERED.invoke(it) as SlotWidget?)?.slot() }

    /** Get the contents of the neural interface, and check that the client and server agree on them. */
    private fun contents(what: String): String {
      context.waitTicks(3)
      val stacks = neuralInventory { inventory -> List(INV_SIZE) { inventory.getItem(it).copy() } }
      val shown = onScreen { screen -> List(INV_SIZE) { screen.menu.slots[it].item.copy() } }
      checkEquals(describe(stacks), describe(shown), "$what on the client")
      return describe(stacks)
    }

    private fun describe(stacks: List<ItemStack>) = stacks.withIndex().filter { !it.value.isEmpty }.joinToString(" ") { (i, stack) ->
      "$i=${BuiltInRegistries.ITEM.getKey(stack.item).path}" + if (stack.count == 1) "" else "*${stack.count}"
    }

    private fun count(item: Item) = onPlayer { player ->
      player.inventory.filter { it.`is`(item) }.sumOf { it.count } + player.containerMenu.carried.let { if (it.`is`(item)) it.count else 0 }
    }

    private fun carried() = onPlayer { it.containerMenu.carried.copy() }

    // endregion

    // region Neural interface screen

    private fun movingModules() {
      command(
        "gamemode survival @a", "give @a plethora:module_glasses 3", "give @a plethora:module_sensor 1",
        "give @a minecraft:dirt 5"
      )
      openScreen()
      swapView()

      // Only one of each stack can be inserted
      clickSlot(HOTBAR)
      clickSlot(PERIPHERAL_SIZE)
      checkEquals("5=module_glasses", contents("inserted module"), "inserted module")
      checkEquals(2, carried().count, "carried modules")
      clickSlot(HOTBAR)
      check(carried().isEmpty) { "Still carrying ${carried()}" }

      // Other items don't fit
      clickSlot(HOTBAR + 2)
      clickSlot(PERIPHERAL_SIZE + 1)
      checkEquals("5=module_glasses", contents("inserted dirt"), "inserted dirt")
      clickSlot(HOTBAR + 2)

      shiftClickSlot(HOTBAR + 1)
      checkEquals("5=module_glasses 6=module_sensor", contents("shift-clicked module"), "shift-clicked module")
      shiftClickSlot(HOTBAR + 2)
      checkEquals("5=module_glasses 6=module_sensor", contents("shift-clicked dirt"), "shift-clicked dirt")
      screenshot("screen_modules")

      // The computer notices this right away
      checkEquals(true, lua("return modules().hasModule('plethora:sensor') and modules().hasModule('plethora:glasses')"), "modules")

      shiftClickSlot(PERIPHERAL_SIZE)
      checkEquals("6=module_sensor", contents("shift-clicked slot"), "shift-clicked slot")
      checkEquals(3, count(ModItems.GLASSES_MODULE), "returned modules")

      // Drag a stack over all slots
      val from = (0 until INV_SIZE + 36).first { i -> onScreen { screen -> i >= INV_SIZE && screen.menu.slots[i].item.`is`(ModItems.GLASSES_MODULE) } }
      clickSlot(from)
      val carrying = carried().count
      hover(PERIPHERAL_SIZE + 2)
      input.holdMouse(InputConstants.MOUSE_BUTTON_LEFT)
      hover(PERIPHERAL_SIZE + 3)
      hover(PERIPHERAL_SIZE + 4)
      input.releaseMouse(InputConstants.MOUSE_BUTTON_LEFT)
      context.waitTicks(3)
      contents("dragged modules")
      checkEquals(3, count(ModItems.GLASSES_MODULE) + neuralInventory { i -> i.items.count { it.`is`(ModItems.GLASSES_MODULE) } },
        "total after dragging $carrying modules")

      // Dropping
      clickSlot(from)
      hover(PERIPHERAL_SIZE + 1)
      input.pressKey(InputConstants.KEY_Q)
      contents("dropped module")
      input.pressKey(InputConstants.KEY_ESCAPE)
      context.waitTicks(3)
      check(onClient { it.gui.screen() == null }) { "Screen was not closed" }
    }

    private fun movingPeripherals() {
      command("gamemode survival @a", "give @a $MODEM 3", "give @a plethora:module_glasses 1", "give @a computercraft:speaker 1")
      openScreen()

      // Modules can't be used as peripherals
      clickSlot(HOTBAR + 1)
      clickSlot(0)
      checkEquals("", contents("module as peripheral"), "module as peripheral")
      clickSlot(HOTBAR + 1)

      clickSlot(HOTBAR)
      clickSlot(0)
      clickSlot(HOTBAR)
      checkEquals("0=wireless_modem_advanced", contents("inserted modem"), "inserted modem")
      shiftClickSlot(HOTBAR + 2)
      checkEquals("0=wireless_modem_advanced 1=speaker", contents("shift-clicked speaker"), "shift-clicked speaker")
      checkEquals("modem speaker", lua("return peripheral.getType('bottom') .. ' ' .. peripheral.getType('top')"), "peripherals")
      screenshot("screen_peripherals")

      // Modules go to the other view
      shiftClickSlot(HOTBAR + 1)
      checkEquals("0=wireless_modem_advanced 1=speaker 5=module_glasses", contents("shift-clicked module"), "shift-clicked module")
    }

    /**
     * The client shows the result of a click before the server has answered. It should be right about this, as items would
     * otherwise jump into a slot and back out of it.
     */
    private fun predictions() {
      command("gamemode survival @a", "give @a plethora:module_laser 1", "give @a $MODEM 1", "give @a minecraft:dirt 1")
      openScreen()
      val laser = HOTBAR; val modem = HOTBAR + 1; val dirt = HOTBAR + 2

      fun use(slot: Int, type: ContainerInput, expected: String, what: String, button: Int = 0) {
        val predicted = onClient { mc ->
          val menu = mc.player!!.containerMenu
          mc.gameMode!!.handleContainerInput(menu.containerId, slot, button, type, mc.player!!)
          describe(List(INV_SIZE) { menu.slots[it].item.copy() })
        }
        checkEquals(expected, predicted, "$what, before the server answers")
        checkEquals(expected, contents(what), what)
      }
      fun click(slot: Int, expected: String, what: String) = use(slot, ContainerInput.PICKUP, expected, what)

      click(laser, "", "picked up laser")
      click(0, "", "laser as peripheral")
      check(carried().`is`(ModItems.LASER_MODULE)) { "No longer carrying the laser" }
      click(laser, "", "put back laser")
      use(0, ContainerInput.SWAP, "", "laser as peripheral with a key")
      use(laser, ContainerInput.QUICK_MOVE, "5=module_laser", "shift-clicked laser")
      use(PERIPHERAL_SIZE, ContainerInput.QUICK_MOVE, "", "taken out laser")

      click(modem, "", "picked up modem")
      click(PERIPHERAL_SIZE, "", "modem as module")
      click(0, "0=wireless_modem_advanced", "modem as peripheral")
      use(dirt, ContainerInput.QUICK_MOVE, "0=wireless_modem_advanced", "shift-clicked dirt")
    }

    private fun hiddenSlots() {
      openScreen()
      fun checkSlots(visible: IntRange, what: String) {
        // Every position where one of the slots can be
        val seen = mutableSetOf<Int>()
        val (left, top) = onScreen { LEFT.getInt(it) to TOP.getInt(it) }
        for (pos in NeuralInterfaceScreenHandler.slotPositions) {
          moveTo(left + pos.x() + 8, top + pos.y() + 8)
          context.waitTicks(2)
          hoveredSlot()?.let { seen += it.index }
        }
        checkEquals(visible.toSet(), seen, "slots in $what")

        // The same for those which can be selected using the keyboard
        val active = onScreen { screen ->
          screen.children().filterIsInstance<SlotGroup>().flatMap { it.children() }.filterIsInstance<SlotWidget>()
            .filter { it.isActive }.map { it.slot().index }.filter { it < INV_SIZE }
        }
        checkEquals(visible.toSet(), active.toSet(), "active slots in $what")
      }

      checkSlots(0 until PERIPHERAL_SIZE, "the peripherals view")
      swapView()
      checkSlots(PERIPHERAL_SIZE until INV_SIZE, "the modules view")

      // The view should be kept when resizing the window
      input.resizeWindow(1280, 720)
      context.waitTicks(3)
      checkSlots(PERIPHERAL_SIZE until INV_SIZE, "the modules view after resizing")
      screenshot("screen_resized")
      input.resizeWindow(427, 240)
      context.waitTicks(3)
      screenshot("screen_small")
      input.resizeWindow(854, 480)
      context.waitTicks(3)
      swapView()
      checkSlots(0 until PERIPHERAL_SIZE, "the peripherals view after swapping back")
    }

    private fun hotbarKeys() {
      command("gamemode survival @a", "give @a plethora:module_sensor 4", "give @a minecraft:dirt 5")
      openScreen()

      // The terminal has the focus at first, so it receives all keys
      hover(0)
      input.pressKey(InputConstants.KEY_1)
      checkEquals("5=module_glasses", contents("key while using the terminal"), "key while using the terminal")
      checkEquals("key 49 false|key_up 49", events(), "events while using the terminal")

      // Clicking the button takes away its focus
      swapView()
      hover(PERIPHERAL_SIZE)
      input.pressKey(InputConstants.KEY_2)
      checkEquals("5=module_glasses", contents("swapped with dirt"), "swapped with dirt")
      input.pressKey(InputConstants.KEY_1)
      checkEquals("5=module_sensor", contents("swapped with a stack"), "swapped with a stack")
      checkEquals(3, count(ModItems.SENSOR_MODULE), "remaining modules")
      checkEquals(1, count(ModItems.GLASSES_MODULE), "swapped modules")
      input.pressKey(InputConstants.KEY_5)
      checkEquals("", contents("swapped with an empty slot"), "swapped with an empty slot")
      input.pressKey(InputConstants.KEY_5)
      checkEquals("5=module_sensor", contents("swapped back"), "swapped back")
      input.pressKey(InputConstants.KEY_F)
      checkEquals("", contents("swapped with the offhand"), "swapped with the offhand")
      check(onPlayer { it.offhandItem.`is`(ModItems.SENSOR_MODULE) }) { "Offhand does not contain the module" }
    }

    private fun screenAndComputer() {
      openScreen()
      input.pressKey(InputConstants.KEY_A)
      input.typeChar('a'.code)
      checkEquals("key 65 false|key_up 65|char a", events(), "typing in the terminal")

      // Click on the 5th character of the 3rd line
      val (left, top) = onScreen { LEFT.getInt(it) to TOP.getInt(it) }
      val border = NeuralInterfaceScreenHandler.BORDER + 2
      click(left + AbstractComputerMenu.SIDEBAR_WIDTH + border + 4 * 6 + 3, top + border + 2 * 9 + 4)
      checkEquals("mouse_click 1 5 3", events(), "clicking in the terminal")

      // Turning off the computer should neither close the screen, nor break the slots
      onComputer { it.shutdown() }
      context.waitTicks(5)
      check(onClient { it.gui.screen() is NeuralInterfaceScreen }) { "Screen was closed when turning off the computer" }
      swapView()
      shiftClickSlot(PERIPHERAL_SIZE)
      checkEquals("", contents("moved while turned off"), "moved while turned off")
      screenshot("screen_turned_off")
      input.pressKey(InputConstants.KEY_ESCAPE)
      context.waitTicks(3)
      check(onClient { it.gui.screen() == null }) { "Screen was not closed" }

      // Opening it again turns on the computer
      state.values.remove("ready")
      openScreen()
      waitForStart()

      val stack = worn()
      wear(ItemStack.EMPTY)
      context.waitTicks(5)
      check(onClient { it.gui.screen() == null }) { "Screen is still open after taking off the neural interface" }
      input.pressMouse(InputConstants.MOUSE_BUTTON_RIGHT)
      context.waitTicks(5)
      check(onClient { it.gui.screen() == null }) { "Screen can be opened without a neural interface" }
      wear(stack)
      openScreen()
      command("gamerule keep_inventory true", "kill @a")
      context.waitFor { it.gui.screen() !is NeuralInterfaceScreen }
      respawn()
      openScreen()
    }

    private fun equipping() {
      command("gamemode survival @a", "tp @a 0.5 -60 0.5 0 -60")
      lua("os.setComputerLabel('First')")
      val first = worn()
      wear(ItemStack.EMPTY)
      val second = newInterface(ModItems.SENSOR_MODULE)
      onPlayer {
        it.inventory.setItem(0, first)
        it.inventory.setItem(1, second)
      }

      // Put on the first one, and then replace it by the second one
      val total = if (hasTrinkets) 1 else 2 // The helmet slot is a part of the inventory, so this includes the worn one
      input.pressKey(InputConstants.KEY_1)
      context.waitTicks(3)
      input.pressMouse(InputConstants.MOUSE_BUTTON_RIGHT)
      context.waitTicks(5)
      checkEquals("First", worn().hoverName.string, "first neural interface")
      checkEquals(total, count(ModItems.NEURAL_INTERFACE), "interfaces after putting on the first one")
      input.pressKey(InputConstants.KEY_2)
      context.waitTicks(3)
      input.pressMouse(InputConstants.MOUSE_BUTTON_RIGHT)
      waitForStart()
      checkEquals(true, lua("return modules().hasModule('plethora:sensor')"), "sensor of the second neural interface")
      checkEquals("First", onPlayer { it.inventory.getItem(1).hoverName.string }, "swapped neural interface")
      checkEquals(total, count(ModItems.NEURAL_INTERFACE), "interfaces after swapping")

      // Creative mode does not copy it either, which it does with any other helmet
      command("gamemode creative @a")
      context.waitTicks(3)
      input.pressMouse(InputConstants.MOUSE_BUTTON_RIGHT)
      context.waitTicks(5)
      checkEquals("First", worn().hoverName.string, "neural interface swapped in creative mode")
      checkEquals(total, count(ModItems.NEURAL_INTERFACE), "interfaces after swapping in creative mode")
      wear(ItemStack.EMPTY)
      context.waitTicks(3)
      input.pressMouse(InputConstants.MOUSE_BUTTON_RIGHT)
      context.waitTicks(5)
      check(!worn().isEmpty) { "Neural interface was not put on in creative mode" }
      checkEquals(total - 1, count(ModItems.NEURAL_INTERFACE), "interfaces after putting one on in creative mode")
      check(onClient { it.player!!.mainHandItem.isEmpty }) { "The client still has a neural interface in its hand" }
      command("gamemode survival @a")
      context.waitTicks(3)

      input.pressKey(InputConstants.KEY_E)
      waitForScreen(InventoryScreen::class.java)
      screenshot("inventory_worn")

      // Take it off using the helmet slot, or the one added by Trinkets which appears when hovering over that
      val face = if (hasTrinkets) onScreen { screen -> screen.menu.slots.first { it is SurvivalTrinketSlot }.index } else 5
      hover(5)
      clickSlot(face)
      check(carried().`is`(ModItems.NEURAL_INTERFACE)) { "Neural interface was not picked up" }
      check(worn().isEmpty) { "Neural interface is still worn" }
      screenshot("inventory_taken_off")
      clickSlot(9)
      check(onPlayer { it.inventory.getItem(9).`is`(ModItems.NEURAL_INTERFACE) }) { "Neural interface was not put down" }
      shiftClickSlot(9)
      check(!worn().isEmpty) { "Neural interface was not put on by shift-clicking" }
      hover(5)
      hover(face)
      input.pressKey(InputConstants.KEY_Q)
      context.waitTicks(3)
      check(worn().isEmpty) { "Neural interface was not dropped" }
      checkEquals(1, server.computeOnServer<Int, RuntimeException> { server ->
        server.overworld().allEntities.count { it is ItemEntity && it.item.`is`(ModItems.NEURAL_INTERFACE) }
      }, "dropped neural interfaces")
    }

    // endregion

    // region Keyboard

    private fun keyboardAndScreens() {
      input.pressKey(InputConstants.KEY_G)
      checkEquals("key 71 false|key_up 71", events(), "key while walking")

      input.holdKey(InputConstants.KEY_G)
      onClient { it.keyboardHandler.keyPress(it.window.handle(), InputConstants.REPEAT, KeyEvent(InputConstants.KEY_G, 'g'.code, 0, true)) }
      input.releaseKey(InputConstants.KEY_G)
      checkEquals("key 71 false|key 71 true|key_up 71", events(), "holding a key")
      input.typeChars("g\u00e9\u20ac")
      checkEquals("char g|char \u00e9", events(), "characters which computers can't display")

      input.holdKeyFor(InputConstants.KEY_LSHIFT, 3)
      checkEquals("key 340 false|key_up 340", events(), "sneaking")

      // The key which opens the chat is sent, everything typed in it is not
      input.pressKey(InputConstants.KEY_T)
      waitForScreen(ChatScreen::class.java)
      input.pressKey(InputConstants.KEY_H)
      input.typeChars("hello")
      context.waitTicks(3)
      input.pressKey(InputConstants.KEY_ESCAPE)
      context.waitTicks(3)
      checkEquals("key 84 false|key_up 84", events(), "keys while using the chat")

      // We don't know when keys are released while a screen is open, so all of them are when it opens
      input.holdKey(InputConstants.KEY_W)
      context.waitTicks(3)
      input.pressKey(InputConstants.KEY_E)
      context.waitTicks(3)
      input.releaseKey(InputConstants.KEY_W)
      context.waitTicks(3)
      input.pressKey(InputConstants.KEY_ESCAPE)
      context.waitTicks(3)
      checkEquals("key 87 false|key 69 false|key_up 69|key_up 87", events(), "keys while using the inventory")

      input.holdKey(InputConstants.KEY_F3)
      input.pressKey(InputConstants.KEY_B)
      input.releaseKey(InputConstants.KEY_F3)
      checkEquals("key 292 false|key 66 false|key_up 66|key_up 292", events(), "debug keys")
      input.holdKey(InputConstants.KEY_F3)
      input.pressKey(InputConstants.KEY_B)
      input.releaseKey(InputConstants.KEY_F3)
      events()

      // Remove the module while holding a key
      input.holdKey(InputConstants.KEY_G)
      context.waitTicks(2)
      neuralInventory { it.setItem(PERIPHERAL_SIZE, ItemStack.EMPTY) }
      context.waitTicks(5)
      input.releaseKey(InputConstants.KEY_G)
      input.pressKey(InputConstants.KEY_H)
      checkEquals("key 71 false|peripheral_detach back", events(), "keys after removing the module")
      neuralInventory { it.setItem(PERIPHERAL_SIZE, ItemStack(ModItems.KEYBOARD_MODULE)) }
      context.waitTicks(5)
      input.pressKey(InputConstants.KEY_J)
      checkEquals("peripheral back|key 74 false|key_up 74", events(), "keys after returning the module")

      onComputer { it.reboot() }
      state.values.remove("ready")
      waitForStart()
      input.pressKey(InputConstants.KEY_G)
      checkEquals("key 71 false|key_up 71", events(), "key after rebooting")
    }

    private fun keyboardOnComputers() {
      val block = ModRegistry.Blocks.COMPUTER_ADVANCED.get()
      val script = server.computeOnServer<ScriptState, RuntimeException> { server ->
        val id = installScript(server, script("typing"))
        val pos = BlockPos(0, -59, 6)
        server.overworld().setBlockAndUpdate(pos, block.defaultBlockState())
        val computer = server.overworld().getBlockEntity(pos) as AbstractComputerBlockEntity
        computer.computerID = id
        computer.createServerComputer().turnOn()
        TestApi.states[id]!!
      }
      command("gamemode survival @a", "item replace entity @a hotbar.0 with plethora:module_keyboard")
      input.pressKey(InputConstants.KEY_1)

      fun type(what: String) {
        input.pressMouse(InputConstants.MOUSE_BUTTON_RIGHT)
        waitForScreen(KeyboardComputerScreen::class.java)
        input.pressKey(InputConstants.KEY_G)
        input.typeChar('g'.code)
        context.waitTicks(5)
        checkEquals("key 71|key_up 71|char g", script.values["typed"], what)
        screenshot("keyboard_${what.replace(' ', '_')}")
        input.pressKey(InputConstants.KEY_ESCAPE)
        context.waitTicks(3)
        check(onClient { it.gui.screen() == null }) { "Keyboard was not closed" }
      }

      command("tp @a 0.5 -60 0.5 0 0")
      type("from nearby")
      command("tp @a 0.5 -60 3.5 0 0")
      input.holdShift()
      context.waitTicks(3)
      input.pressMouse(InputConstants.MOUSE_BUTTON_RIGHT)
      waitForScreen(KeyboardComputerScreen::class.java)
      input.releaseShift()
      input.pressKey(InputConstants.KEY_ESCAPE)
      context.waitTicks(3)
      command("tp @a 0.5 -60 -20.5 0 0")
      type("from far away")
      command("item replace entity @a weapon.offhand with plethora:module_keyboard", "item replace entity @a hotbar.0 with minecraft:air")
      type("with the offhand")

      // Out of range
      command("tp @a 0.5 -60 -30.5 0 0")
      input.pressMouse(InputConstants.MOUSE_BUTTON_RIGHT)
      context.waitTicks(5)
      check(onClient { it.gui.screen() == null }) { "Keyboard works from too far away" }

      // Walking away and breaking the computer
      command("tp @a 0.5 -60 -20.5 0 0")
      input.pressMouse(InputConstants.MOUSE_BUTTON_RIGHT)
      waitForScreen(KeyboardComputerScreen::class.java)
      command("tp @a 0.5 -60 -60.5 0 0")
      context.waitTicks(5)
      check(onClient { it.gui.screen() == null }) { "Keyboard is still open after walking away" }
      command("tp @a 0.5 -60 -20.5 0 0")
      input.pressMouse(InputConstants.MOUSE_BUTTON_RIGHT)
      waitForScreen(KeyboardComputerScreen::class.java)
      command("setblock 0 -59 6 minecraft:air")
      context.waitTicks(5)
      check(onClient { it.gui.screen() == null }) { "Keyboard is still open after breaking the computer" }
      input.pressMouse(InputConstants.MOUSE_BUTTON_RIGHT)
      context.waitTicks(5)
      check(onClient { it.gui.screen() == null }) { "Keyboard was opened without a computer" }
    }

    // endregion

    // region Items

    private val items = BuiltInRegistries.ITEM.filter { BuiltInRegistries.ITEM.getKey(it).namespace == "plethora" }

    private fun creativeInventory() {
      input.pressKey(InputConstants.KEY_E)
      waitForScreen(CreativeModeInventoryScreen::class.java)
      onClient { mc ->
        val tab = CreativeModeTabs.allTabs().first { BuiltInRegistries.CREATIVE_MODE_TAB.getKey(it)!!.namespace == "plethora" }
        val screen = mc.gui.screen() as FabricCreativeModeInventoryScreen
        screen.switchToPage(screen.getPage(tab))
        screen.selectedTab = tab
        checkEquals(items.toSet(), tab.displayItems.map { it.item }.toSet(), "items in the creative inventory")
      }
      screenshot("creative")
    }

    private fun tooltip(mc: Minecraft, stack: ItemStack) =
      stack.getTooltipLines(Item.TooltipContext.of(mc.level), mc.player, TooltipFlag.ADVANCED).map { it.string }

    private fun tooltips() {
      onClient { mc ->
        for (item in items) {
          val lines = tooltip(mc, ItemStack(item))
          check(lines.none { "plethora." in it }) { "Tooltip without a translation: $lines" }
        }
      }
    }

    // endregion
  }

  private companion object {
    val LEFT = field("leftPos")
    val TOP = field("topPos")
    val HOVERED: Method = AbstractContainerScreen::class.java.getDeclaredMethod("getHoveredSlot").apply { isAccessible = true }

    fun field(name: String) = AbstractContainerScreen::class.java.getDeclaredField(name).apply { isAccessible = true }
  }
}
