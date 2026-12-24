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

  private fun addUpgrade(
    inventory: NonNullList<ItemStack>, data: MutableMap<Int, DataComponentPatch>, slot: Int, pocket: ItemStack, side: PocketSide
  ) {
    val upgrade = PocketComputerItem.getUpgradeWithData(pocket, side) ?: return
    val stack = upgrade.item.create()
    // Check if the neural will actually accept the item before trying to add it.
    if (!NeuralHelpers.isItemValid(ServerRegistries.get(), slot, stack)) return
    inventory[slot] = stack
    if (!upgrade.data.isEmpty) data[slot] = upgrade.data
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
