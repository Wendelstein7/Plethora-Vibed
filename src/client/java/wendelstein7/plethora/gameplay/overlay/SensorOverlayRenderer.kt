package wendelstein7.plethora.gameplay.overlay

import wendelstein7.plethora.Plethora
import wendelstein7.plethora.gameplay.client.render.Flare
import wendelstein7.plethora.gameplay.client.render.FlareColor
import wendelstein7.plethora.gameplay.modules.LevelableModuleItem
import net.minecraft.client.player.LocalPlayer
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.phys.AABB

object SensorOverlayRenderer {
  private val entityColorCache = mutableMapOf<EntityType<*>, FlareColor>()

  fun collect(player: LocalPlayer, stack: ItemStack, ticks: Float, partialTicks: Float, flares: MutableList<Flare>) {
    val range = LevelableModuleItem.getEffectiveRange(stack).toDouble()
    val eyes = player.eyePosition

    val entities = player.level().getEntitiesOfClass(
      LivingEntity::class.java, AABB(eyes, eyes).inflate(range)
    ) { it !== player }

    for (entity in entities) {
      val pos = entity.getPosition(partialTicks).add(0.0, entity.bbHeight / 2.0, 0.0)
      flares.add(Flare(pos, getFlareColorByEntity(entity.type), ticks))
    }
  }

  private fun getFlareColorByEntity(type: EntityType<*>) = entityColorCache.getOrPut(type) {
    FlareColor.byId(Plethora.config.sensor.entityColours, BuiltInRegistries.ENTITY_TYPE.getKey(type))
  }

  fun clearCache() {
    entityColorCache.clear()
  }
}
