package wendelstein7.plethora.test

import dan200.computercraft.shared.ModRegistry
import dan200.computercraft.shared.util.NonNegativeId
import dan200.computercraft.impl.PocketUpgrades
import wendelstein7.plethora.Plethora.config
import wendelstein7.plethora.gameplay.modules.LevelableModuleItem
import wendelstein7.plethora.gameplay.neural.NeuralInterfaceInventory
import wendelstein7.plethora.gameplay.neural.NeuralInterfaceItem
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import net.fabricmc.fabric.api.gametest.v1.GameTest
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.Registries
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.network.chat.Component
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.item.alchemy.Potions
import net.minecraft.world.item.crafting.CraftingInput
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.item.enchantment.Enchantments

class RecipeTests {
  private fun GameTestHelper.craft(vararg items: Any?): ItemStack {
    val stacks = items.map {
      when (it) {
        null -> ItemStack.EMPTY
        is Item -> ItemStack(it)
        else -> it as ItemStack
      }
    }
    val input = CraftingInput.of(3, 3, stacks + List(9 - stacks.size) { ItemStack.EMPTY })
    return level.server.recipeManager.getRecipeFor(RecipeType.CRAFTING, input, level)
      .map { it.value().assemble(input) }.orElse(ItemStack.EMPTY)
  }

  private fun GameTestHelper.checkCraft(expected: Item, vararg items: Any?) =
    checkEquals(expected, craft(*items).item, "Crafting result")

  private val iron = Items.IRON_INGOT
  private val gold = Items.GOLD_INGOT
  private val redstone = Items.REDSTONE

  @GameTest
  fun basicRecipes(helper: GameTestHelper) = with(helper) {
    val cable = ModRegistry.Items.CABLE.get()
    val glass = Items.GLASS
    checkCraft(ModItems.MANIPULATOR_MARK_1, glass, gold, glass, redstone, cable, redstone, iron, iron, iron)
    checkCraft(ModItems.MANIPULATOR_MARK_2, gold, gold, gold, redstone, ModItems.MANIPULATOR_MARK_1, redstone, iron, iron, iron)
    checkCraft(ModItems.NEURAL_CONNECTOR, null, null, redstone, iron, iron, redstone, iron, Items.ENDER_PEARL, iron)
    checkCraft(ModItems.REDSTONE_INTEGRATOR, Items.STONE, redstone, Items.STONE, redstone, cable, redstone, Items.STONE, redstone, Items.STONE)
    checkCraft(ModItems.SCANNER_MODULE, Items.ENDER_EYE, Items.DIRT, Items.ENDER_EYE, iron, Items.OBSERVER, iron, iron, iron, iron)
    checkCraft(ModItems.SENSOR_MODULE, Items.ENDER_EYE, Items.ROTTEN_FLESH, Items.ENDER_EYE, iron, Items.OBSERVER, iron, iron, iron, iron)
    succeed()
  }

  @GameTest
  fun laserRequiresFlame(helper: GameTestHelper) = with(helper) {
    fun craftWith(book: ItemStack) =
      craft(iron, iron, iron, Items.GLASS, Items.DIAMOND, book, null, null, iron)

    val enchantments = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
    fun book(enchantment: net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment>) =
      net.minecraft.world.item.enchantment.EnchantmentHelper.createBook(
        net.minecraft.world.item.enchantment.EnchantmentInstance(enchantments.getOrThrow(enchantment), 1)
      )

    checkEquals(ModItems.LASER_MODULE, craftWith(book(Enchantments.FLAME)).item, "Crafting with Flame")
    checkEquals(ModItems.LASER_MODULE, craftWith(book(Enchantments.FIRE_ASPECT)).item, "Crafting with Fire Aspect")
    val sword = ItemStack(Items.IRON_SWORD).also { it.enchant(enchantments.getOrThrow(Enchantments.FIRE_ASPECT), 2) }
    checkEquals(ModItems.LASER_MODULE, craftWith(sword).item, "Crafting with a sword")
    check(craftWith(book(Enchantments.SHARPNESS)).isEmpty, "Crafting with Sharpness should not work")
    check(craftWith(ItemStack(Items.ENCHANTED_BOOK)).isEmpty, "Crafting with an empty book should not work")
    succeed()
  }

  @GameTest
  fun kineticRequiresLeaping(helper: GameTestHelper) = with(helper) {
    fun craftWith(potion: ItemStack) = craft(
      redstone, gold, redstone, Items.PISTON, potion, Items.PISTON, redstone, gold, redstone
    )

    for (item in listOf(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION)) {
      for (potion in listOf(Potions.LEAPING, Potions.LONG_LEAPING, Potions.STRONG_LEAPING)) {
        val stack = PotionContents.createItemStack(item, potion)
        checkEquals(ModItems.KINETIC_MODULE, craftWith(stack).item, "Crafting with $potion")
      }
    }
    check(craftWith(PotionContents.createItemStack(Items.POTION, Potions.SWIFTNESS)).isEmpty, "Swiftness should not work")
    succeed()
  }

  @GameTest
  fun moduleUpgrade(helper: GameTestHelper) = with(helper) {
    for (module in listOf(ModItems.SCANNER_MODULE, ModItems.SENSOR_MODULE)) {
      var stack = ItemStack(module)
      var level = 0
      while (true) {
        val next = craft(Items.NETHER_STAR, stack, Items.NETHERITE_INGOT)
        if (next.isEmpty) break
        level++
        check(level < 100, "Module can be upgraded forever")
        checkEquals(module, next.item, "Crafting result")
        checkEquals(level, LevelableModuleItem.getLevel(next), "Level")
        check(
          LevelableModuleItem.getEffectiveRange(next) > LevelableModuleItem.getEffectiveRange(stack),
          "Range should increase"
        )
        stack = next
      }
      check(level > 0, "$module cannot be upgraded")
    }
    succeed()
  }

  @GameTest
  fun neuralInterfaceKeepsPocket(helper: GameTestHelper) = with(helper) {
    val registries = level.registryAccess()
    val pocket = ItemStack(ModRegistry.Items.POCKET_COMPUTER_ADVANCED.get())
    pocket.set(ModRegistry.DataComponents.COMPUTER_ID.get(), NonNegativeId.Computer(4321))
    pocket.set(DataComponents.CUSTOM_NAME, Component.literal("My computer"))
    val modem = ItemStack(ModRegistry.Items.WIRELESS_MODEM_ADVANCED.get())
    pocket.set(ModRegistry.DataComponents.BACK_POCKET_UPGRADE.get(), PocketUpgrades.instance().get(registries, modem)!!)

    val result = craft(
      null, null, gold, iron, pocket, redstone, null, gold, ModRegistry.Items.WIRED_MODEM.get()
    )
    checkEquals(ModItems.NEURAL_INTERFACE, result.item, "Crafting result")
    checkEquals(4321, NeuralInterfaceItem.getComputerID(result), "Computer ID")
    checkEquals("My computer", result.hoverName.string, "Label")

    val inventory = NeuralInterfaceInventory(result, registries)
    checkEquals(modem.item, inventory.getItem(2).item, "Upgrade")
    succeed()
  }

  /** Upgrades which are modules get a place for those, and those which don't fit at all are given back. */
  @GameTest
  fun neuralInterfaceKeepsUpgrades(helper: GameTestHelper) = with(helper) {
    val registries = level.registryAccess()
    fun craftWith(vararg upgrades: ItemStack): Pair<ItemStack, List<ItemStack>> {
      val pocket = ItemStack(ModRegistry.Items.POCKET_COMPUTER_ADVANCED.get())
      val sides = listOf(ModRegistry.DataComponents.BACK_POCKET_UPGRADE.get(), ModRegistry.DataComponents.TOP_POCKET_UPGRADE.get())
      for ((side, upgrade) in sides.zip(upgrades)) pocket.set(side, PocketUpgrades.instance().get(registries, upgrade)!!)
      val input = CraftingInput.of(3, 3, listOf(
        ItemStack.EMPTY, ItemStack.EMPTY, ItemStack(gold), ItemStack(iron), pocket, ItemStack(redstone),
        ItemStack.EMPTY, ItemStack(gold), ItemStack(ModRegistry.Items.WIRED_MODEM.get())
      ))
      val recipe = level.server.recipeManager.getRecipeFor(RecipeType.CRAFTING, input, level).get().value()
      return Pair(recipe.assemble(input), recipe.getRemainingItems(input).filter { !it.isEmpty })
    }

    val scanner = ItemStack(ModItems.SCANNER_MODULE)
    val modem = ItemStack(ModRegistry.Items.WIRELESS_MODEM_ADVANCED.get())
    val (result, remaining) = craftWith(scanner, modem)
    val items = NeuralInterfaceInventory(result, registries).let { inv -> (0 until inv.containerSize).map(inv::getItem) }
    check(items.drop(5).any { ItemStack.matches(it, scanner) }, "Module is not in the neural interface: $items")
    check(items.take(5).any { ItemStack.matches(it, modem) }, "Modem is not in the neural interface: $items")
    checkEquals(emptyList<ItemStack>(), remaining, "Remaining items")

    val clock = ItemStack(Items.CLOCK)
    val (other, notUsed) = craftWith(clock)
    val used = NeuralInterfaceInventory(other, registries).let { inv -> (0 until inv.containerSize).map(inv::getItem) }
    checkEquals(1, (used + notUsed).filter { it.`is`(Items.CLOCK) }.sumOf { it.count }, "Clocks")

    // Anything stored in the item is kept as well, both if it fits and if it doesn't
    val speaker = ItemStack(ModRegistry.Items.SPEAKER.get()).also { it.set(DataComponents.CUSTOM_NAME, Component.literal("My speaker")) }
    val kept = NeuralInterfaceInventory(craftWith(speaker).first, registries).let { inv -> (0 until inv.containerSize).map(inv::getItem) }
    check(kept.any { ItemStack.matches(it, speaker) }, "Speaker lost its name: $kept")
    val allowed = config.neuralInterface.peripheralItemIds
    try {
      config.neuralInterface.peripheralItemIds = (allowed - "computercraft:speaker").toMutableSet()
      val returned = craftWith(speaker).second
      check(returned.any { ItemStack.matches(it, speaker) }, "Returned speaker lost its name: $returned")
    } finally {
      config.neuralInterface.peripheralItemIds = allowed
    }
    succeed()
  }
}
