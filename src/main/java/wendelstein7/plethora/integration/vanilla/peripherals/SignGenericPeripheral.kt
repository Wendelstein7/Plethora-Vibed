package wendelstein7.plethora.integration.vanilla.peripherals

import dan200.computercraft.api.lua.IArguments
import dan200.computercraft.api.lua.LuaException
import dan200.computercraft.api.lua.LuaFunction
import dan200.computercraft.api.lua.MethodResult
import dan200.computercraft.api.peripheral.GenericPeripheral
import wendelstein7.plethora.api.method.LuaDoc
import wendelstein7.plethora.integration.vanilla.meta.blockentity.lines
import wendelstein7.plethora.integration.vanilla.meta.blockentity.withMessages
import java.nio.charset.StandardCharsets
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.SignBlockEntity
import net.minecraft.world.level.block.entity.SignTextSlot

object SignGenericPeripheral : GenericPeripheral {
  override fun id() = Identifier.parse("sign").toString()

  @LuaDoc("function():string[] -- Get all lines of text: four on the front, and then four on the back.")
  @LuaFunction(mainThread = true)
  @JvmStatic
  fun getSignText(sign: SignBlockEntity): MethodResult =
    MethodResult.of(sign.lines)

  @LuaDoc("function(lines...:string) -- Set all lines of text: four on the front, and then four on the back.")
  @LuaFunction(mainThread = true)
  @JvmStatic
  fun setSignText(sign: SignBlockEntity, args: IArguments) {
    val lines = (0 until 8).map {
      val line = args.optUtf8String(it) ?: ""
      // This may seem rather large, but it is possible to get quite large when using very narrow letters.
      if (line.length > 384) {
        throw LuaException("Expected length <= 384 for argument (${it + 1}), got ${line.length}")
      }

      Component.literal(line)
    }

    // calls updateListeners and markDirty twice
    sign.updateText({ it.withMessages(lines.subList(0, 4)) }, SignTextSlot.FRONT)
    sign.updateText({ it.withMessages(lines.subList(4, 8)) }, SignTextSlot.BACK)

    val world = sign.level ?: return
    val pos = sign.blockPos
    val state = world.getBlockState(pos)
    world.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL)
  }

  private fun IArguments.optUtf8String(index: Int): String? {
    val buf = optBytes(index).orElse(null) ?: return null
    return StandardCharsets.UTF_8.decode(buf).toString()
  }
}
