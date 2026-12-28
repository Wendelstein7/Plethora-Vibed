package wendelstein7.plethora.gameplay.modules.glasses.objects.object3d

import dan200.computercraft.api.lua.IArguments
import wendelstein7.plethora.api.IWorldLocation
import wendelstein7.plethora.api.method.ArgumentExt.getVec3dNullable
import wendelstein7.plethora.api.method.BasicMethod
import wendelstein7.plethora.api.method.ContextKeys.ORIGIN
import wendelstein7.plethora.api.method.FutureMethodResult
import wendelstein7.plethora.api.method.IUnbakedContext
import wendelstein7.plethora.core.ContextHelpers
import wendelstein7.plethora.gameplay.modules.glasses.objects.BaseObject
import wendelstein7.plethora.gameplay.modules.glasses.objects.ObjectGroup.Group3d
import wendelstein7.plethora.gameplay.modules.glasses.objects.ObjectRegistry.ORIGIN_3D
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.resources.Identifier
import net.minecraft.world.phys.Vec3
import net.minecraft.world.level.Level

class ObjectRoot3d(
  id: Int,
  parent: Int
) : BaseObject(id, parent, ORIGIN_3D), Group3d {
  var origin: Vec3 = Vec3.ZERO
    private set
  var worldKey: Identifier = Level.OVERWORLD.identifier()
    private set

  fun recenter(world: Level, origin: Vec3) {
    val worldKey = world.dimension().identifier()

    if (origin != this.origin || worldKey != this.worldKey) {
      this.origin = origin
      this.worldKey = worldKey
      setDirty()
    }
  }

  override fun readInitial(buf: FriendlyByteBuf) {
    origin = Vec3.STREAM_CODEC.decode(buf)
    worldKey = buf.readIdentifier()
  }

  override fun writeInitial(buf: FriendlyByteBuf) {
    // Unlike the other objects this is a position in the world. Floats are too imprecise when far from the centre.
    Vec3.STREAM_CODEC.encode(buf, origin)
    buf.writeIdentifier(worldKey)
  }


  companion object {
    val RECENTER = BasicMethod.of(
      "recenter", "function([offsetX:number, offsetY:number, offsetZ:number]) -- Move this origin to your current " +
                    "position, plus an offset.",
      { unbaked, args -> recenter(unbaked, args) }, false
    )
    private fun recenter(unbaked: IUnbakedContext<ObjectRoot3d>, args: IArguments): FutureMethodResult {
      val ctx = unbaked.bake()
      val location: IWorldLocation = ctx.getContext(ORIGIN, IWorldLocation::class.java)
      val offset = args.getVec3dNullable(0) ?: Vec3.ZERO
      val target = ContextHelpers.safeFromTarget(unbaked)
      target.recenter(location.world, location.loc.add(offset))
      return FutureMethodResult.empty()
    }
  }
}
