package io.sc3.plethora.gameplay.overlay

import io.sc3.plethora.Plethora
import io.sc3.plethora.gameplay.modules.LevelableModuleItem
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.Camera
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.level.entity.EntityTypeTest
import net.minecraft.world.phys.AABB

object SensorOverlayRenderer : FlareOverlayRenderer() {
  private val cfg
    get() = Plethora.config.sensor

  private val entityColorCache: MutableMap<EntityType<*>, FlareColor> = HashMap()

  fun render(
    player: LocalPlayer,
    stack: ItemStack,
    matrices: PoseStack,
    ticks: Float,
    camera: Camera
  ) {
    initFlareRenderer(matrices, camera)

    val world = player.level()
    val position = player.eyePosition
    val range = LevelableModuleItem.getEffectiveRange(stack)

    // TODO: Rate limit scanning for these too?
    val entities = world.getEntities(EntityTypeTest.forClass(LivingEntity::class.java), AABB(
      position.x - range, position.y - range, position.z - range,
      position.x + range, position.y + range, position.z + range
    )) { it !== player }

    for (entity in entities) {
      val pos = entity.position()
      val color = getFlareColorByEntity(entity.type)
      renderFlare(matrices, camera, ticks, pos.x, pos.y + entity.bbHeight / 2, pos.z, color, 1.0f)
    }

    uninitFlareRenderer(matrices)
  }

  private fun getFlareColorByEntity(entity: EntityType<*>) = entityColorCache.computeIfAbsent(entity) {
    val id = BuiltInRegistries.ENTITY_TYPE.getKey(entity)
    getFlareColorById(cfg.entityColours, id)
  }

  fun clearCache() { entityColorCache.clear() }
}
