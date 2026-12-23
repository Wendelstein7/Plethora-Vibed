package io.sc3.plethora.gameplay.modules.glasses.objects.object3d

import dan200.computercraft.api.lua.IArguments
import io.sc3.plethora.api.IWorldLocation
import io.sc3.plethora.api.method.ArgumentExt.getVec3dNullable
import io.sc3.plethora.api.method.BasicMethod
import io.sc3.plethora.api.method.ContextKeys.ORIGIN
import io.sc3.plethora.api.method.FutureMethodResult
import io.sc3.plethora.api.method.IUnbakedContext
import io.sc3.plethora.core.ContextHelpers
import io.sc3.plethora.gameplay.modules.glasses.canvas.CanvasClient
import io.sc3.plethora.gameplay.modules.glasses.objects.BaseObject
import io.sc3.plethora.gameplay.modules.glasses.objects.ObjectGroup.Group3d
import io.sc3.plethora.gameplay.modules.glasses.objects.ObjectRegistry.ORIGIN_3D
import io.sc3.plethora.util.ByteBufUtils
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.phys.Vec3
import net.minecraft.world.level.Level

class ObjectRoot3d(
  id: Int,
  parent: Int
) : BaseObject(id, parent, ORIGIN_3D), Group3d {
  private var origin: Vec3 = Vec3.ZERO
  private var worldKey = ResourceLocation("minecraft", "overworld")

  fun recenter(world: Level, origin: Vec3) {
    val worldKey = world.dimension().location()

    if (origin != this.origin || worldKey != this.worldKey) {
      this.origin = origin
      this.worldKey = worldKey
      setDirty()
    }
  }

  override fun readInitial(buf: FriendlyByteBuf) {
    origin = ByteBufUtils.readVec3d(buf)
    worldKey = buf.readResourceLocation()
  }

  override fun writeInitial(buf: FriendlyByteBuf) {
    ByteBufUtils.writeVec3d(buf, origin)
    buf.writeResourceLocation(worldKey)
  }

  override fun draw(canvas: CanvasClient, ctx: GuiGraphics, consumers: MultiBufferSource?) {
    val children = canvas.getChildren(id) ?: return

    val matrices = ctx.pose()
    val mc = Minecraft.getInstance()
    val entity = mc.cameraEntity ?: return
    if (entity.level()?.dimension()?.location() != worldKey) return

    // TODO: Determine a better way of handling this.
    val view = mc.gameRenderer.mainCamera.position
    val distance = mc.gameRenderer.renderDistance
    if (origin.distanceToSqr(view.x, view.y, view.z) > distance * distance) return

    matrices.pushPose()

    // TODO: View bobbing
    matrices.translate(-view.x + origin.x, -view.y + origin.y, -view.z + origin.z)

    canvas.drawChildren(children.iterator(), ctx, consumers)

    matrices.popPose()
  }

  companion object {
    val RECENTER = BasicMethod.of(
      "recenter", "function([offsetX: number, offsetY: number, offsetZ: number]) -- Recenter this canvas relative to the current position.",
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
