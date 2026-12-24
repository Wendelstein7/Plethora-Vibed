package wendelstein7.plethora.integration.vanilla.peripherals

import dan200.computercraft.api.lua.LuaFunction
import dan200.computercraft.api.lua.MethodResult
import dan200.computercraft.api.peripheral.GenericPeripheral
import wendelstein7.plethora.api.method.LuaDoc
import net.minecraft.resources.Identifier
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity

object FurnaceGenericPeripheral : GenericPeripheral {
  override fun id() = Identifier.parse("furnace").toString()

  @LuaDoc("function():integer -- Get how many ticks the current fuel will keep burning.")
  @LuaFunction(mainThread = true)
  @JvmStatic
  fun getRemainingBurnTime(furnace: AbstractFurnaceBlockEntity): MethodResult =
    MethodResult.of(furnace.litTimeRemaining)

  @LuaDoc("function():integer -- Get how many ticks the current fuel burns in total.")
  @LuaFunction(mainThread = true)
  @JvmStatic
  fun getBurnTime(furnace: AbstractFurnaceBlockEntity): MethodResult =
    MethodResult.of(furnace.litTotalTime)

  @LuaDoc("function():integer -- Get how many ticks the current item has been cooking for.")
  @LuaFunction(mainThread = true)
  @JvmStatic
  fun getCookTime(furnace: AbstractFurnaceBlockEntity): MethodResult =
    MethodResult.of(furnace.cookingTimer)
}
