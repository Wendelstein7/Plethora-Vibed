package io.sc3.plethora.gameplay.modules.glasses

import io.sc3.plethora.api.method.IContextBuilder
import io.sc3.plethora.api.module.IModuleAccess
import io.sc3.plethora.gameplay.modules.ModuleItem
import io.sc3.plethora.gameplay.modules.glasses.canvas.CanvasServer
import io.sc3.plethora.gameplay.registry.PlethoraModules.GLASSES_M
import io.sc3.plethora.gameplay.registry.PlethoraModules.GLASSES_S
import net.fabricmc.fabric.api.entity.FakePlayer
import net.minecraft.world.item.ItemStack
import net.minecraft.server.level.ServerPlayer
import net.minecraft.resources.ResourceLocation

class GlassesModuleItem(settings: Properties) : ModuleItem("glasses", settings) {
  override fun getModule(): ResourceLocation = GLASSES_M

  override fun getAdditionalContext(stack: ItemStack, access: IModuleAccess, builder: IContextBuilder) {
    super.getAdditionalContext(stack, access, builder)

    val owner = access.owner
    if (owner is ServerPlayer && owner !is FakePlayer) {
      val glasses = CanvasServer(access, owner)
      builder.addContext(GLASSES_S, glasses).addAttachable(glasses)
    }
  }
}
