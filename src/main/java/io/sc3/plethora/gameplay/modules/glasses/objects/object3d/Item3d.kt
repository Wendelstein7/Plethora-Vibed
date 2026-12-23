package io.sc3.plethora.gameplay.modules.glasses.objects.object3d

import com.mojang.blaze3d.systems.RenderSystem
import io.sc3.plethora.gameplay.modules.glasses.canvas.CanvasClient
import io.sc3.plethora.gameplay.modules.glasses.objects.BaseObject
import io.sc3.plethora.gameplay.modules.glasses.objects.ItemObject
import io.sc3.plethora.gameplay.modules.glasses.objects.ObjectRegistry.ITEM_3D
import io.sc3.plethora.gameplay.modules.glasses.objects.Scalable
import io.sc3.plethora.util.ByteBufUtils
import io.sc3.plethora.util.DirtyingProperty
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.LightTexture.FULL_BRIGHT
import net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY
import com.mojang.blaze3d.vertex.Tesselator
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.phys.Vec3

class Item3d(
  id: Int,
  parent: Int
) : BaseObject(id, parent, ITEM_3D), Scalable, Positionable3d, DepthTestable, ItemObject, Rotatable3d {
  override var position by DirtyingProperty(Vec3.ZERO!!)
  override var rotation: Vec3? by DirtyingProperty(Vec3.ZERO)
  override var hasDepthTest by DirtyingProperty(true)
  override var scale by DirtyingProperty(1f)

  private var stack: ItemStack? = null
  override var item by DirtyingProperty(Items.STONE!!) { _, _, _ -> stack = null }
  // TODO: Damage?

  override fun readInitial(buf: FriendlyByteBuf) {
    position = ByteBufUtils.readVec3d(buf)
    rotation = ByteBufUtils.readOptVec3d(buf)
    scale = buf.readFloat()

    val name = ResourceLocation(buf.readUtf())
    item = BuiltInRegistries.ITEM[name]

    hasDepthTest = buf.readBoolean()
  }

  override fun writeInitial(buf: FriendlyByteBuf) {
    ByteBufUtils.writeVec3d(buf, position)
    ByteBufUtils.writeOptVec3d(buf, rotation)
    buf.writeFloat(scale)
    buf.writeUtf(BuiltInRegistries.ITEM.getKey(item).toString())
    buf.writeBoolean(hasDepthTest)
  }

  override fun draw(canvas: CanvasClient, ctx: GuiGraphics, consumers: MultiBufferSource?) {
    val mc = Minecraft.getInstance()
    val itemRenderer = mc.itemRenderer

    val matrices = ctx.pose()
    matrices.pushPose()

    matrices.translate(position.x, position.y, position.z)
    matrices.scale(scale, scale, scale)
    applyRotation(ctx, true)

    val buffer = Tesselator.getInstance().builder
    val immediate = MultiBufferSource.immediate(buffer)

    if (hasDepthTest) {
      RenderSystem.enableDepthTest()
    } else {
      RenderSystem.disableDepthTest()
    }

    val stack = stack ?: ItemStack(item).also { stack = it }
    itemRenderer.renderStatic(stack, ItemDisplayContext.NONE, FULL_BRIGHT, NO_OVERLAY, matrices,
      immediate, mc.level, 0)

    immediate.endBatch()

    matrices.popPose()
  }
}
