package io.sc3.plethora.gameplay.modules

import net.minecraft.world.item.ItemStack
import io.sc3.plethora.api.method.IContextBuilder
import io.sc3.plethora.api.module.IModuleAccess
import io.sc3.plethora.api.module.IModuleHandler
import io.sc3.plethora.api.reference.Reference
import io.sc3.plethora.gameplay.BaseItem
import io.sc3.plethora.integration.EntityIdentifier.Player

abstract class ModuleItem(
  itemName: String,
  settings: Properties
) : BaseItem(itemName, settings), IModuleHandler {
  // TODO: isBlacklisted
  override fun getAdditionalContext(stack: ItemStack, access: IModuleAccess, builder: IContextBuilder) {
    val moduleKey = module.toString()

    val server = access.server
    val entity = ModuleContextHelpers.getEntity(server, stack)
    if (entity != null) builder.addContext(moduleKey, entity, Reference.entity(entity))

    val profile = ModuleContextHelpers.getProfile(stack)
    if (profile != null) builder.addContext(moduleKey, Player(profile))
  }
}
