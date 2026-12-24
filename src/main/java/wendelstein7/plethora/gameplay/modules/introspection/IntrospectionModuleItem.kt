package wendelstein7.plethora.gameplay.modules.introspection

import wendelstein7.plethora.gameplay.modules.BindableModuleItem
import wendelstein7.plethora.gameplay.registry.PlethoraModules.INTROSPECTION_M
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.ChestMenu
import net.minecraft.world.SimpleMenuProvider
import net.minecraft.stats.Stats
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Component.translatable
import net.minecraft.world.InteractionHand
import net.minecraft.resources.Identifier
import net.minecraft.world.InteractionResult
import net.minecraft.world.level.Level

class IntrospectionModuleItem(settings: Properties) : BindableModuleItem("introspection", settings) {
  override fun getModule(): Identifier = INTROSPECTION_M

  override fun onBindableModuleUse(world: Level, player: Player, hand: InteractionHand): InteractionResult {
    // Allow the player to open their ender chest by using the introspection module
    val inv = player.enderChestInventory
    player.openMenu(SimpleMenuProvider({ syncId, playerInv, _ ->
      ChestMenu.threeRows(syncId, playerInv, inv)
    }, CONTAINER_TEXT))
    player.awardStat(Stats.OPEN_ENDERCHEST)

    return InteractionResult.SUCCESS
  }

  companion object {
    val CONTAINER_TEXT: Component = translatable("container.enderchest")
  }
}
