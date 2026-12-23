package io.sc3.plethora.util

import dan200.computercraft.api.lua.LuaException
import io.sc3.plethora.Plethora
import io.sc3.plethora.api.reference.IReference
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.Container

abstract class LivingEntityInventoryWrapper<T : LivingEntity>(
  private val entityReference: IReference<T>
) {
  val safeInv: Container?
    get() {
      val inv = try {
        val entity = entityReference.get()
        provideInventory(entity)
      } catch (e: Exception) {
        if (e !is LuaException) {
          Plethora.log.error("Error getting inventory for RangedInventoryWrapper", e)
        }

        null
      }

      return inv
    }

  val inv: Container
    get() = safeInv ?: throw IllegalStateException("The inventory could not be provided")

  abstract fun provideInventory(entity: T): Container?
}
