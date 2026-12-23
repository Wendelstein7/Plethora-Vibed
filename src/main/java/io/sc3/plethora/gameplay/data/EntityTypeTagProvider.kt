package io.sc3.plethora.gameplay.data

import io.sc3.plethora.gameplay.PlethoraEntityTags
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider
import net.minecraft.world.entity.EntityType
import net.minecraft.core.registries.Registries
import net.minecraft.core.HolderLookup
import java.util.concurrent.CompletableFuture

class EntityTypeTagProvider(
  out: FabricDataOutput,
  future: CompletableFuture<HolderLookup.Provider>
) : FabricTagProvider<EntityType<*>>(out, Registries.ENTITY_TYPE, future) {
  override fun addTags(arg: HolderLookup.Provider) {
    getOrCreateTagBuilder(PlethoraEntityTags.LASERS_PROVIDE_ENERGY)
      .add(EntityType.BLAZE, EntityType.MAGMA_CUBE, EntityType.ZOMBIFIED_PIGLIN)
  }
}

