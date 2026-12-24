package wendelstein7.plethora.gameplay.modules.introspection

import wendelstein7.plethora.api.method.FutureMethodResult
import wendelstein7.plethora.api.method.IUnbakedContext
import wendelstein7.plethora.api.module.IModuleContainer
import wendelstein7.plethora.api.module.SubtargetedModuleMethod
import wendelstein7.plethora.gameplay.registry.PlethoraModules.INTROSPECTION_M
import wendelstein7.plethora.gameplay.registry.PlethoraModules.SENSOR_M
import wendelstein7.plethora.integration.EntityIdentifier

object IntrospectionMethods {
  val GET_ID = SubtargetedModuleMethod.of(
    "getID", INTROSPECTION_M, EntityIdentifier::class.java,
    "function():string -- Get your UUID, or that of the player the module is bound to."
  ) { unbaked, _ -> getId(unbaked) }
  private fun getId(unbaked: IUnbakedContext<IModuleContainer>): FutureMethodResult {
    val entity = IntrospectionContextHelpers.getContext(unbaked).entity
    return FutureMethodResult.result(entity.id.toString())
  }

  val GET_NAME = SubtargetedModuleMethod.of(
    "getName", INTROSPECTION_M, EntityIdentifier::class.java,
    "function():string -- Get your name, or that of the player the module is bound to."
  ) { unbaked, _ -> getName(unbaked) }
  private fun getName(unbaked: IUnbakedContext<IModuleContainer>): FutureMethodResult {
    val entity = IntrospectionContextHelpers.getContext(unbaked).entity
    return FutureMethodResult.result(entity.name)
  }

  val GET_META_OWNER = SubtargetedModuleMethod.of(
    "getMetaOwner", setOf(INTROSPECTION_M, SENSOR_M), EntityIdentifier::class.java,
    "function():EntityMeta -- Get metadata about yourself, or the player the module is bound to."
  ) { unbaked, _ -> getMetaOwner(unbaked) }
  private fun getMetaOwner(unbaked: IUnbakedContext<IModuleContainer>): FutureMethodResult {
    val ctx = IntrospectionContextHelpers.getServerContext(unbaked)
    val entity = ctx.entity.getEntity(ctx.server)
    return FutureMethodResult.result(ctx.context.makePartialChild(entity).meta)
  }
}
