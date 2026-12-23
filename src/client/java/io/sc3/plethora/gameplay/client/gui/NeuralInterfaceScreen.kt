package io.sc3.plethora.gameplay.client.gui

import dan200.computercraft.client.gui.AbstractComputerScreen
import dan200.computercraft.client.gui.GuiSprites
import dan200.computercraft.client.gui.widgets.ComputerSidebar
import dan200.computercraft.client.gui.widgets.TerminalWidget
import net.minecraft.client.renderer.rendertype.RenderTypes
import dan200.computercraft.client.render.SpriteRenderer
import dan200.computercraft.shared.computer.core.ComputerFamily
import dan200.computercraft.shared.computer.inventory.AbstractComputerMenu
import io.sc3.plethora.Plethora.ModId
import io.sc3.plethora.gameplay.neural.NeuralInterfaceScreenHandler
import io.sc3.plethora.gameplay.neural.NeuralInterfaceScreenHandler.Companion.NEURAL_START_X
import io.sc3.plethora.gameplay.neural.NeuralInterfaceScreenHandler.Companion.S
import io.sc3.plethora.gameplay.neural.NeuralInterfaceScreenHandler.Companion.START_Y
import io.sc3.plethora.gameplay.neural.NeuralInterfaceScreenHandler.Companion.slotPositions
import io.sc3.plethora.gameplay.neural.NeuralInterfaceScreenHandler.Companion.swapBtn
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.inventory.Slot
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Component.translatable

class NeuralInterfaceScreen(
  private val container: NeuralInterfaceScreenHandler,
  playerInv: Inventory,
  title: Component,
) : AbstractComputerScreen<NeuralInterfaceScreenHandler>(
  container, playerInv, translatable("gui.plethora.neuralInterface.title"), BORDER
) {
  private var peripherals = true

  override fun init() {
    imageWidth = TEX_WIDTH + AbstractComputerMenu.SIDEBAR_WIDTH
    imageHeight = TEX_HEIGHT
    super.init()
  }

  fun initNeural() {
    // Draw the button to swap between peripherals/modules view
    addRenderableWidget(DynamicImageButton(
      leftPos + swapBtn.x(), topPos + swapBtn.y(), 16, 16,
      { if (peripherals) 0 else 16 },  // Show the appropriate icon based on the current view
      ICON_Y, 0, tex, TEX_SIZE, TEX_SIZE,
      { // Swap view on click
        peripherals = !peripherals
        updateVisible()
      }
    ) {
      // Show the correct tooltip for the view
      if (peripherals) TOOLTIP_MODULES else TOOLTIP_PERIPHERALS
    })

    updateVisible() // Make one set of peripheral/module slots visible
  }

  override fun createTerminal() = TerminalWidget(
    terminalData, computerInput, computerActions,
    leftPos + BORDER + AbstractComputerMenu.SIDEBAR_WIDTH,
    topPos + BORDER
  )

  override fun renderBg(ctx: GuiGraphics, delta: Float, mouseX: Int, mouseY: Int) {
    ctx.blit(tex, leftPos + AbstractComputerMenu.SIDEBAR_WIDTH, topPos, 0, 0, TEX_WIDTH, TEX_HEIGHT)

    // Peripheral direction overlay
    if (peripherals) {
      ctx.blit(tex, leftPos + NEURAL_START_X + 1 + S, topPos + START_Y + 1, 32, ICON_Y, 16, 16); // Top
      ctx.blit(tex, leftPos + NEURAL_START_X + 1, topPos + START_Y + 1 + S, 50, ICON_Y, 16 * 3, 16); // Middle 3
      ctx.blit(tex, leftPos + NEURAL_START_X + 1 + S, topPos + START_Y + 1 + 2 * S, 104, ICON_Y, 16, 16); // Bottom
    }

    val spriteRenderer = SpriteRenderer.createForGui(ctx, RenderTypes.GUI_SPRITES)
    ComputerSidebar.renderBackground(spriteRenderer, computerTextures, leftPos, topPos + sidebarYOffset)
    ctx.flush()
  }

  private fun updateVisible() {
    setVisible(container.peripheralSlots, peripherals)
    setVisible(container.moduleSlots, !peripherals)
  }

  companion object {
    private val tex = ModId("textures/gui/neural_interface.png")
    private val computerTextures = GuiSprites.getComputerTextures(ComputerFamily.NORMAL)

    private const val ICON_Y = 224

    private const val TEX_SIZE = 256
    private const val TEX_WIDTH = 254
    private const val TEX_HEIGHT = 217

    private val modulesText = translatable("gui.plethora.neuralInterface.modules")
    private val TOOLTIP_MODULES = DynamicImageButton.HintedMessage(modulesText, Tooltip.create(modulesText))

    private val peripheralsText = translatable("gui.plethora.neuralInterface.peripherals")
    private val TOOLTIP_PERIPHERALS = DynamicImageButton.HintedMessage(peripheralsText, Tooltip.create(peripheralsText))

    const val BORDER = NeuralInterfaceScreenHandler.BORDER

    private fun setVisible(slots: List<Slot>, visible: Boolean) {
      slots.forEachIndexed { i, slot ->
        if (visible) {
          val pos = slotPositions[i]
          slot.x = pos.x()
          slot.y = pos.y()
        } else {
          slot.x = -20000
          slot.y = -20000
        }
      }
    }
  }
}
