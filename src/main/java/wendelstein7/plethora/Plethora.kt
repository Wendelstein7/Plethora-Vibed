package wendelstein7.plethora

import net.fabricmc.api.ModInitializer
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.resources.Identifier
import org.slf4j.LoggerFactory
import wendelstein7.plethora.core.PlethoraCore
import wendelstein7.plethora.gameplay.registry.Registration
import wendelstein7.plethora.util.config.ConfigLoader.loadConfig
import wendelstein7.plethora.util.config.ConfigValidator.ConfigValidationException
import wendelstein7.plethora.util.config.ConfigValidator.validate
import wendelstein7.plethora.util.config.PlethoraConfig

object Plethora : ModInitializer {
  const val modId = "plethora"
  @JvmStatic
  fun ModId(value: String) = Identifier.fromNamespaceAndPath(modId, value)

  @JvmField
  val log = LoggerFactory.getLogger("Plethora")!!

  @JvmField
  val config: PlethoraConfig = try {
    val path = FabricLoader.getInstance().configDir.resolve("plethora.hocon")
    loadConfig(PlethoraConfig::class.java, path).also { it.validate() }
  } catch (e: Exception) {
    when (e) {
      is ConfigValidationException -> { log.error("config/plethora.hocon is invalid!", e) }
      else -> { log.error("Failed to load config/plethora.hocon!", e) }
    }
    throw e
  }

  override fun onInitialize() {
    log.info("Plethora initializing")

    Registration.init()
    PlethoraCore.initializeCore()
  }
}
