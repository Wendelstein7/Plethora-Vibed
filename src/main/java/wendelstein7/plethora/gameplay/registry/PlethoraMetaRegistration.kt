package wendelstein7.plethora.gameplay.registry

import wendelstein7.plethora.Plethora.modId
import wendelstein7.plethora.api.meta.IMetaProvider
import wendelstein7.plethora.api.meta.IMetaRegistry
import wendelstein7.plethora.gameplay.modules.BindableModuleItemMeta
import wendelstein7.plethora.integration.DetailsMetaWrapper.MetaProvider

object PlethoraMetaRegistration {
  @JvmStatic
  fun registerMetaProviders(registry: IMetaRegistry) {
    with (registry) {
      provider("metaProvider", MetaProvider)
      provider("bindableModuleItem", BindableModuleItemMeta)
    }
  }

  private inline fun <reified T> IMetaRegistry.provider(name: String, provider: IMetaProvider<T>) {
    registerMetaProvider("$modId:$name", modId, T::class.java, provider)
  }
}
