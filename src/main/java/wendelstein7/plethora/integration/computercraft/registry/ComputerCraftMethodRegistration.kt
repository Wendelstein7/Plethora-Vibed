package wendelstein7.plethora.integration.computercraft.registry

import dan200.computercraft.api.ComputerCraftAPI
import wendelstein7.plethora.api.method.IMethod
import wendelstein7.plethora.api.method.IMethodRegistry
import wendelstein7.plethora.api.module.IModuleContainer
import wendelstein7.plethora.integration.computercraft.InventoryMethodsWrapper
import wendelstein7.plethora.integration.computercraft.method.TurtleKineticMethods
import net.minecraft.world.Container

object ComputerCraftMethodRegistration {
  @JvmStatic
  fun registerMethods(r: IMethodRegistry) {
    with (r) {
      // Modules
      moduleMethod("kinetic:use", TurtleKineticMethods.USE)
      moduleMethod("kinetic:swing", TurtleKineticMethods.SWING)

      // Container wrapper
      inventoryMethod("getSize", InventoryMethodsWrapper.GET_SIZE)
      inventoryMethod("list", InventoryMethodsWrapper.LIST)
      inventoryMethod("getItemDetail", InventoryMethodsWrapper.GET_ITEM_DETAIL)
      inventoryMethod("getItemLimit", InventoryMethodsWrapper.GET_ITEM_LIMIT)
      inventoryMethod("pushItems", InventoryMethodsWrapper.PUSH_ITEMS)
      inventoryMethod("pullItems", InventoryMethodsWrapper.PULL_ITEMS)
    }
  }

  private fun <T> IMethodRegistry.method(name: String, target: Class<T>, method: IMethod<T>) {
    registerMethod(ComputerCraftAPI.MOD_ID, name, target, method)
  }

  private fun IMethodRegistry.moduleMethod(name: String, method: IMethod<IModuleContainer>) {
    method(name, IModuleContainer::class.java, method)
  }

  private fun IMethodRegistry.inventoryMethod(name: String, method: IMethod<Container>) {
    method("inventory:$name", Container::class.java, method)
  }
}
