package wendelstein7.plethora.gameplay.data

import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.tags.ItemTags
import net.minecraft.world.item.Item
import java.util.concurrent.CompletableFuture

class ItemTagProvider(
  out: FabricPackOutput,
  future: CompletableFuture<HolderLookup.Provider>
) : FabricTagsProvider<Item>(out, Registries.ITEM, future) {
  override fun addTags(registries: HolderLookup.Provider) {
    for (tag in listOf(ConventionalItemTags.TOOLS, ItemTags.BREAKS_DECORATED_POTS)) {
      builder(tag)
        .add(ModItems.LASER_MODULE.builtInRegistryHolder().key())
        .add(ModItems.KINETIC_MODULE.builtInRegistryHolder().key())
    }
  }
}
