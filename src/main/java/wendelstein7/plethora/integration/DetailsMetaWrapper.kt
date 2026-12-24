package wendelstein7.plethora.integration

import dan200.computercraft.api.detail.DetailRegistry
import dan200.computercraft.api.detail.VanillaDetailRegistries
import wendelstein7.plethora.api.meta.BaseMetaProvider
import wendelstein7.plethora.api.method.IPartialContext
import wendelstein7.plethora.api.reference.ConstantReference
import wendelstein7.plethora.util.ServerRegistries
import net.minecraft.world.item.ItemStack

/** Wraps an object so that `getMetadata` returns details from a [DetailRegistry]. */
class DetailsMetaWrapper<T : Any>(
  private val registry: DetailRegistry<T>, val value: T
) : ConstantReference<DetailsMetaWrapper<T>> {
  override fun get(): DetailsMetaWrapper<T> = this
  override fun safeGet(): DetailsMetaWrapper<T> = this

  private fun details() = registry.getDetails(ServerRegistries.get(), value)

  object MetaProvider : BaseMetaProvider<DetailsMetaWrapper<*>>(
    description = "Simply wraps an object and exposes metadata for that. You can happily ignore this."
  ) {
    override fun getMeta(context: IPartialContext<DetailsMetaWrapper<*>>): Map<String, *> = context.target.details()
  }

  companion object {
    @JvmStatic
    fun stack(value: ItemStack): DetailsMetaWrapper<ItemStack> =
      DetailsMetaWrapper(VanillaDetailRegistries.ITEM_STACK, value)
  }
}
