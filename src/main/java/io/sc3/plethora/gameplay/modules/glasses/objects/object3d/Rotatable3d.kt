package io.sc3.plethora.gameplay.modules.glasses.objects.object3d

import dan200.computercraft.api.lua.IArguments
import io.sc3.plethora.api.method.ArgumentExt.getVec3dNullable
import io.sc3.plethora.api.method.BasicMethod
import io.sc3.plethora.api.method.FutureMethodResult
import io.sc3.plethora.api.method.IUnbakedContext
import io.sc3.plethora.api.method.toResult
import io.sc3.plethora.core.ContextHelpers.safeFromTarget
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import com.mojang.math.Axis
import net.minecraft.world.phys.Vec3

interface Rotatable3d {
  var rotation: Vec3?

  fun applyRotation(ctx: GuiGraphics, flipPitch: Boolean) {
    val mc = Minecraft.getInstance()
    val matrices = ctx.pose()

    val rot = rotation
    if (rot == null) {
      val cam = mc.gameRenderer.mainCamera
      matrices.mulPose(Axis.YP.rotationDegrees(180 - cam.yRot))
      matrices.mulPose(Axis.XP.rotationDegrees(if (flipPitch) -cam.xRot else cam.xRot))
    } else {
      matrices.mulPose(Axis.XP.rotationDegrees(rot.x.toFloat()))
      matrices.mulPose(Axis.YP.rotationDegrees(rot.y.toFloat()))
      matrices.mulPose(Axis.ZP.rotationDegrees(rot.z.toFloat()))
    }
  }

  companion object {
    val GET_ROTATION = BasicMethod.of(
      "getRotation", "function():nil|number, number, number -- Get the rotation for this object, or nil if it faces the player.",
      { unbaked, _ -> getRotation(unbaked) }, false
    )
    private fun getRotation(unbaked: IUnbakedContext<Rotatable3d>) =
      safeFromTarget(unbaked).rotation.toResult()

    val SET_ROTATION = BasicMethod.of(
      "setRotation", "function([x:number, y:number, z:number]) -- Set the rotation for this object, passing nothing if it should face the player.",
      { unbaked, args -> setRotation(unbaked, args) }, false
    )
    private fun setRotation(unbaked: IUnbakedContext<Rotatable3d>, args: IArguments): FutureMethodResult {
      safeFromTarget(unbaked).rotation = args.getVec3dNullable(0)
      return FutureMethodResult.empty()
    }
  }
}
