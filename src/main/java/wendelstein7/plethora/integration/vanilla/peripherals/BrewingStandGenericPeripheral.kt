package wendelstein7.plethora.integration.vanilla.peripherals

import dan200.computercraft.api.lua.LuaFunction
import dan200.computercraft.api.lua.MethodResult
import dan200.computercraft.api.peripheral.GenericPeripheral
import wendelstein7.plethora.api.method.LuaDoc
import net.minecraft.resources.Identifier
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity

object BrewingStandGenericPeripheral : GenericPeripheral {
  override fun id() = Identifier.parse("brewing_stand").toString()

  @LuaDoc("function():integer -- Get how many ticks are left until the potions are done.")
  @LuaFunction(mainThread = true)
  @JvmStatic
  fun getBrewTime(brewingStand: BrewingStandBlockEntity): MethodResult =
    MethodResult.of(brewingStand.brewTime)
}
