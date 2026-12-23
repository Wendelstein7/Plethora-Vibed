package io.sc3.plethora.gameplay.data.recipes

import com.google.gson.JsonObject
import dan200.computercraft.shared.computer.items.IComputerItem
import dan200.computercraft.shared.computer.recipe.ComputerConvertRecipe
import dan200.computercraft.shared.pocket.items.PocketComputerItem
import dan200.computercraft.shared.recipe.ShapedRecipeSpec
import io.sc3.plethora.gameplay.neural.NeuralComputerHandler
import io.sc3.plethora.gameplay.neural.NeuralHelpers
import io.sc3.plethora.gameplay.neural.NeuralInterfaceInventory
import net.minecraft.world.ContainerHelper
import net.minecraft.world.item.ItemStack
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation

class NeuralInterfaceRecipe(
  id: ResourceLocation,
  recipe: ShapedRecipeSpec
) : ComputerConvertRecipe(id, recipe) {
  private val output = recipe.result.item

  override fun convert(item: IComputerItem, old: ItemStack): ItemStack {
    val result = ItemStack(output)
    val id = item.getComputerID(old)
    val label = item.getLabel(old)

    // Copy across key properties
    val nbt = result.orCreateTag
    if (!label.isNullOrEmpty()) result.setHoverName(Component.nullToEmpty(label))
    if (id >= 0) nbt.putInt(NeuralComputerHandler.COMPUTER_ID, id)

    // Forge/1.12.2 Plethora does not check if the source pocket computer has an upgrade, but I feel like it would kinda
    // suck to lose your pocket's ender modem when upgrading it to a neural interface, so let's grab that too.
    val upgrade = PocketComputerItem.getUpgrade(old)
    if (upgrade != null) {
      // Check if the neural will actually accept the item before trying to add it. Add to the BACK slot (2)
      val upgradeStack = upgrade.craftingItem
      if (NeuralHelpers.isItemValid(NeuralHelpers.BACK, upgradeStack)) {
        val neuralInv = NeuralInterfaceInventory(result)
        neuralInv.setItem(NeuralHelpers.BACK, upgradeStack)

        // Write the new inventory to our output's NBT
        ContainerHelper.saveAllItems(nbt, neuralInv.ownStacks)
      }
    }

    return result
  }

  override fun getSerializer() = Serializer

  object Serializer : RecipeSerializer<NeuralInterfaceRecipe> {
    private fun make(id: ResourceLocation, spec: ShapedRecipeSpec) = NeuralInterfaceRecipe(id, spec)
    override fun fromJson(id: ResourceLocation, json: JsonObject) = make(id, ShapedRecipeSpec.fromJson(json))
    override fun fromNetwork(id: ResourceLocation, buf: FriendlyByteBuf) = make(id, ShapedRecipeSpec.fromNetwork(buf))
    override fun toNetwork(buf: FriendlyByteBuf, recipe: NeuralInterfaceRecipe) = recipe.toSpec().toNetwork(buf)
  }
}
