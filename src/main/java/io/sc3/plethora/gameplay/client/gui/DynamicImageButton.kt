package io.sc3.plethora.gameplay.client.gui

import com.mojang.blaze3d.systems.RenderSystem
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.client.gui.components.Button
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import java.util.function.IntSupplier
import java.util.function.Supplier

class DynamicImageButton(
  x: Int, y: Int, width: Int, height: Int,
  private val xTexStart: IntSupplier,
  private val yTexStart: Int,
  private val yDiffTex: Int,
  private val texture: ResourceLocation,
  private val textureWidth: Int,
  private val textureHeight: Int,
  onPress: OnPress,
  private val messageSupplier: Supplier<HintedMessage>
) : Button(x, y, width, height, Component.empty(), onPress, DEFAULT_NARRATION) {
  public override fun renderWidget(ctx: GuiGraphics, mouseX: Int, mouseY: Int, partialTicks: Float) {
    RenderSystem.enableBlend()
    RenderSystem.enableDepthTest()

    var yTex = yTexStart
    if (isHoveredOrFocused) yTex += yDiffTex

    ctx.blit(
      texture, x, y, xTexStart.asInt.toFloat(), yTex.toFloat(), width, height, textureWidth, textureHeight
    )
  }

  override fun render(ctx: GuiGraphics, mouseX: Int, mouseY: Int, partialTicks: Float) {
    val (newMessage, newTooltip) = messageSupplier.get()
    message = newMessage
    tooltip = newTooltip
    super.render(ctx, mouseX, mouseY, partialTicks)
  }

  @JvmRecord
  data class HintedMessage(val message: Component?, val tooltip: Tooltip) {
  }
}
