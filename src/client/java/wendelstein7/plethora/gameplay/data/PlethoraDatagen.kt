package wendelstein7.plethora.gameplay.data

import dan200.computercraft.api.pocket.IPocketUpgrade
import dan200.computercraft.api.turtle.ITurtleUpgrade
import wendelstein7.plethora.gameplay.registry.Registration
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator
import net.minecraft.core.RegistrySetBuilder
import net.minecraft.core.registries.Registries
import org.slf4j.LoggerFactory

object PlethoraDatagen : DataGeneratorEntrypoint {
  private val log = LoggerFactory.getLogger("Plethora/PlethoraDatagen")!!

  override fun onInitializeDataGenerator(generator: FabricDataGenerator) {
    log.info("Plethora datagen initializing")

    val pack = generator.createPack()
    pack.addProvider(::ModelProvider)
    pack.addProvider(::BlockLootTableProvider)
    pack.addProvider(::BlockTagProvider)
    pack.addProvider(::ItemTagProvider)
    pack.addProvider(::DamageTypeTagProvider)
    pack.addProvider(::DynamicRegistryProvider)
    pack.addProvider(::EntityTypeTagProvider)
    pack.addProvider(::RecipeGenerator)
  }

  override fun buildRegistry(registryBuilder: RegistrySetBuilder) {
    registryBuilder.add(Registries.DAMAGE_TYPE, Registration::bootstrapDamageTypes)
    registryBuilder.add(ITurtleUpgrade.REGISTRY, UpgradeProviders::addTurtleUpgrades)
    registryBuilder.add(IPocketUpgrade.REGISTRY, UpgradeProviders::addPocketUpgrades)
  }
}
