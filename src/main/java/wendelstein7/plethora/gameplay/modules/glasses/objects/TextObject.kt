package wendelstein7.plethora.gameplay.modules.glasses.objects

import dan200.computercraft.api.lua.IArguments
import wendelstein7.plethora.api.method.ArgumentExt.assertStringLength
import wendelstein7.plethora.api.method.BasicMethod
import wendelstein7.plethora.api.method.FutureMethodResult
import wendelstein7.plethora.api.method.IUnbakedContext
import wendelstein7.plethora.core.ContextHelpers.safeFromTarget
import wendelstein7.plethora.gameplay.modules.glasses.GlassesMethodsHelpers.getContext
import wendelstein7.plethora.gameplay.modules.glasses.objects.BaseObject.Companion.weightOf
import wendelstein7.plethora.gameplay.modules.glasses.objects.object2d.Text2d

/**
 * An object which contains text.
 */
interface TextObject {
  var text: String
  var dropShadow: Boolean
  var lineHeight: Short

  companion object {
    val GET_TEXT = BasicMethod.of(
      "getText", "function():string -- Get the text of this object.",
      { unbaked, _ -> getText(unbaked) }, false
    )
    private fun getText(unbaked: IUnbakedContext<TextObject>) =
      FutureMethodResult.result(safeFromTarget(unbaked).text)

    val SET_TEXT = BasicMethod.of(
      "setText", "function(contents:string) -- Set the text of this object.",
      { unbaked, args -> setText(unbaked, args) }, false
    )
    private fun setText(unbaked: IUnbakedContext<TextObject>, args: IArguments): FutureMethodResult {
      val contents = args.assertStringLength(0, 0, Text2d.MAX_LENGTH)
      val ctx = getContext(unbaked, TextObject::class.java)
      ctx.canvas.resize(ctx.target as BaseObject, weightOf(contents.length))
      ctx.target.text = contents
      return FutureMethodResult.empty()
    }

    val SET_SHADOW = BasicMethod.of(
      "setShadow", "function(shadow:boolean) -- Set whether the text has a shadow.",
      { unbaked, args -> setShadow(unbaked, args) }, false
    )
    private fun setShadow(unbaked: IUnbakedContext<TextObject>, args: IArguments): FutureMethodResult {
      safeFromTarget(unbaked).dropShadow = args.getBoolean(0)
      return FutureMethodResult.empty()
    }

    val HAS_SHADOW = BasicMethod.of(
      "hasShadow", "function():boolean -- Check whether the text has a shadow.",
      { unbaked, _ -> hasShadow(unbaked) }, false
    )
    private fun hasShadow(unbaked: IUnbakedContext<TextObject>) =
      FutureMethodResult.result(safeFromTarget(unbaked).dropShadow)

    val GET_LINE_HEIGHT = BasicMethod.of(
      "getLineHeight", "function():integer -- Get the distance between two lines of text.",
      { unbaked, _ -> getLineHeight(unbaked) }, false
    )
    private fun getLineHeight(unbaked: IUnbakedContext<TextObject>) =
      FutureMethodResult.result(safeFromTarget(unbaked).lineHeight)

    val SET_LINE_HEIGHT = BasicMethod.of(
      "setLineHeight", "function(height:integer) -- Set the distance between two lines of text.",
      { unbaked, args -> setLineHeight(unbaked, args) }, false
    )
    private fun setLineHeight(unbaked: IUnbakedContext<TextObject>, args: IArguments): FutureMethodResult {
      safeFromTarget(unbaked).lineHeight = args.getInt(0).toShort()
      return FutureMethodResult.empty()
    }
  }
}
