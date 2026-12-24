package wendelstein7.plethora.gameplay.modules.glasses.canvas

import dan200.computercraft.api.lua.IArguments
import wendelstein7.plethora.api.method.ArgumentExt.getItem
import wendelstein7.plethora.api.method.ArgumentExt.getVec3d
import wendelstein7.plethora.api.method.ArgumentExt.getVec3dTable
import wendelstein7.plethora.api.method.BasicMethod
import wendelstein7.plethora.api.method.FutureMethodResult
import wendelstein7.plethora.api.method.IUnbakedContext
import wendelstein7.plethora.gameplay.modules.glasses.GlassesMethodsHelpers.getContext
import wendelstein7.plethora.gameplay.modules.glasses.objects.DEFAULT_COLOUR
import wendelstein7.plethora.gameplay.modules.glasses.objects.ObjectGroup.Group3d
import wendelstein7.plethora.gameplay.modules.glasses.objects.ObjectGroup.Origin3d
import wendelstein7.plethora.gameplay.modules.glasses.objects.object3d.Box3d
import wendelstein7.plethora.gameplay.modules.glasses.objects.object3d.Item3d
import wendelstein7.plethora.gameplay.modules.glasses.objects.object3d.ObjectFrame3d
import wendelstein7.plethora.gameplay.modules.glasses.objects.object3d.ObjectRoot3d
import net.minecraft.world.phys.Vec3

object Canvas3dMethods {
  val CREATE = BasicMethod.of(
    "create", "function([offset:table]):Origin3d -- Create a new origin to put 3D objects in, relative to your " +
                "current position.",
    { unbaked, args -> create(unbaked, args) }, false
  )
  private fun create(unbaked: IUnbakedContext<Origin3d>, args: IArguments): FutureMethodResult {
    val ctx = getContext(unbaked, Origin3d::class.java)
    val group = ctx.target
    val canvas = ctx.canvas
    val location = ctx.location

    val offset = if (args.count() > 0) args.getVec3dTable(0) else Vec3.ZERO

    val root = ObjectRoot3d(canvas.newObjectId(), group.id)
    root.recenter(location.world, location.loc.add(offset))

    canvas.add(root)
    return FutureMethodResult.result(ctx.context.makeChild(root, canvas.reference(root)).`object`)
  }

  val ADD_FRAME = BasicMethod.of(
    "addFrame", "function(position:table):Frame3d -- Create a new frame, which shows 2D objects in the world.",
    { unbaked, args -> addFrame(unbaked, args) }, false
  )
  private fun addFrame(unbaked: IUnbakedContext<Group3d>, args: IArguments): FutureMethodResult {
    val ctx = getContext(unbaked, Group3d::class.java)
    val group = ctx.target
    val canvas = ctx.canvas

    val pos = args.getVec3dTable(0)

    val frame = ObjectFrame3d(canvas.newObjectId(), group.id)
    frame.position = pos

    canvas.add(frame)
    return FutureMethodResult.result(ctx.context.makeChild(frame, canvas.reference(frame)).`object`)
  }

  val ADD_BOX = BasicMethod.of(
    "addBox", "function(x:number, y:number, z:number[, width:number, height:number, depth:number][, " +
                "colour:integer]):Box3d -- Create a new box.",
    { unbaked, args -> addBox(unbaked, args) }, false
  )
  private fun addBox(unbaked: IUnbakedContext<Group3d>, args: IArguments): FutureMethodResult {
    val ctx = getContext(unbaked, Group3d::class.java)
    val group = ctx.target
    val canvas = ctx.canvas

    val pos = args.getVec3d(0)
    val colour = args.optInt(if (args.count() <= 4) 3 else 6, DEFAULT_COLOUR.toInt())
    val size = if (args.count() <= 4) Vec3(1.0, 1.0, 1.0) else args.getVec3d(3)

    val box = Box3d(canvas.newObjectId(), group.id)
    box.position = pos
    box.size = size
    box.colour = colour

    canvas.add(box)
    return FutureMethodResult.result(ctx.context.makeChild(box, canvas.reference(box)).`object`)
  }

  // TODO: addLine

  val ADD_ITEM = BasicMethod.of(
    "addItem", "function(position:table, item:string[, scale:number]):Item3d -- Create a new item model.",
    { unbaked, args -> addItem(unbaked, args) }, false
  )
  private fun addItem(unbaked: IUnbakedContext<Group3d>, args: IArguments): FutureMethodResult {
    val ctx = getContext(unbaked, Group3d::class.java)
    val group = ctx.target
    val canvas = ctx.canvas

    val pos = args.getVec3dTable(0)
    val item = args.getItem(1)
    val scale = args.optDouble(2, 1.0).toFloat()

    val model = Item3d(canvas.newObjectId(), group.id)
    model.position = pos
    model.scale = scale
    model.item = item

    canvas.add(model)
    return FutureMethodResult.result(ctx.context.makeChild(model, canvas.reference(model)).`object`)
  }
}
