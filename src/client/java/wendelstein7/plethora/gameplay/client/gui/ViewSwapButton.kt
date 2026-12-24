package wendelstein7.plethora.gameplay.client.gui

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier

/** A button which shows an icon from a texture, both of which depend on the current state of the screen. */
class ViewSwapButton(
  x: Int, y: Int, size: Int,
  private val texture: Identifier,
  private val textureSize: Int,
  private val state: () -> State,
  onPress: OnPress
) : Button(x, y, size, size, Component.empty(), onPress, DEFAULT_NARRATION) {
  class State(val u: Int, val v: Int, val message: Component) {
    val tooltip: Tooltip = Tooltip.create(message)
  }

  init {
    update()
  }

  /** Must be called when the result of [state] changes. */
  fun update() {
    val state = state()
    message = state.message
    setTooltip(state.tooltip)
  }

  override fun extractContents(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTicks: Float) {
    val state = state()
    graphics.blit(
      RenderPipelines.GUI_TEXTURED, texture, x, y, state.u.toFloat(), state.v.toFloat(), width, height,
      textureSize, textureSize
    )
  }
}
