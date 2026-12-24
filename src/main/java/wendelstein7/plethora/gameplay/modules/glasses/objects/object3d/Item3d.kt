package wendelstein7.plethora.gameplay.modules.glasses.objects.object3d

import wendelstein7.plethora.gameplay.modules.glasses.objects.BaseObject
import wendelstein7.plethora.gameplay.modules.glasses.objects.ItemObject
import wendelstein7.plethora.gameplay.modules.glasses.objects.ObjectRegistry.ITEM_3D
import wendelstein7.plethora.gameplay.modules.glasses.objects.Scalable
import wendelstein7.plethora.util.ByteBufUtils
import wendelstein7.plethora.util.DirtyingProperty
import net.minecraft.world.item.Items
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.Identifier
import net.minecraft.world.phys.Vec3

class Item3d(
  id: Int,
  parent: Int
) : BaseObject(id, parent, ITEM_3D), Scalable, Positionable3d, DepthTestable, ItemObject, Rotatable3d {
  override var position by DirtyingProperty(Vec3.ZERO!!)
  override var rotation: Vec3? by DirtyingProperty(Vec3.ZERO)
  override var hasDepthTest by DirtyingProperty(true)
  override var scale by DirtyingProperty(1f)

  override var item by DirtyingProperty(Items.STONE!!)
  // TODO: Damage?

  override fun readInitial(buf: FriendlyByteBuf) {
    position = ByteBufUtils.readVec3d(buf)
    rotation = ByteBufUtils.readOptVec3d(buf)
    scale = buf.readFloat()

    val name = Identifier.parse(buf.readUtf())
    item = BuiltInRegistries.ITEM.getValue(name)

    hasDepthTest = buf.readBoolean()
  }

  override fun writeInitial(buf: FriendlyByteBuf) {
    ByteBufUtils.writeVec3d(buf, position)
    ByteBufUtils.writeOptVec3d(buf, rotation)
    buf.writeFloat(scale)
    buf.writeUtf(BuiltInRegistries.ITEM.getKey(item).toString())
    buf.writeBoolean(hasDepthTest)
  }
}
