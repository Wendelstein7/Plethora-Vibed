package wendelstein7.plethora.gameplay.data.recipes

import dan200.computercraft.shared.ModRegistry.DataComponents.COMPUTER_ID
import dan200.computercraft.shared.ModRegistry.DataComponents.STORAGE_CAPACITY
import dan200.computercraft.shared.pocket.core.PocketSide
import dan200.computercraft.shared.pocket.items.PocketComputerItem
import dan200.computercraft.shared.recipe.CustomShapedRecipe
import dan200.computercraft.shared.recipe.ShapedRecipeSpec
import wendelstein7.plethora.gameplay.neural.NeuralHelpers
import wendelstein7.plethora.gameplay.registry.ModDataComponents.NEURAL_INVENTORY
import wendelstein7.plethora.gameplay.registry.ModDataComponents.NEURAL_UPGRADE_DATA
import wendelstein7.plethora.util.ServerRegistries
import net.minecraft.core.NonNullList
import net.minecraft.core.component.DataComponentPatch
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.component.DataComponents.CUSTOM_NAME
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.ItemContainerContents
import net.minecraft.world.item.crafting.CraftingInput
import net.minecraft.world.item.crafting.RecipeSerializer

/** Converts a pocket computer to a neural interface, preserving its ID, label and upgrades. */
class NeuralInterfaceRecipe(recipe: ShapedRecipeSpec) : CustomShapedRecipe(recipe) {
  override fun assemble(input: CraftingInput): ItemStack {
    val result = super.assemble(input)
    val old = input.items().firstOrNull { it.item is PocketComputerItem } ?: return result

    // Copy across key properties
    copy(COMPUTER_ID.get(), old, result)
    copy(STORAGE_CAPACITY.get(), old, result)
    copy(CUSTOM_NAME, old, result)

    // Forge/1.12.2 Plethora does not check if the source pocket computer has an upgrade, but I feel like it would kinda
    // suck to lose your pocket's ender modem when upgrading it to a neural interface, so let's grab that too.
    val inventory = NonNullList.withSize(NeuralHelpers.INV_SIZE, ItemStack.EMPTY)
    val data = mutableMapOf<Int, DataComponentPatch>()
    addUpgrade(inventory, data, NeuralHelpers.BACK, old, PocketSide.BACK)
    addUpgrade(inventory, data, TOP, old, PocketSide.TOP)
    if (inventory.any { !it.isEmpty }) result.set(NEURAL_INVENTORY, ItemContainerContents.fromItems(inventory))
    if (data.isNotEmpty()) result.set(NEURAL_UPGRADE_DATA, data)

    return result
  }

  /** Neural interfaces don't have a place for every upgrade, so give the remaining ones back. */
  override fun getRemainingItems(input: CraftingInput): NonNullList<ItemStack> {
    val remaining = super.getRemainingItems(input)
    val index = input.items().indexOfFirst { it.item is PocketComputerItem }
    if (index < 0) return remaining

    // There is only one of each side, so these are at most two items. The other one goes to any other free place.
    val inventory = NonNullList.withSize(NeuralHelpers.INV_SIZE, ItemStack.EMPTY)
    val data = mutableMapOf<Int, DataComponentPatch>()
    val old = input.getItem(index)
    val rejected = listOfNotNull(
      addUpgrade(inventory, data, NeuralHelpers.BACK, old, PocketSide.BACK),
      addUpgrade(inventory, data, TOP, old, PocketSide.TOP)
    )
    val free = listOf(index) + (remaining.indices - index)
    for ((stack, slot) in rejected.zip(free.filter { remaining[it].isEmpty })) remaining[slot] = stack
    return remaining
  }

  /** Move an upgrade of a pocket computer to a neural interface. If this is not possible, return its item instead. */
  private fun addUpgrade(
    inventory: NonNullList<ItemStack>, data: MutableMap<Int, DataComponentPatch>, slot: Int, pocket: ItemStack, side: PocketSide
  ): ItemStack? {
    val upgrade = PocketComputerItem.getUpgradeWithData(pocket, side) ?: return null
    val stack = upgrade.item.create()
    // Check if the neural will actually accept the item before trying to add it.
    if (NeuralHelpers.isItemValid(ServerRegistries.get(), slot, stack)) {
      inventory[slot] = stack
      if (!upgrade.data.isEmpty) data[slot] = upgrade.data
      return null
    }

    // Some upgrades are modules instead, which have their own slots.
    val module = (NeuralHelpers.PERIPHERAL_SIZE until NeuralHelpers.INV_SIZE).firstOrNull { inventory[it].isEmpty }
    if (module == null || !NeuralHelpers.isItemValid(ServerRegistries.get(), module, stack)) return stack
    inventory[module] = stack
    return null
  }

  private fun <T : Any> copy(type: DataComponentType<T>, from: ItemStack, to: ItemStack) {
    from.get(type)?.let { to.set(type, it) }
  }

  override fun getSerializer0() = SERIALIZER

  companion object {
    /** The slot for the peripheral on the top of the neural interface. */
    private const val TOP = 1

    val SERIALIZER: RecipeSerializer<NeuralInterfaceRecipe> = RecipeSerializer(
      ShapedRecipeSpec.CODEC.xmap(::NeuralInterfaceRecipe, NeuralInterfaceRecipe::toSpec),
      ShapedRecipeSpec.STREAM_CODEC.map(::NeuralInterfaceRecipe, NeuralInterfaceRecipe::toSpec)
    )
  }
}
