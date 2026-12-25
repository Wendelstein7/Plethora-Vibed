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
import wendelstein7.plethora.gameplay.neural.NeuralInterfaceScreenHandler.Companion.swapBtn
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.GuiPipeline
import net.minecraft.client.gui.components.inventory.SlotGroup
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Component.translatable
import net.minecraft.world.entity.player.Inventory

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

    // The area around our slots takes all clicks, including those on the button inside of it. The first widget gets the
    // click, so add the slots again to have them after the button.
    updateSlotWidgets()
  }

  /**
   * CC: Tweaked (1.123.0) does nothing else if the widget below the mouse handles this event. Slots do so after they were
   * clicked, which means that Minecraft would never put down the item you are carrying.
   */
  override fun mouseReleased(event: MouseButtonEvent): Boolean {
    getChildAt(event.x(), event.y()).ifPresent { if (it is SlotGroup) it.isDragging = false }
    return super.mouseReleased(event)
  }

  override fun createTerminal() = TerminalWidget(
    terminalData, computerInput, computerActions,
    leftPos + BORDER + SIDEBAR_WIDTH,
    topPos + BORDER
  )

  override fun extractBackground(graphics: GuiGraphicsExtractor) {
    super.extractBackground(graphics)

    blit(graphics, SIDEBAR_WIDTH, 0, 0, 0, TEX_WIDTH, TEX_HEIGHT)

    // Peripheral direction overlay
    if (peripherals) {
      blit(graphics, NEURAL_START_X + 1 + S, START_Y + 1, 32, ICON_Y, 16, 16) // Top
      blit(graphics, NEURAL_START_X + 1, START_Y + 1 + S, 50, ICON_Y, 16 * 3, 16) // Middle 3
      blit(graphics, NEURAL_START_X + 1 + S, START_Y + 1 + 2 * S, 104, ICON_Y, 16, 16) // Bottom
    }

    computerTextures.sidebar()?.let {
      graphics.blitSprite(
        GuiPipeline.TEXTURED, it, leftPos, topPos + sidebarYOffset, SIDEBAR_WIDTH, ComputerSidebar.HEIGHT
      )
    }
  }

  private fun blit(graphics: GuiGraphicsExtractor, x: Int, y: Int, u: Int, v: Int, width: Int, height: Int) =
    graphics.blit(
      GuiPipeline.TEXTURED, tex, leftPos + x, topPos + y, u.toFloat(), v.toFloat(), width, height,
      TEX_SIZE, TEX_SIZE
    )

  private fun updateVisible() {
    container.peripheralSlots.forEach { it.visible = peripherals }
    container.moduleSlots.forEach { it.visible = !peripherals }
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
  }
}
