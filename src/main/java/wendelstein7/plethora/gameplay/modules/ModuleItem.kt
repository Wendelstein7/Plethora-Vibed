package wendelstein7.plethora.gameplay.modules

import net.minecraft.world.item.ItemStack
import wendelstein7.plethora.api.method.IContextBuilder
import wendelstein7.plethora.api.module.IModuleAccess
import wendelstein7.plethora.api.module.IModuleHandler
import wendelstein7.plethora.gameplay.BaseItem
import wendelstein7.plethora.integration.EntityIdentifier.Player

abstract class ModuleItem(
  itemName: String,
  settings: Properties
) : BaseItem(itemName, settings), IModuleHandler {
  // TODO: isBlacklisted
  override fun getAdditionalContext(stack: ItemStack, access: IModuleAccess, builder: IContextBuilder) {
    val moduleKey = module.toString()

    // Only add the player's profile, and not the player itself. All calls would otherwise fail while they are offline,
    // including those to other modules.
    val profile = ModuleContextHelpers.getProfile(stack)
    if (profile != null) builder.addContext(moduleKey, Player(profile))
  }
}
