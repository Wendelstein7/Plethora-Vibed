package wendelstein7.plethora.test.docs

import dan200.computercraft.api.peripheral.IDynamicPeripheral
import dan200.computercraft.impl.PocketUpgrades
import dan200.computercraft.shared.ModRegistry
import dan200.computercraft.shared.util.NonNegativeId
import wendelstein7.plethora.api.module.ModuleHandlers
import wendelstein7.plethora.gameplay.manipulator.ManipulatorPeripheral
import wendelstein7.plethora.gameplay.modules.BoundPlayer
import wendelstein7.plethora.gameplay.modules.ModuleItem
import wendelstein7.plethora.gameplay.modules.keyboard.KeyPressEvent
import wendelstein7.plethora.gameplay.modules.keyboard.ServerKeyListener
import wendelstein7.plethora.gameplay.registry.ModDataComponents
import wendelstein7.plethora.gameplay.registry.Registration.ModBlocks
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import wendelstein7.plethora.test.ScriptState
import wendelstein7.plethora.test.TestApi
import wendelstein7.plethora.test.installScript
import wendelstein7.plethora.test.onSignal
import wendelstein7.plethora.test.placeManipulator
import wendelstein7.plethora.test.placeTurtle
import wendelstein7.plethora.test.wear
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.phys.Vec3

/** Somewhere a module can be used, and how it gets there. */
enum class Place(val title: String, val slot: String) {
  MANIPULATOR("[Manipulator](../items/manipulator-mark-1.md)", "Any slot"),
  NEURAL_INTERFACE("[Neural interface](../items/neural-interface.md)", "Any of the five module slots"),
  TURTLE("Turtle", "Left or right upgrade"),
  POCKET("Pocket computer", "Back or top upgrade"),
}

/** What a module does in a place. */
class ModuleUse(val fits: Boolean, val methods: Set<String>, val events: Boolean)

/** Finds out what each module can do, by putting it everywhere and asking a computer. */
class ItemFacts(private val helper: GameTestHelper) {
  private val scripts = mutableListOf<ScriptState>()
  private val uses = mutableMapOf<Pair<Place, Item>, () -> ModuleUse>()
  private val players = mutableListOf<ServerPlayer>()

  init {
    val owner = helper.makeMockServerPlayerInLevel().also(players::add)
    for ((i, module) in MODULES.withIndex()) {
      val stack = ItemStack(module)
      if (module === ModItems.INTROSPECTION_MODULE) stack.set(ModDataComponents.BOUND_PLAYER, BoundPlayer.of(owner.gameProfile))
      val manipulator = helper.placeManipulator(BlockPos(i, 1, 0), ModBlocks.MANIPULATOR_MARK_1, listOf(stack))
      // There is nothing to give events to, as only players press keys
      uses[Place.MANIPULATOR to module] = {
        ModuleUse(true, (ManipulatorPeripheral.getPeripheral(manipulator, null) as IDynamicPeripheral?)?.methodNames?.toSet().orEmpty(), false)
      }

      val worn = helper.wear("$ASK ask('back')\n$LISTEN", 5 to ItemStack(module))
      use(Place.NEURAL_INTERFACE, module, worn.second, worn.first.player)

      use(Place.TURTLE, module, helper.placeTurtle(BlockPos(i, 1, 2), "test.put('fits', turtle.equipLeft())\n$ASK ask('left')") {
        it.setItem(0, ItemStack(module))
      }, null)

      pocket(module)
    }
  }

  private fun use(place: Place, module: Item, script: ScriptState, player: ServerPlayer?) {
    scripts += script
    if (player != null) {
      players += player
      helper.onSignal(script, "listening") { ServerKeyListener.process(player, listOf(KeyPressEvent(71, false)), listOf(), listOf()) }
    }
    uses[place to module] = {
      if (script.values["fits"] == false) {
        ModuleUse(false, emptySet(), false)
      } else {
        val methods = (script.values["methods"] as Map<*, *>).values.map { it.toString() }.toSet()
        ModuleUse(true, methods, script.values["key"] == true)
      }
    }
  }

  /** Put a module on the back of a pocket computer. We check that the top is no different. */
  private fun pocket(module: Item) {
    val player = helper.makeMockServerPlayerInLevel()
    player.setPos(helper.absoluteVec(Vec3(3.5, 1.0, 5.5)))

    val id = helper.installScript(
      """
      test.put('fits', pocket.equipBack())
      $ASK
      ask('back')
      if peripheral.getType('top') then
        assert(table.concat(names('top'), ' ') == table.concat(names('back'), ' '), 'top and back are different')
        test.put('top', true)
      end
      $LISTEN
      """
    )
    val pocket = ItemStack(ModRegistry.Items.POCKET_COMPUTER_ADVANCED.get())
    pocket.set(ModRegistry.DataComponents.COMPUTER_ID.get(), NonNegativeId.Computer(id))
    pocket.set(ModRegistry.DataComponents.ON.get(), true)
    PocketUpgrades.instance().get(helper.level.registryAccess(), ItemStack(module))
      ?.let { pocket.set(ModRegistry.DataComponents.TOP_POCKET_UPGRADE.get(), it) }
    player.inventory.selectedSlot = 0
    player.inventory.setItem(0, pocket)
    player.inventory.setItem(1, ItemStack(module))

    val script = TestApi.states[id]!!
    helper.onEachTick {
      if (!script.finished) player.inventory.getItem(0).inventoryTick(helper.level, player, EquipmentSlot.MAINHAND)
    }
    use(Place.POCKET, module, script, player)
  }

  /** The scripts which have to finish before using [get]. */
  fun scripts() = scripts.toTypedArray()

  fun get(place: Place, module: Item): ModuleUse = uses.getValue(place to module)()

  fun cleanup() = players.forEach { helper.level.server.playerList.remove(it) }

  companion object {
    /** Our own modules, and then those which are items of Minecraft. */
    val MODULES: List<Item> = BuiltInRegistries.ITEM.filterIsInstance<ModuleItem>() + ModuleHandlers.getRegisteredItems()

    private const val ASK = """
      local function names(side)
        local out = peripheral.getMethods(side) or {}
        table.sort(out)
        return out
      end
      local function ask(side) test.put('methods', names(side)) end
    """

    /** Find out if keys are passed on, which the test presses once we are listening. */
    private const val LISTEN = """
      os.startTimer(2)
      test.put('listening', true)
      local event
      repeat event = os.pullEvent() until event == 'key' or event == 'timer'
      test.put('key', event == 'key')
    """
  }
}
