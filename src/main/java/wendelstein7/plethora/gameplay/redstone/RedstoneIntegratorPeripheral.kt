package wendelstein7.plethora.gameplay.redstone

import dan200.computercraft.api.lua.IArguments
import dan200.computercraft.api.lua.LuaException
import dan200.computercraft.api.lua.LuaFunction
import dan200.computercraft.api.peripheral.IComputerAccess
import dan200.computercraft.api.peripheral.IPeripheral
import wendelstein7.plethora.api.method.LuaDoc
import wendelstein7.plethora.api.method.ArgumentExt.assertIntBetween
import net.minecraft.core.Direction

class RedstoneIntegratorPeripheral(private val be: RedstoneIntegratorBlockEntity) : IPeripheral {
  override fun getType() = "redstone_integrator"

  @LuaDoc("function():string[] -- Get the names of all sides.")
  @LuaFunction
  fun getSides(): Array<String> =
    Direction.entries.map { it.name }.toTypedArray()

  @LuaDoc("function(side:string, on:boolean) -- Turn the redstone signal of a side on (at full strength) or off.")
  @LuaFunction
  fun setOutput(args: IArguments) {
    val side = args.getSideIndex(0)
    val power = if (args.getBoolean(1)) 15.toByte() else 0
    be.outputs[side] = power
    be.enqueueOutputTick()
  }

  @LuaDoc("function(side:string):boolean -- Check whether the integrator gives a redstone signal on a side.")
  @LuaFunction
  fun getOutput(args: IArguments): Boolean {
    val side = args.getSideIndex(0)
    return be.outputs[side] > 0
  }

  @LuaDoc("function(side:string):boolean -- Check whether a side receives a redstone signal.")
  @LuaFunction
  fun getInput(args: IArguments): Boolean {
    val side = args.getSideIndex(0)
    return be.inputs[side] > 0
  }

  @LuaDoc("function(side:string, colours:integer) -- Set the bundled cable signal of a side.")
  @LuaFunction
  fun setBundledOutput(args: IArguments) {
    val side = args.getSideIndex(0)
    val power = args.getInt(1)
    be.bundledOutputs[side] = power
    be.enqueueOutputTick()
  }

  @LuaDoc("function(side:string):integer -- Get the bundled cable signal that the integrator gives on a side.")
  @LuaFunction
  fun getBundledOutput(args: IArguments): Int {
    val side = args.getSideIndex(0)
    return be.bundledOutputs[side]
  }

  @LuaDoc("function(side:string):integer -- Get the bundled cable signal a side receives.")
  @LuaFunction
  fun getBundledInput(args: IArguments): Int {
    val side = args.getSideIndex(0)
    return be.bundledInputs[side]
  }

  @LuaDoc(
    "function(side:string, colours:integer):boolean -- Check whether a side receives all of the given " +
      "colours of a bundled cable signal."
  )
  @LuaFunction
  fun testBundledInput(args: IArguments): Boolean {
    val side = args.getSideIndex(0)
    val power = args.getInt(1)
    return be.bundledInputs[side] and power == power
  }

  @LuaDoc("function(side:string, strength:integer) -- Set the strength of the redstone signal of a side.")
  @LuaFunction("setAnalogOutput", "setAnalogueOutput")
  fun setAnalogOutput(args: IArguments) {
    val side = args.getSideIndex(0)
    val power = args.assertIntBetween(1, 0, 15, "Power out of range (%s)")
    be.outputs[side] = power.toByte()
    be.enqueueOutputTick()
  }

  @LuaDoc("function(side:string):integer -- Get the strength of the redstone signal that the integrator gives on a side.")
  @LuaFunction("getAnalogOutput", "getAnalogueOutput")
  fun getAnalogOutput(args: IArguments): Int {
    val side = args.getSideIndex(0)
    return be.outputs[side].toInt()
  }

  @LuaDoc("function(side:string):integer -- Get the strength of the redstone signal a side receives.")
  @LuaFunction("getAnalogInput", "getAnalogueInput")
  fun getAnalogInput(args: IArguments): Int {
    val side = args.getSideIndex(0)
    return be.inputs[side].toInt()
  }

  override fun attach(computer: IComputerAccess) {
    be.computers.add(computer)
  }

  override fun detach(computer: IComputerAccess) {
    be.computers.remove(computer)
  }

  override fun equals(other: IPeripheral?): Boolean {
    return this === other
  }

  private fun IArguments.getSide(index: Int): Direction =
    when (val value = getString(index).lowercase()) {
      "bottom" -> Direction.DOWN
      "top" -> Direction.UP
      else -> Direction.byName(value) ?: throw LuaException("Bad name '$value' for argument ${index + 1}")
    }

  private fun IArguments.getSideIndex(index: Int): Int =
    getSide(index).ordinal
}
