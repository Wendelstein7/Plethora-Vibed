package io.sc3.plethora.gameplay.data

import io.sc3.plethora.gameplay.registry.Registration
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider
import net.minecraft.world.damagesource.DamageType
import net.minecraft.core.registries.Registries
import net.minecraft.core.HolderLookup
import net.minecraft.tags.DamageTypeTags
import java.util.concurrent.CompletableFuture

class DamageTypeTagProvider(
  out: FabricDataOutput,
  future: CompletableFuture<HolderLookup.Provider>
) : FabricTagProvider<DamageType>(out, Registries.DAMAGE_TYPE, future) {
  override fun addTags(arg: HolderLookup.Provider) {
    tag(DamageTypeTags.IS_PROJECTILE).add(Registration.ModDamageSources.LASER)
    tag(DamageTypeTags.IS_FIRE).add(Registration.ModDamageSources.LASER)
  }
}

