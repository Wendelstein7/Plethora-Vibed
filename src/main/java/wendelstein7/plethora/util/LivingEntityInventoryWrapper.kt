package wendelstein7.plethora.util

import dan200.computercraft.api.lua.LuaException
import wendelstein7.plethora.Plethora
import wendelstein7.plethora.api.reference.IReference
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.Container

abstract class LivingEntityInventoryWrapper<T : LivingEntity>(
  private val entityReference: IReference<T>
) {
  /** The owner of this inventory. Throws a [LuaException] if they're not there. */
  val entity: T
    get() = entityReference.get()

  val safeInv: Container?
    get() {
      val inv = try {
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
