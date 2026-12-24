package wendelstein7.plethora.integration.vanilla

import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.Identifier
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import wendelstein7.plethora.api.method.IContextBuilder
import wendelstein7.plethora.api.module.AbstractModuleHandler
import wendelstein7.plethora.api.module.IModuleAccess
import wendelstein7.plethora.api.module.ModuleHandlers
import wendelstein7.plethora.integration.vanilla.method.SoundQueue

/** Items of Minecraft which are also modules. These have the same name as their item. */
object VanillaModules {
  val CLOCK: Identifier = BuiltInRegistries.ITEM.getKey(Items.CLOCK)
  val DAYLIGHT_DETECTOR: Identifier = BuiltInRegistries.ITEM.getKey(Items.DAYLIGHT_DETECTOR)
  val NOTE_BLOCK: Identifier = BuiltInRegistries.ITEM.getKey(Items.NOTE_BLOCK)

  @JvmStatic
  fun register() {
    ModuleHandlers.register(Items.CLOCK, Handler(CLOCK))
    ModuleHandlers.register(Items.DAYLIGHT_DETECTOR, Handler(DAYLIGHT_DETECTOR))
    ModuleHandlers.register(Items.NOTE_BLOCK, object : Handler(NOTE_BLOCK) {
      override fun getAdditionalContext(stack: ItemStack, access: IModuleAccess, builder: IContextBuilder) {
        val sounds = SoundQueue(access.server)
        builder.addContext(NOTE_BLOCK.toString(), sounds).addAttachable(sounds)
      }
    })
  }

  private open class Handler(private val module: Identifier) : AbstractModuleHandler() {
    override fun getModule() = module
  }
}
