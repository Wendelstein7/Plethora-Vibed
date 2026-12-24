package wendelstein7.plethora.integration.computercraft.meta.item

import dan200.computercraft.shared.ModRegistry
import dan200.computercraft.shared.util.DataComponentUtil
import dan200.computercraft.shared.util.NonNegativeId
import wendelstein7.plethora.api.meta.BasicMetaProvider
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import net.minecraft.world.item.ItemStack

class ComputerItemMeta : BasicMetaProvider<ItemStack>(
  description = "Provides the ID, label and family of computers, turtles, pocket computers and neural interfaces."
) {
  override fun getMeta(target: ItemStack): Map<String, *> {
    val item = target.item
    val id = NonNegativeId.getId(target.get(ModRegistry.DataComponents.COMPUTER_ID.get()))

    val family = when (item) {
      ModRegistry.Items.COMPUTER_NORMAL.get(), ModRegistry.Items.TURTLE_NORMAL.get(), ModRegistry.Items.POCKET_COMPUTER_NORMAL.get() -> "normal"
      ModRegistry.Items.COMPUTER_ADVANCED.get(), ModRegistry.Items.TURTLE_ADVANCED.get(), ModRegistry.Items.POCKET_COMPUTER_ADVANCED.get(), ModItems.NEURAL_INTERFACE -> "advanced"
      ModRegistry.Items.COMPUTER_COMMAND.get() -> "command"
      // Not a computer
      else -> if (id >= 0) "unknown" else return emptyMap<String, Any>()
    }

    val data: MutableMap<String, Any?> = HashMap(3)
    if (id >= 0) data["id"] = id

    val label = DataComponentUtil.getCustomName(target)
    if (!label.isNullOrEmpty()) data["label"] = label

    data["family"] = family

    return mapOf("computer" to data)
  }
}
