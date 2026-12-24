package wendelstein7.plethora.integration.vanilla.registry

import wendelstein7.plethora.api.meta.IMetaProvider
import wendelstein7.plethora.api.meta.IMetaRegistry
import wendelstein7.plethora.integration.vanilla.meta.block.BlockLightMeta
import wendelstein7.plethora.integration.vanilla.meta.block.BlockMeta
import wendelstein7.plethora.integration.vanilla.meta.block.BlockReferenceMeta
import wendelstein7.plethora.integration.vanilla.meta.block.BlockStateMeta
import wendelstein7.plethora.integration.vanilla.meta.blockentity.BeehiveBlockEntityMeta
import wendelstein7.plethora.integration.vanilla.meta.blockentity.SignBlockEntityMeta
import wendelstein7.plethora.integration.vanilla.meta.entity.*
import wendelstein7.plethora.integration.vanilla.meta.item.*
import net.minecraft.resources.Identifier.DEFAULT_NAMESPACE

object VanillaMetaRegistration {
  @JvmStatic
  fun registerMetaProviders(registry: IMetaRegistry) {
    with (registry) {
      // integration.vanilla.block
      provider("block", BlockMeta)
      provider("blockReference", BlockReferenceMeta)
      provider("blockLight", BlockLightMeta)
      provider("blockState", BlockStateMeta)

      // integration.vanilla.blockentity
      provider("signBlockEntity", SignBlockEntityMeta)
      provider("beehiveBlockEntity", BeehiveBlockEntityMeta)

      // integration.vanilla.entity
      provider("entity", EntityMeta)
      provider("itemEntity", ItemEntityMeta)
      provider("livingEntity", LivingEntityMeta)
      provider("playerEntity", PlayerEntityMeta)
      provider("sheepEntity", SheepEntityMeta)

      // integration.vanilla.item
      provider("basicItem", BasicItemMeta)
      provider("armorItem", ArmorItemMeta)
      provider("bannerItem", BannerItemMeta)
      provider("itemMaterial", ItemMaterialMeta)
      provider("foodItem", FoodItemMeta)
      provider("potionItem", PotionItemMeta)
      provider("writableBookItem", WritableBookItemMeta)
      provider("writtenBookItem", WrittenBookItemMeta)
    }
  }

  private inline fun <reified T> IMetaRegistry.provider(name: String, provider: IMetaProvider<T>) {
    registerMetaProvider("$DEFAULT_NAMESPACE:$name", DEFAULT_NAMESPACE, T::class.java, provider)
  }
}
