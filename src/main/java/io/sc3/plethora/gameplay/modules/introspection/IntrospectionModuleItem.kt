package io.sc3.plethora.gameplay.modules.introspection

import io.sc3.plethora.gameplay.modules.BindableModuleItem
import io.sc3.plethora.gameplay.registry.PlethoraModules.INTROSPECTION_M
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.inventory.ChestMenu
import net.minecraft.world.SimpleMenuProvider
import net.minecraft.stats.Stats
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Component.translatable
import net.minecraft.world.InteractionHand
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.level.Level

class IntrospectionModuleItem(settings: Properties) : BindableModuleItem("introspection", settings) {
  override fun getModule(): ResourceLocation = INTROSPECTION_M

  override fun onBindableModuleUse(world: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
    // Allow the player to open their ender chest by using the introspection module
    val inv = player.enderChestInventory
    if (inv != null) {
      player.openMenu(SimpleMenuProvider({ syncId, playerInv, _ ->
        ChestMenu.threeRows(syncId, playerInv, inv)
      }, CONTAINER_TEXT))
      player.awardStat(Stats.OPEN_ENDERCHEST)
    }

    return InteractionResultHolder.success(player.getItemInHand(hand))
  }

  companion object {
    val CONTAINER_TEXT: Component = translatable("container.enderchest")
  }
}
