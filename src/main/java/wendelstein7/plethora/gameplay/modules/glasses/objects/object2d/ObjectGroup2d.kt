package wendelstein7.plethora.gameplay.modules.glasses.objects.object2d

import wendelstein7.plethora.gameplay.modules.glasses.objects.BaseObject
import wendelstein7.plethora.gameplay.modules.glasses.objects.ObjectGroup.Group2d
import wendelstein7.plethora.gameplay.modules.glasses.objects.ObjectRegistry.GROUP_2D
import wendelstein7.plethora.util.ByteBufUtils
import wendelstein7.plethora.util.DirtyingProperty
import wendelstein7.plethora.util.Vec2d
import net.minecraft.network.FriendlyByteBuf
import javax.annotation.Nonnull

class ObjectGroup2d(
  id: Int,
  parent: Int
) : BaseObject(id, parent, GROUP_2D), Group2d, Positionable2d {
  override var position by DirtyingProperty(Vec2d.ZERO!!)

  override fun writeInitial(@Nonnull buf: FriendlyByteBuf) {
    ByteBufUtils.writeVec2d(buf, position)
  }

  override fun readInitial(@Nonnull buf: FriendlyByteBuf) {
    position = ByteBufUtils.readVec2d(buf)
  }
}
