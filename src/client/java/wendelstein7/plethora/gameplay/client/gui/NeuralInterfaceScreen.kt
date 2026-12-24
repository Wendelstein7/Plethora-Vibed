package wendelstein7.plethora.gameplay.client.gui

import dan200.computercraft.client.gui.AbstractComputerScreen
import dan200.computercraft.client.gui.GuiSprites
import dan200.computercraft.client.gui.widgets.ComputerSidebar
import dan200.computercraft.client.gui.widgets.TerminalWidget
import dan200.computercraft.shared.computer.core.ComputerFamily
import dan200.computercraft.shared.computer.inventory.AbstractComputerMenu.SIDEBAR_WIDTH
import wendelstein7.plethora.Plethora.ModId
import wendelstein7.plethora.gameplay.neural.NeuralInterfaceScreenHandler
import wendelstein7.plethora.gameplay.neural.NeuralInterfaceScreenHandler.Companion.BORDER
import wendelstein7.plethora.gameplay.neural.NeuralInterfaceScreenHandler.Companion.NEURAL_START_X
import wendelstein7.plethora.gameplay.neural.NeuralInterfaceScreenHandler.Companion.S
import wendelstein7.plethora.gameplay.neural.NeuralInterfaceScreenHandler.Companion.START_Y
import wendelstein7.plethora.gameplay.neural.NeuralInterfaceScreenHandler.Companion.slotPositions
import wendelstein7.plethora.gameplay.neural.NeuralInterfaceScreenHandler.Companion.swapBtn
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Component.translatable
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.inventory.Slot

class NeuralInterfaceScreen(
  private val container: NeuralInterfaceScreenHandler,
  playerInv: Inventory,
  @Suppress("UNUSED_PARAMETER") title: Component,
) : AbstractComputerScreen<NeuralInterfaceScreenHandler>(
  container, playerInv, translatable("gui.plethora.neuralInterface.title"), BORDER,
  TEX_WIDTH + SIDEBAR_WIDTH, TEX_HEIGHT
) {
  private var peripherals = true

  override fun init() {
    super.init()

    // Draw the button to swap between peripherals/modules view
    addRenderableWidget(ViewSwapButton(
      leftPos + swapBtn.x(), topPos + swapBtn.y(), 16, tex, TEX_SIZE,
      // Show the appropriate icon and tooltip based on the current view
      { if (peripherals) SHOW_MODULES else SHOW_PERIPHERALS }
    ) { button ->
      // Swap view on click
      peripherals = !peripherals
      (button as ViewSwapButton).update()
      updateVisible()
    })

    updateVisible() // Make one set of peripheral/module slots visible
  }

  override fun createTerminal() = TerminalWidget(
    terminalData, computerInput, computerActions,
    leftPos + BORDER + SIDEBAR_WIDTH,
    topPos + BORDER
  )

  override fun extractBackground(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTicks: Float) {
    super.extractBackground(graphics, mouseX, mouseY, partialTicks)

    blit(graphics, SIDEBAR_WIDTH, 0, 0, 0, TEX_WIDTH, TEX_HEIGHT)

    // Peripheral direction overlay
    if (peripherals) {
      blit(graphics, NEURAL_START_X + 1 + S, START_Y + 1, 32, ICON_Y, 16, 16) // Top
      blit(graphics, NEURAL_START_X + 1, START_Y + 1 + S, 50, ICON_Y, 16 * 3, 16) // Middle 3
      blit(graphics, NEURAL_START_X + 1 + S, START_Y + 1 + 2 * S, 104, ICON_Y, 16, 16) // Bottom
    }

    computerTextures.sidebar()?.let {
      graphics.blitSprite(
        RenderPipelines.GUI_TEXTURED, it, leftPos, topPos + sidebarYOffset, SIDEBAR_WIDTH, ComputerSidebar.HEIGHT
      )
    }
  }

  private fun blit(graphics: GuiGraphicsExtractor, x: Int, y: Int, u: Int, v: Int, width: Int, height: Int) =
    graphics.blit(
      RenderPipelines.GUI_TEXTURED, tex, leftPos + x, topPos + y, u.toFloat(), v.toFloat(), width, height,
      TEX_SIZE, TEX_SIZE
    )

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

    private val SHOW_MODULES = ViewSwapButton.State(0, ICON_Y, translatable("gui.plethora.neuralInterface.modules"))
    private val SHOW_PERIPHERALS =
      ViewSwapButton.State(16, ICON_Y, translatable("gui.plethora.neuralInterface.peripherals"))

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
