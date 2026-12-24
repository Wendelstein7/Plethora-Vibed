package wendelstein7.plethora.integration

import dan200.computercraft.api.lua.IArguments
import dan200.computercraft.api.lua.LuaException
import wendelstein7.plethora.api.method.BasicMethod
import wendelstein7.plethora.api.method.FutureMethodResult
import wendelstein7.plethora.api.method.IMethodCollection
import wendelstein7.plethora.api.method.IUnbakedContext
import wendelstein7.plethora.api.module.BasicModuleContainer
import wendelstein7.plethora.api.module.IModuleContainer
import net.minecraft.resources.Identifier

object CoreMethods {
  val LIST_MODULES = BasicMethod.of(
    "listModules", "function():string[] -- Get the modules which are available."
  ) { unbaked, _ -> listModules(unbaked) }
  private fun listModules(unbaked: IUnbakedContext<IModuleContainer>): FutureMethodResult {
    val container = unbaked.bake().target
    val modules = container.modules
      .mapIndexed { i, module -> i + 1 to module.toString() }
      .toMap()
    return FutureMethodResult.result(modules)
  }

  val HAS_MODULE = BasicMethod.of(
    "hasModule", "function(module:string):boolean -- Check whether a module is available.",
    ::hasModule
  )
  private fun hasModule(unbaked: IUnbakedContext<IModuleContainer>, args: IArguments): FutureMethodResult {
    val container = unbaked.bake().target
    val module = Identifier.tryParse(args.getString(0))
    return FutureMethodResult.result(module != null && container.hasModule(module))
  }

  val FILTER_MODULES = BasicMethod.of(
    "filterModules", "function(names...:string):table|nil -- Get a copy of this object with only the methods of " +
                       "these modules.",
    ::filterModules
  )
  private fun filterModules(unbaked: IUnbakedContext<IModuleContainer>, args: IArguments): FutureMethodResult {
    val context = unbaked.bake()
    val oldModules = context.target.modules
    val newModules = mutableSetOf<Identifier>()

    for (i in 0 until args.count()) {
      val module = Identifier.tryParse(args.getString(i))
      if (module != null && oldModules.contains(module)) newModules.add(module)
    }

    if (newModules.isEmpty()) {
      return FutureMethodResult.result(null)
    }

    val obj = context
      .makeChildId(BasicModuleContainer(newModules))
      .getObject()

    return FutureMethodResult.result(if (obj.methodNames.isEmpty()) null else obj)
  }

  val GET_DOCS = BasicMethod.of(
    "getDocs", "function([name:string]):string|table -- Get the description of a method, or a table with those of all " +
      "methods.",
    ::getDocs
  )
  private fun getDocs(unbaked: IUnbakedContext<IMethodCollection>, args: IArguments): FutureMethodResult {
    val methodCollection = unbaked.bake().target
    val name = args.optString(0, null)

    return if (name == null) {
      FutureMethodResult.result(methodCollection.methods()
        .associate { it.name to it.docString })
    } else {
      FutureMethodResult.result(methodCollection.methods()
        .firstOrNull { it.name == name }
        ?.docString
        ?: throw LuaException("No such method"))
    }
  }
}
