package wendelstein7.plethora.gameplay.modules.glasses.objects

import dan200.computercraft.api.lua.IArguments
import wendelstein7.plethora.api.method.BasicMethod
import wendelstein7.plethora.api.method.FutureMethodResult
import wendelstein7.plethora.api.method.IUnbakedContext
import wendelstein7.plethora.core.ContextHelpers.safeFromTarget

const val DEFAULT_COLOUR = 0xFFFFFFFFL

/**
 * An object which can be coloured.
 */
interface Colourable {
  var colour: Int

  companion object {
    val GET_COLOUR = BasicMethod.of(
      "getColour", "function():integer -- Get the colour of this object.",
      { unbaked, _ -> getColour(unbaked) }, false
    )
    val GET_COLOR = BasicMethod.alias(GET_COLOUR, "getColor")
    private fun getColour(unbaked: IUnbakedContext<Colourable>) =
      FutureMethodResult.result(safeFromTarget(unbaked).colour.toLong() and 0xFFFFFFFFL)

    val SET_COLOUR = BasicMethod.of(
      "setColour", "function(colour:integer) or function(r:integer, g:integer, b:integer[, alpha:integer]) -- Set " +
                     "the colour of this object.",
      { unbaked, args -> setColour(unbaked, args) }, false
    )
    val SET_COLOR = BasicMethod.alias(SET_COLOUR, "setColor")
    private fun setColour(unbaked: IUnbakedContext<Colourable>?, args: IArguments): FutureMethodResult {
      val obj = safeFromTarget(unbaked)
      when (args.count()) {
        1 -> obj.colour = args.getInt(0)
        3 -> {
          val r = args.getInt(0) and 0xFF
          val g = args.getInt(1) and 0xFF
          val b = args.getInt(2) and 0xFF
          obj.colour = r shl 24 or (g shl 16) or (b shl 8) or (obj.colour and 0xFF)
        }
        else -> {
          val r = args.getInt(0) and 0xFF
          val g = args.getInt(1) and 0xFF
          val b = args.getInt(2) and 0xFF
          val a = args.getInt(3) and 0xFF
          obj.colour = r shl 24 or (g shl 16) or (b shl 8) or a
        }
      }
      return FutureMethodResult.empty()
    }

    val GET_ALPHA = BasicMethod.of(
      "getAlpha", "function():integer -- Get the alpha (opacity) of this object.",
      { unbaked, _ -> getAlpha(unbaked) }, false
    )
    private fun getAlpha(unbaked: IUnbakedContext<Colourable>) =
      FutureMethodResult.result(safeFromTarget(unbaked).colour and 0xFF)

    val SET_ALPHA = BasicMethod.of(
      "setAlpha", "function(alpha:integer) -- Set the alpha (opacity) of this object, leaving the rest of its " +
                    "colour as it is.",
      { unbaked, args -> setAlpha(unbaked, args) }, false
    )
    private fun setAlpha(unbaked: IUnbakedContext<Colourable>, args: IArguments): FutureMethodResult {
      val obj = safeFromTarget(unbaked)
      obj.colour = obj.colour and 0xFF.inv() or (args.getInt(0) and 0xFF)
      return FutureMethodResult.empty()
    }
  }
}
