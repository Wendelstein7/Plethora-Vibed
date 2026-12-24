package wendelstein7.plethora.gameplay.data

import wendelstein7.plethora.gameplay.PlethoraEntityTags
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EntityTypes
import java.util.concurrent.CompletableFuture

class EntityTypeTagProvider(
  out: FabricPackOutput,
  future: CompletableFuture<HolderLookup.Provider>
) : FabricTagsProvider<EntityType<*>>(out, Registries.ENTITY_TYPE, future) {
  override fun addTags(registries: HolderLookup.Provider) {
    val energy = builder(PlethoraEntityTags.LASERS_PROVIDE_ENERGY)
    listOf(EntityTypes.BLAZE, EntityTypes.MAGMA_CUBE, EntityTypes.ZOMBIFIED_PIGLIN)
      .forEach { energy.add(it.builtInRegistryHolder().key()) }
  }
}
