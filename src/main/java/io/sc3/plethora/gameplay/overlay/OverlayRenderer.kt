package io.sc3.plethora.gameplay.overlay

import io.sc3.plethora.gameplay.registry.Registration
import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.minecraft.client.Minecraft
import net.minecraft.client.Camera
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.world.item.ItemStack
import net.minecraft.world.InteractionHand
import java.lang.Math.PI

object OverlayRenderer {
  private var ticks = 0f

  @JvmStatic
  @Environment(EnvType.CLIENT)
  fun renderOverlay(
    client: Minecraft,
    matrices: PoseStack,
    tickDelta: Float,
    camera: Camera
  ) {
    ticks += tickDelta
    if (ticks > PI * 2 * 1000) ticks = 0f

    val player = client.player ?: return

    // Prevent rendering an overlay twice if it is in both hands
    var renderScanner: ItemStack? = null
    var renderSensor: ItemStack? = null

    for (hand in InteractionHand.entries) {
      val stack = player.getItemInHand(hand)
      if (stack.isEmpty) continue

      val item = stack.item
      if (renderScanner == null && item === Registration.ModItems.SCANNER_MODULE) {
        renderScanner = stack
      } else if (renderSensor == null && item === Registration.ModItems.SENSOR_MODULE) {
        renderSensor = stack
      }
      // TODO: Chat recorder?
    }

    if (renderScanner != null) {
      ScannerOverlayRenderer.render(player, renderScanner, matrices, ticks, tickDelta, camera)
    }
    if (renderSensor != null) {
      SensorOverlayRenderer.render(player, renderSensor, matrices, ticks, camera)
    }
  }
}
