package wendelstein7.plethora.api.module

import net.minecraft.world.item.Item
import net.minecraft.resources.Identifier

/**
 * A basic module handler.
 */
open class BasicModuleHandler(
  private val id: Identifier,
  val item: Item
) : AbstractModuleHandler() {
  override fun getModule() = id
}
