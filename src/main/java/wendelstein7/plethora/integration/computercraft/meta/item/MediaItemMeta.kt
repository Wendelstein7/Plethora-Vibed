package wendelstein7.plethora.integration.computercraft.meta.item

import dan200.computercraft.api.media.MediaLookup
import wendelstein7.plethora.api.meta.BasicMetaProvider
import wendelstein7.plethora.util.ServerRegistries
import net.minecraft.world.item.ItemStack

class MediaItemMeta : BasicMetaProvider<ItemStack>(
  description = "Provides the label of disks, and the song on a music disc."
) {
  override fun getMeta(target: ItemStack): Map<String, *> {

    val media = MediaLookup.get().find(target, null)  ?: return emptyMap<String, String>()

    val registries = ServerRegistries.get()
    val song = media.getAudio(registries, target)?.value()

    return mapOf(
      "media" to mapOf(
        "label"       to media.getLabel(registries, target),
        "recordTitle" to song?.description()?.string,
        "recordName"  to song?.soundEvent()?.value()?.location()?.toString()
      )
    )
  }
}
