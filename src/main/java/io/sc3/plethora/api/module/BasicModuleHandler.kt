package io.sc3.plethora.api.module

import dan200.computercraft.api.client.TransformedModel
import net.minecraft.world.item.Item
import net.minecraft.resources.ResourceLocation
import com.mojang.math.Transformation

/**
 * A basic module handler.
 */
open class BasicModuleHandler(
  private val id: ResourceLocation,
  private val item: Item
) : AbstractModuleHandler() {
  override fun getModule() = id
  override fun getModel(): TransformedModel = TransformedModel.of(item.defaultInstance, transform)

  companion object {
    val transform = Transformation(null, null, null, null)
  }
}
