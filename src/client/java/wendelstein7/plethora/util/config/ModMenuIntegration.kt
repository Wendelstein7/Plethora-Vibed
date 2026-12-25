package wendelstein7.plethora.util.config

import com.terraformersmc.modmenu.api.ConfigScreenFactory
import com.terraformersmc.modmenu.api.ModMenuApi
import wendelstein7.plethora.Plethora
import wendelstein7.plethora.gameplay.overlay.ScannerOverlayRenderer
import wendelstein7.plethora.gameplay.overlay.SensorOverlayRenderer
import me.shedaniel.clothconfig2.api.ConfigBuilder
import net.fabricmc.api.EnvType
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags.ORES
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.world.level.block.DropExperienceBlock
import net.minecraft.world.level.block.RedStoneOreBlock
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.chat.Component.nullToEmpty
import net.minecraft.network.chat.Component.translatable
import wendelstein7.plethora.gameplay.client.render.FlareColor

object ModMenuIntegration : ModMenuApi {
  private const val key = "gui.plethora.config"
  private val cfg
    get() = Plethora.config

  override fun getModConfigScreenFactory(): ConfigScreenFactory<*> {
    return ConfigScreenFactory { parent ->
      val builder = ConfigBuilder.create().setParentScreen(parent)
        .setTitle(translatable("$key.title"))
        .setSavingRunnable {
          ConfigLoader.saveConfig(cfg)

          if (FabricLoader.getInstance().environmentType == EnvType.CLIENT) {
            ScannerOverlayRenderer.clearCache()
            SensorOverlayRenderer.clearCache()
          }
        }

      // ======================================================================
      // Scanner
      // ======================================================================
      val scanner = builder.getOrCreateCategory(translatable("$key.scanner.title"))

      val oreColours = builder.entryBuilder().startSubCategory(translatable("$key.scanner.ore_colours"))
      oreColours.addAll(getOreBlocks().map { block ->
        val id = BuiltInRegistries.BLOCK.getKey(block).toString()
        val currentColor = (cfg.scanner.oreColours[id] ?: "#FFFFFF").color()
        val defaultColor = (PlethoraConfig.Scanner.defaultOreColors[id] ?: "#FFFFFF").color()
        builder.entryBuilder()
          .startColorField(nullToEmpty(id), currentColor)
          .setDefaultValue(defaultColor)
          .setSaveConsumer { cfg.scanner.oreColours[id] = String.format("#%06X", 0xFFFFFF and it) }
          .build()
      })
      scanner.addEntry(oreColours.build())

      builder.build()
    }
  }

  private fun getOreBlocks() = BuiltInRegistries.BLOCK
    .filter { it is DropExperienceBlock || it is RedStoneOreBlock || it.defaultBlockState().`is`(ORES) }

  private fun String.color() = (FlareColor.parse(this) ?: -1) and 0xFFFFFF
}
