package wendelstein7.plethora.gameplay.modules.glasses.objects.object2d

import wendelstein7.plethora.gameplay.modules.glasses.objects.BaseObject
import wendelstein7.plethora.gameplay.modules.glasses.objects.ItemObject
import wendelstein7.plethora.gameplay.modules.glasses.objects.ObjectRegistry.ITEM_2D
import wendelstein7.plethora.gameplay.modules.glasses.objects.Scalable
import wendelstein7.plethora.util.ByteBufUtils
import wendelstein7.plethora.util.DirtyingProperty
import wendelstein7.plethora.util.Vec2d
import net.minecraft.world.item.Items
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.Identifier

class Item2d(
  id: Int,
  parent: Int
) : BaseObject(id, parent, ITEM_2D), Scalable, ItemObject, Positionable2d {
  override var position by DirtyingProperty(Vec2d.ZERO!!)
  override var scale by DirtyingProperty(1f)

  override var item by DirtyingProperty(Items.STONE!!)
  // TODO: Damage?

  override fun writeInitial(buf: FriendlyByteBuf) {
    ByteBufUtils.writeVec2d(buf, position)
    buf.writeFloat(scale)
    buf.writeUtf(BuiltInRegistries.ITEM.getKey(item).toString())
  }

  override fun readInitial(buf: FriendlyByteBuf) {
    position = ByteBufUtils.readVec2d(buf)
    scale = buf.readFloat()

    val name = Identifier.parse(buf.readUtf())
    item = BuiltInRegistries.ITEM.getValue(name)
  }
}
