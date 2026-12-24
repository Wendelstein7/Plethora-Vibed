package wendelstein7.plethora.gameplay.modules.keyboard

import dan200.computercraft.client.gui.NoTermComputerScreen
import dan200.computercraft.shared.computer.inventory.AbstractComputerMenu
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Component.translatable
import net.minecraft.world.entity.player.Inventory

class KeyboardComputerScreen<T : AbstractComputerMenu>(
  menu: T,
  player: Inventory,
  title: Component
) : NoTermComputerScreen<T>(menu, player, title) {
  // Don't call super, as we show our own help text rather than the one for pocket computers.
  override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTicks: Float) {
    var y = 10
    for (line in font.split(HELP, (width * 0.8).toInt())) {
      graphics.text(font, line, (width - font.width(line)) / 2, y, -1, true)
      y += font.lineHeight
    }
  }

  companion object {
    private val HELP = translatable("item.plethora.module.module_keyboard.close")
  }
}
