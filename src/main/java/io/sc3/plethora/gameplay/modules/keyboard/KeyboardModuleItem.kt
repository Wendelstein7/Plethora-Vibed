package io.sc3.plethora.gameplay.modules.keyboard

import dan200.computercraft.shared.computer.blocks.AbstractComputerBlockEntity
import dan200.computercraft.shared.network.container.ComputerContainerData
import dan200.computercraft.shared.platform.PlatformHelper
import io.sc3.library.ext.event
import io.sc3.plethora.api.method.IAttachable
import io.sc3.plethora.api.method.IContextBuilder
import io.sc3.plethora.api.module.IModuleAccess
import io.sc3.plethora.gameplay.modules.ModuleItem
import io.sc3.plethora.gameplay.registry.PlethoraModules
import io.sc3.plethora.mixin.computercraft.AbstractComputerBlockEntityAccessor
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResult.CONSUME
import net.minecraft.world.InteractionResult.PASS
import net.minecraft.world.InteractionHand
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.Vec3
import net.minecraft.world.level.Level
import kotlin.math.max

private const val REACH_RANGE = 32.0

class KeyboardModuleItem(settings: Properties) : ModuleItem("keyboard", settings) {
  override fun getModule(): ResourceLocation = PlethoraModules.KEYBOARD_M

  override fun useOn(ctx: UseOnContext): InteractionResult {
    if (ctx.level.isClientSide) return CONSUME

    val world = ctx.level as? ServerLevel ?: return CONSUME
    val player = ctx.player as? ServerPlayer ?: return CONSUME

    return useOnComputer(world, player, ctx.clickedPos, ctx.hand)
  }

  override fun use(world: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
    val stack = player.getItemInHand(hand)
    if (world.isClientSide) return InteractionResultHolder(PASS, stack)
    return InteractionResultHolder(useInAir(world, player, hand), stack)
  }

  private fun useInAir(world: Level, player: Player, hand: InteractionHand): InteractionResult {
    if (world !is ServerLevel || player !is ServerPlayer) {
      return CONSUME
    }

    // Long-distance reach: ray-cast up to 32 blocks away
    val hit = player.pick(REACH_RANGE, 0.0f, false) as? BlockHitResult ?: return PASS

    return useOnComputer(world, player, hit.blockPos, hand)
  }

  private fun useOnComputer(world: ServerLevel, player: ServerPlayer, pos: BlockPos, hand: InteractionHand): InteractionResult {
    val blockEntity = world.getBlockEntity(pos) as? AbstractComputerBlockEntity ?: return PASS
    val computer = blockEntity.serverComputer ?: return PASS
    val stack = player.getItemInHand(hand)

    // Check if the user has permission to use a keyboard here
    if (!canUseKeyboard(world, player, pos, blockEntity)) return PASS

    PlatformHelper.get().openMenu(player, blockEntity.name,
      KeyboardScreenHandlerFactory(computer, stack.hoverName, this, hand),
      ComputerContainerData(computer, stack)
    )

    return CONSUME // Don't play an animation
  }

  override fun getAdditionalContext(stack: ItemStack, access: IModuleAccess, builder: IContextBuilder) {
    super.getAdditionalContext(stack, access, builder)

    val player = access.owner as? ServerPlayer ?: return
    builder.addAttachable(object : IAttachable {
      override fun attach() {
        ServerKeyListener.add(player, access)
      }

      override fun detach() {
        ServerKeyListener.remove(player, access)
      }
    })
  }

  companion object {
    @JvmField
    val CAN_USE_KEYBOARD = event<(
      world: ServerLevel,
      player: Player,
      pos: BlockPos,
      blockEntity: AbstractComputerBlockEntity
    ) -> Boolean> { cb -> { world, player, pos, be -> cb.all{ it(world, player, pos, be) }}}

    @JvmStatic
    fun canUseKeyboard(world: ServerLevel, player: Player, pos: BlockPos,
                       blockEntity: AbstractComputerBlockEntity): Boolean {
      // canPlayerModifyAt: check the player can modify the world (spawn protection and ClaimKit should work here)
      // isUsable: check the player is alive and is within range. Command computers also check that the player has
      //           permission to use the computer.
      return world.mayInteract(player, pos) && isComputerUsableWithRange(player, blockEntity, REACH_RANGE)
        && CAN_USE_KEYBOARD.invoker().invoke(world, player, pos, blockEntity)
    }

    @JvmStatic
    private fun isComputerUsableWithRange(player: Player, blockEntity: AbstractComputerBlockEntity,
                                          maxRange: Double): Boolean {
      // Perform the same checks as CC's isUsable, but with a custom interaction range and without checking if the
      // block entity was removed (so we can use keyboards with moving turtles)
      // BlockEntityHelpers.isUsable: the base usable check
      // AbstractComputerBlockEntity: lootable locked check, BEH.isUsable
      // CommandComputerBlockEntity:  isCommandUsable, AbstractComputerBlockEntity.isUsable



      if (!blockEntity.family.checkUsable(player)) {
        return false
      }

      val lockCode = (blockEntity as AbstractComputerBlockEntityAccessor).lockCode
      val range = max(maxRange, PlatformHelper.get().getReachDistance(player))

      return RandomizableContainerBlockEntity.canUnlock(player, lockCode, blockEntity.displayName)
        && player.isAlive
        && player.commandSenderWorld == blockEntity.level
        && player.distanceToSqr(Vec3.atCenterOf(blockEntity.blockPos)) <= range * range
    }
  }
}
