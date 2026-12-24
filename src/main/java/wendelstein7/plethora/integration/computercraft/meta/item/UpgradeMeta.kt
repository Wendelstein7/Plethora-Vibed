package wendelstein7.plethora.integration.computercraft.meta.item

import dan200.computercraft.api.upgrades.UpgradeBase
import dan200.computercraft.impl.UpgradeData
import net.minecraft.network.chat.contents.TranslatableContents

internal fun getUpgradeMeta(data: UpgradeData<*>): MutableMap<String, String> {
  val upgrade = data.upgrade as UpgradeBase
  val adjective = upgrade.adjective

  return mutableMapOf(
    "id"        to data.upgradeHolder.registeredName,
    // This has always been the untranslated name
    "adjective" to ((adjective.contents as? TranslatableContents)?.key ?: adjective.string)
  )
}
