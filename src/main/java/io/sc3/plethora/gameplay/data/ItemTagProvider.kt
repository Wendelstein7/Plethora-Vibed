package io.sc3.plethora.gameplay.data

import io.sc3.plethora.gameplay.registry.Registration.ModItems
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider
import net.minecraft.world.item.Item
import net.minecraft.core.registries.Registries
import net.minecraft.core.HolderLookup
import net.minecraft.tags.ItemTags
import java.util.concurrent.CompletableFuture

class ItemTagProvider(
  out: FabricDataOutput,
  future: CompletableFuture<HolderLookup.Provider>
) : FabricTagProvider<Item>(out, Registries.ITEM, future) {
  override fun addTags(arg: HolderLookup.Provider) {
    getOrCreateTagBuilder(ItemTags.TOOLS).add(
      ModItems.LASER_MODULE,
      ModItems.KINETIC_MODULE
    )
  }
}

