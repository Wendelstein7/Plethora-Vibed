package wendelstein7.plethora.gameplay.registry

import dan200.computercraft.api.detail.DetailProvider
import wendelstein7.plethora.Plethora.log
import wendelstein7.plethora.api.reference.Reference
import wendelstein7.plethora.core.ContextFactory
import net.minecraft.core.HolderLookup
import net.minecraft.world.item.ItemStack

object ItemDetailsProvider : DetailProvider<ItemStack> {
  // These keys are handled by calling ItemDetails.fill in BasicItemMeta, but continue to ignore them to prevent
  // accidental overwrite if BasicItemMeta changes again.
  private val IGNORE_KEYS = setOf(
    "name", "displayName", "damage", "maxDamage",
    "count", "maxCount", "nbtHash", "durability", "lore",
    "tags", "itemGroups", "enchantments", "unbreakable"
  )

  override fun provideDetails(out: MutableMap<in String, Any>, registries: HolderLookup.Provider, stack: ItemStack) {
    // Supply Plethora's item meta to CC items
    try {
      for ((key, value) in ContextFactory.of(stack, Reference.id(stack)).baked.meta) {
        // Don't overwrite CC's data or add our own similarly-named keys. CC gets the final say on what it wants
        // to do with these keys to ensure compatibility.
        if (IGNORE_KEYS.contains(key)) continue
        if (value != null) out[key] = value
      }
    } catch (e: Exception) {
      log.error("Could not supply item meta to CC", e)
    }
  }
}
