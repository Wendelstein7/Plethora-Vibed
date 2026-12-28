package wendelstein7.plethora.gameplay.modules.sensor

import dan200.computercraft.api.lua.IArguments
import dan200.computercraft.api.lua.LuaException
import wendelstein7.plethora.api.IWorldLocation
import wendelstein7.plethora.api.method.ContextKeys
import wendelstein7.plethora.api.method.FutureMethodResult
import wendelstein7.plethora.api.method.IContext
import wendelstein7.plethora.api.method.IUnbakedContext
import wendelstein7.plethora.api.module.IModuleContainer
import wendelstein7.plethora.api.module.SubtargetedModuleMethod
import wendelstein7.plethora.api.reference.Reference
import wendelstein7.plethora.core.ContextHelpers
import wendelstein7.plethora.gameplay.modules.RangeInfo
import wendelstein7.plethora.gameplay.modules.sensor.SensorHelpers.defaultPredicate
import wendelstein7.plethora.gameplay.modules.sensor.SensorHelpers.findEntityByName
import wendelstein7.plethora.gameplay.modules.sensor.SensorHelpers.findEntityByUuid
import wendelstein7.plethora.gameplay.modules.sensor.SensorHelpers.getBox
import wendelstein7.plethora.gameplay.registry.PlethoraModules.SENSOR_M
import wendelstein7.plethora.integration.vanilla.meta.entity.EntityMeta.getBasicProperties
import net.minecraft.world.entity.Entity
import java.util.*

object SensorMethods {
  val SENSE = SubtargetedModuleMethod.of(
    "sense", SENSOR_M, IWorldLocation::class.java,
    "function():ScannedEntity[] -- Get all entities nearby.",
    ::sense
  )
  private fun sense(unbaked: IUnbakedContext<IModuleContainer>, args: IArguments): FutureMethodResult {
    val ctx = getContext(unbaked)
    return ctx.context.costHandler.await(ctx.range.bulkCost.toDouble()) {
      // We may have waited for energy, so the module can be gone or somewhere else by now
      val (_, loc, range) = getContext(unbaked)
      val entities = loc.world.getEntitiesOfClass(
        Entity::class.java,
        getBox(loc.pos, range.range.toDouble()),
        defaultPredicate
      )

      FutureMethodResult.result(entities.stream()
        .map { e -> getBasicProperties(e, loc) }
        .toList())
    }
  }

  val GET_META_BY_ID = SubtargetedModuleMethod.of(
    "getMetaByID", SENSOR_M, IWorldLocation::class.java,
    "function(id:string):EntityMeta|nil -- Get metadata about a nearby entity, by its UUID.",
    ::getMetaById
  )
  private fun getMetaById(unbaked: IUnbakedContext<IModuleContainer>, args: IArguments): FutureMethodResult {
    val ctx = getContext(unbaked)
    val radius = ctx.range.range

    val uuid = try {
      UUID.fromString(args.getString(0))
    } catch (e: IllegalArgumentException) {
      throw LuaException("Invalid UUID")
    }

    val entity = findEntityByUuid(ctx.loc, radius.toDouble(), uuid)
      ?: return FutureMethodResult.empty()

    return FutureMethodResult.result(ctx.context.makeChild(
      entity,
      Reference.bounded(entity, ctx.loc, radius)
    ).meta)
  }

  val GET_META_BY_NAME = SubtargetedModuleMethod.of(
    "getMetaByName", SENSOR_M, IWorldLocation::class.java,
    "function(name:string):EntityMeta|nil -- Get metadata about a nearby entity, by its name.",
    ::getMetaByName
  )
  private fun getMetaByName(unbaked: IUnbakedContext<IModuleContainer>, args: IArguments): FutureMethodResult {
    val ctx = getContext(unbaked)
    val radius = ctx.range.range

    val entity = findEntityByName(ctx.loc, radius.toDouble(), args.getString(0))
      ?: return FutureMethodResult.empty()

    return FutureMethodResult.result(ctx.context.makeChild(
      entity,
      Reference.bounded(entity, ctx.loc, radius)
    ).meta)
  }

  private fun getContext(unbaked: IUnbakedContext<IModuleContainer>): SensorMethodContext {
    val ctx = unbaked.bake()
    val loc = ContextHelpers.fromContext(ctx, IWorldLocation::class.java, ContextKeys.ORIGIN)
    val range = ContextHelpers.fromContext(ctx, RangeInfo::class.java, SENSOR_M)
    return SensorMethodContext(ctx, loc!!, range!!)
  }

  @JvmRecord
  private data class SensorMethodContext(
    val context: IContext<IModuleContainer>,
    val loc: IWorldLocation,
    val range: RangeInfo
  )
}
