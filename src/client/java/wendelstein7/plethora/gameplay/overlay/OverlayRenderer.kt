package wendelstein7.plethora.gameplay.overlay

import wendelstein7.plethora.gameplay.client.render.Flare
import wendelstein7.plethora.gameplay.registry.Registration
import net.minecraft.client.player.LocalPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack

object OverlayRenderer {
  fun collectFlares(player: LocalPlayer, partialTicks: Float): List<Flare> {
    // Only one of each is used, to prevent rendering an overlay twice if it is in both hands
    val scanner = findHeld(player, Registration.ModItems.SCANNER_MODULE)
    val sensor = findHeld(player, Registration.ModItems.SENSOR_MODULE)
    // TODO: Chat recorder?
    if (scanner == null && sensor == null) return emptyList()

    val ticks = player.level().gameTime % 100_000 + partialTicks

    val flares = mutableListOf<Flare>()
    if (scanner != null) ScannerOverlayRenderer.collect(player, scanner, ticks, flares)
    if (sensor != null) SensorOverlayRenderer.collect(player, sensor, ticks, partialTicks, flares)
    return flares
  }

  private fun findHeld(player: LocalPlayer, item: Item): ItemStack? =
    InteractionHand.entries.map(player::getItemInHand).firstOrNull { it.`is`(item) }
}
