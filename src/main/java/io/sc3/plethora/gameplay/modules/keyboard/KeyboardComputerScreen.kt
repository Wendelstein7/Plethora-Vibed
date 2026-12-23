package io.sc3.plethora.gameplay.modules.keyboard

import dan200.computercraft.client.gui.NoTermComputerScreen
import dan200.computercraft.shared.computer.inventory.AbstractComputerMenu
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.MultiLineLabel
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.world.entity.player.Inventory
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Component.translatable

class KeyboardComputerScreen<T : AbstractComputerMenu>(
  private val screen: T,
  player: Inventory,
  title: Component
) : NoTermComputerScreen<T>(screen, player, title) {
  private val tr by lazy { Minecraft.getInstance().font }

  private var lines: MultiLineLabel = MultiLineLabel.EMPTY

  override fun init() {
    super.init()
    lines = MultiLineLabel.create(tr, translatable("item.plethora.module.module_keyboard.close"), (width * 0.8).toInt())
  }

  override fun getMenu(): T = screen

  override fun render(ctx: GuiGraphics, mouseX: Int, mouseY: Int, partialTicks: Float) {
    // Don't call super.render (will render the pocket computer overlay text)
    // This means that Screen.drawables don't get drawn, but since we have none anyway, that's fine
    lines.renderCentered(ctx, width / 2, 10, font.lineHeight, 0xFFFFFF)
  }
}
