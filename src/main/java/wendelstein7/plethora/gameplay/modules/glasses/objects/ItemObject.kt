package wendelstein7.plethora.gameplay.modules.glasses.objects

import dan200.computercraft.api.lua.IArguments
import wendelstein7.plethora.api.method.ArgumentExt.getItem
import wendelstein7.plethora.api.method.BasicMethod
import wendelstein7.plethora.api.method.FutureMethodResult
import wendelstein7.plethora.api.method.IUnbakedContext
import wendelstein7.plethora.core.ContextHelpers.safeFromTarget
import net.minecraft.world.item.Item
import net.minecraft.core.registries.BuiltInRegistries

/**
 * An object which contains an item.
 */
interface ItemObject {
  var item: Item

  companion object {
    val GET_ITEM = BasicMethod.of(
      "getItem", "function():string -- Get the name of the item which is shown.",
      { unbaked, _ -> getItem(unbaked) }, false
    )
    private fun getItem(unbaked: IUnbakedContext<ItemObject>): FutureMethodResult {
      val item = safeFromTarget(unbaked).item
      val id = BuiltInRegistries.ITEM.getKey(item)
      return FutureMethodResult.result(id.toString())
    }

    val SET_ITEM = BasicMethod.of(
      "setItem", "function(item:string) -- Set the item to show.",
      { unbaked, args -> setItem(unbaked, args) }, false
    )
    private fun setItem(unbaked: IUnbakedContext<ItemObject>, args: IArguments): FutureMethodResult {
      safeFromTarget(unbaked).item = args.getItem(0)
      return FutureMethodResult.empty()
    }
  }
}
