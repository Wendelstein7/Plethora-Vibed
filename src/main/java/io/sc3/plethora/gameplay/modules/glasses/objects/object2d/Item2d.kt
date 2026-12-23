package io.sc3.plethora.gameplay.modules.glasses.objects.object2d

import com.mojang.blaze3d.platform.GlStateManager
import com.mojang.blaze3d.systems.RenderSystem
import io.sc3.plethora.gameplay.modules.glasses.canvas.CanvasClient
import io.sc3.plethora.gameplay.modules.glasses.objects.BaseObject
import io.sc3.plethora.gameplay.modules.glasses.objects.ItemObject
import io.sc3.plethora.gameplay.modules.glasses.objects.ObjectRegistry.ITEM_2D
import io.sc3.plethora.gameplay.modules.glasses.objects.Scalable
import io.sc3.plethora.util.ByteBufUtils
import io.sc3.plethora.util.DirtyingProperty
import io.sc3.plethora.util.Vec2d
import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation

class Item2d(
  id: Int,
  parent: Int
) : BaseObject(id, parent, ITEM_2D), Scalable, ItemObject, Positionable2d {
  override var position by DirtyingProperty(Vec2d.ZERO!!)
  override var scale by DirtyingProperty(1f)

  private var stack: ItemStack? = null
  override var item by DirtyingProperty(Items.STONE!!) { _, _, _ -> stack = null }
  // TODO: Damage?

  override fun writeInitial(buf: FriendlyByteBuf) {
    ByteBufUtils.writeVec2d(buf, position)
    buf.writeFloat(scale)
    buf.writeUtf(BuiltInRegistries.ITEM.getKey(item).toString())
  }

  override fun readInitial(buf: FriendlyByteBuf) {
    position = ByteBufUtils.readVec2d(buf)
    scale = buf.readFloat()

    val name = ResourceLocation(buf.readUtf())
    item = BuiltInRegistries.ITEM[name]
  }

  @Environment(EnvType.CLIENT)
  override fun draw(canvas: CanvasClient, ctx: GuiGraphics, consumers: MultiBufferSource?) {
    val matrices = ctx.pose()
    matrices.pushPose()

    matrices.translate(position.x(), position.y(), 0.0)
    matrices.scale(scale, scale, 1f)

    // RenderSystem.enableRescaleNormal();
    // RenderSystem.enableAlpha();
    RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f)
    RenderSystem.enableDepthTest()
    RenderSystem.enableBlend()
    RenderSystem.blendFuncSeparate(
      GlStateManager.SourceFactor.SRC_ALPHA,
      GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
      GlStateManager.SourceFactor.ONE,
      GlStateManager.DestFactor.ZERO
    )

    if (stack == null) stack = ItemStack(item)

    val renderStack = RenderSystem.getModelViewStack()
    renderStack.pushPose()
    // renderStack.loadIdentity();
    renderStack.mulPoseMatrix(matrices.last().pose())
    RenderSystem.applyModelViewMatrix()

    matrices.pushPose()
    ctx.renderItem(stack, 0, 0)
    matrices.popPose()

    renderStack.popPose()
    RenderSystem.applyModelViewMatrix()
    RenderSystem.enableBlend()

    matrices.popPose()
  }
}
