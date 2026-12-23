package io.sc3.plethora.integration.vanilla.peripherals

import dan200.computercraft.api.lua.LuaFunction
import dan200.computercraft.api.lua.MethodResult
import dan200.computercraft.api.peripheral.GenericPeripheral
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity
import net.minecraft.resources.ResourceLocation

object FurnaceGenericPeripheral : GenericPeripheral {
  override fun id() = ResourceLocation("furnace").toString()

  @LuaFunction(mainThread = true)
  @JvmStatic
  fun getRemainingBurnTime(furnace: AbstractFurnaceBlockEntity): MethodResult =
    MethodResult.of(furnace.litTime)

  @LuaFunction(mainThread = true)
  @JvmStatic
  fun getBurnTime(furnace: AbstractFurnaceBlockEntity): MethodResult =
    MethodResult.of(furnace.litDuration)

  @LuaFunction(mainThread = true)
  @JvmStatic
  fun getCookTime(furnace: AbstractFurnaceBlockEntity): MethodResult =
    MethodResult.of(furnace.cookingProgress)
}
