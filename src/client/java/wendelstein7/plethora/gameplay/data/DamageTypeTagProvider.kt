package wendelstein7.plethora.gameplay.data

import wendelstein7.plethora.gameplay.registry.Registration
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.tags.DamageTypeTags
import net.minecraft.world.damagesource.DamageType
import java.util.concurrent.CompletableFuture

class DamageTypeTagProvider(
  out: FabricPackOutput,
  future: CompletableFuture<HolderLookup.Provider>
) : FabricTagsProvider<DamageType>(out, Registries.DAMAGE_TYPE, future) {
  override fun addTags(registries: HolderLookup.Provider) {
    builder(DamageTypeTags.IS_PROJECTILE).add(Registration.ModDamageSources.LASER)
    builder(DamageTypeTags.IS_FIRE).add(Registration.ModDamageSources.LASER)
    builder(DamageTypeTags.PANIC_CAUSES).add(Registration.ModDamageSources.LASER) // Makes animals flee
  }
}
