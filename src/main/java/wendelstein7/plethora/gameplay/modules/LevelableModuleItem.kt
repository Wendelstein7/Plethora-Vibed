package wendelstein7.plethora.gameplay.modules

import wendelstein7.plethora.api.method.IContextBuilder
import wendelstein7.plethora.api.module.IModuleAccess
import wendelstein7.plethora.gameplay.registry.ModDataComponents.MODULE_LEVEL
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.ItemStack
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Component.translatable
import net.minecraft.world.item.component.TooltipDisplay
import java.util.function.Consumer
import kotlin.math.ceil
import kotlin.math.pow

abstract class LevelableModuleItem(itemName: String, settings: Properties) : ModuleItem(itemName, settings) {
  abstract val baseRange: Int
  abstract val maxRange: Int
  abstract val levelCost: Int

  @Deprecated("Deprecated in Java")
  override fun appendHoverText(stack: ItemStack, context: TooltipContext, display: TooltipDisplay,
                               tooltip: Consumer<Component>, flag: TooltipFlag) {
    @Suppress("DEPRECATION")
    super.appendHoverText(stack, context, display, tooltip, flag)

    val level = getLevel(stack)
    if (level < 0) return

    val range = getEffectiveRange(stack)
    tooltip.accept(translatable("item.plethora.module.level", level, range))
  }

  override fun isFoil(stack: ItemStack) =
    super.isFoil(stack) || getLevel(stack) > 0

  override fun getAdditionalContext(stack: ItemStack, access: IModuleAccess, builder: IContextBuilder) {
    super.getAdditionalContext(stack, access, builder)
    builder.addContext(module.toString(), RangeInfo.of(
      getLevel(stack),
      { (it.toLong() * levelCost).coerceIn(0, Int.MAX_VALUE.toLong()).toInt() },
      { getEffectiveRange(baseRange, maxRange, it) }
    ))
  }

  companion object {
    @JvmStatic
    fun getLevel(stack: ItemStack?): Int = stack?.get(MODULE_LEVEL) ?: 0

    fun getEffectiveRange(baseRange: Int, maxRange: Int, level: Int): Int {
      return if (maxRange <= baseRange || level <= 0) {
        baseRange
      } else {
        // Each level adds half of the remainder to the maximum level - so effectively the geometric sum.
        baseRange + ceil((1 - 0.5.pow(level.toDouble())) * (maxRange - baseRange)).toInt()
      }
    }

    fun getEffectiveRange(stack: ItemStack?, level: Int = getLevel(stack)): Int {
      val item = stack?.item
      return if (item != null && item is LevelableModuleItem) {
        getEffectiveRange(item.baseRange, item.maxRange, level)
      } else {
        0
      }
    }
  }
}
