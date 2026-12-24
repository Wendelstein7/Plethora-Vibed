package wendelstein7.plethora.gameplay.modules.glasses

import wendelstein7.plethora.api.method.IContextBuilder
import wendelstein7.plethora.api.module.IModuleAccess
import wendelstein7.plethora.gameplay.modules.ModuleItem
import wendelstein7.plethora.gameplay.modules.glasses.canvas.CanvasServer
import wendelstein7.plethora.gameplay.registry.PlethoraModules.GLASSES_M
import wendelstein7.plethora.gameplay.registry.PlethoraModules.GLASSES_S
import net.fabricmc.fabric.api.entity.FakePlayer
import net.minecraft.world.item.ItemStack
import net.minecraft.server.level.ServerPlayer
import net.minecraft.resources.Identifier

class GlassesModuleItem(settings: Properties) : ModuleItem("glasses", settings) {
  override fun getModule(): Identifier = GLASSES_M

  override fun getAdditionalContext(stack: ItemStack, access: IModuleAccess, builder: IContextBuilder) {
    super.getAdditionalContext(stack, access, builder)

    val owner = access.owner
    if (owner is ServerPlayer && owner !is FakePlayer) {
      val glasses = CanvasServer(access, owner)
      builder.addContext(GLASSES_S, glasses).addAttachable(glasses)
    }
  }
}
