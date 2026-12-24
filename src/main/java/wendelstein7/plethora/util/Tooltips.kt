/*
 * Based on sc-library (https://github.com/SwitchCraftCC/sc-library), Copyright (c) 2022, used under the MIT License.
 */
package wendelstein7.plethora.util

import net.fabricmc.api.EnvType
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.ChatFormatting.*
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Component.literal
import net.minecraft.network.chat.Component.translatable
import java.util.function.BooleanSupplier
import java.util.function.Consumer

object Tooltips {
  private val isClient by lazy {
    FabricLoader.getInstance().environmentType == EnvType.CLIENT
  }

  /** Whether the user is holding shift. Set by the client, as the screen classes don't exist on a dedicated server. */
  @JvmField
  var holdingShift: BooleanSupplier = BooleanSupplier { false }

  private val moreInfoText: Component = translatable(
    "gui.plethora.tooltip.more_info",
    translatable("key.keyboard.left.shift").withStyle(WHITE)
  ).withStyle(DARK_GRAY)

  @JvmStatic
  fun addDescLines(tooltip: Consumer<Component>, baseKey: String) {
    val lines = translatable("$baseKey.desc").string.split("\n")
      .map { literal(it.trim()).withStyle(GRAY) }

    // Only show the first line if the player isn't holding shift
    if (lines.size > 1 && isClient && !holdingShift.asBoolean) {
      tooltip.accept(lines.first())
      tooltip.accept(moreInfoText)
      return
    }

    lines.forEach(tooltip::accept)
  }
}
