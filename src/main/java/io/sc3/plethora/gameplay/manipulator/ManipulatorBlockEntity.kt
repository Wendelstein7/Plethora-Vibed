package io.sc3.plethora.gameplay.manipulator

import com.mojang.authlib.GameProfile
import io.sc3.plethora.api.IPlayerOwnable
import io.sc3.plethora.api.module.IModuleHandler
import io.sc3.plethora.core.executor.TaskRunner
import io.sc3.plethora.gameplay.BaseBlockEntity
import io.sc3.plethora.gameplay.manipulator.ManipulatorBlock.Companion.BOX_EXPAND
import io.sc3.plethora.gameplay.manipulator.ManipulatorBlock.Companion.OFFSET
import io.sc3.plethora.util.Helpers
import io.sc3.plethora.util.PlayerHelpers
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionHand
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.Containers
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.phys.Vec3
import net.minecraft.world.level.Level

class ManipulatorBlockEntity(
  type: BlockEntityType<*>,
  pos: BlockPos,
  state: BlockState,
  initialType: ManipulatorType
) : BaseBlockEntity(type, pos, state), IPlayerOwnable {
  var manipulatorType: ManipulatorType = initialType
    set(value) {
      stacks = value.defaultStacks()
      field = value
    }

  private val moduleData = mutableMapOf<ResourceLocation, CompoundTag>()
  private var stacks = manipulatorType.defaultStacks()
  var stackHash = 0
    private set

  private var profile: GameProfile? = null

  val runner = TaskRunner()

  // Lazily loaded render options
  private var offset = -1f
  private var rotation = 0f

  val facing: Direction
    get() {
      val state = level!!.getBlockState(getBlockPos())
      return if (state.block is ManipulatorBlock) {
        state.getValue(ManipulatorBlock.FACING)
      } else {
        Direction.DOWN
      }
    }

  fun getStack(slot: Int) = stacks[slot]

  fun getModuleData(id: ResourceLocation): CompoundTag = moduleData[id]
    ?: CompoundTag().also { moduleData[id] = it }

  fun markModuleDataDirty() {
    setChanged()
    val world = level ?: return
    val pos = getBlockPos()
    val state = world.getBlockState(pos)
    world.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL)
  }

  override fun load(nbt: CompoundTag) {
    super.load(nbt)
    readDescription(nbt)
  }

  override fun saveAdditional(nbt: CompoundTag) {
    super.saveAdditional(nbt)
    writeDescription(nbt)
  }

  override fun writeDescription(nbt: CompoundTag) {
    super.writeDescription(nbt)

    // Manipulator type (Mark I, Mark II)
    nbt.putInt("type", manipulatorType.ordinal)

    // Serialise the owner of the manipulator, used for tracking who fired a laser etc.
    PlayerHelpers.writeProfile(nbt, profile)

    // Manipulator's stored modules
    for (i in stacks.indices) {
      val stack = stacks[i]
      if (!stack.isEmpty) {
        nbt.put("stack$i", stack.save(CompoundTag()))
      } else {
        nbt.remove("stack$i")
      }
    }

    // Any additional data stored by the modules in the manipulator
    if (moduleData.isEmpty()) {
      nbt.remove("data")
    } else {
      val data = CompoundTag()
      for ((key, value) in moduleData) {
        data.put(key.toString(), value)
      }
    }
  }

  override fun readDescription(nbt: CompoundTag) {
    super.readDescription(nbt)

    if (nbt.contains("type", Tag.TAG_INT.toInt())) {
      val meta = nbt.getInt("type")
      manipulatorType = ManipulatorType.entries[meta and 1]
    }

    profile = PlayerHelpers.readProfile(nbt)
    for (i in stacks.indices) {
      stacks[i] = if (nbt.contains("stack$i")) {
        ItemStack.of(nbt.getCompound("stack$i"))
      } else {
        ItemStack.EMPTY
      }
    }

    stackHash = Helpers.hashStacks(stacks)

    val data = nbt.getCompound("data")
    for (key in data.allKeys) {
      moduleData[ResourceLocation(key)] = data.getCompound(key)
    }
  }

  override fun onUse(player: Player, hand: InteractionHand, hit: BlockHitResult): InteractionResult {
    if (!player.mayBuild()) return InteractionResult.PASS
    if (player.commandSenderWorld.isClientSide) return InteractionResult.SUCCESS
    
    val world = level ?: return InteractionResult.SUCCESS
    val blockPos = getBlockPos()
    val hitPos = hit.location.subtract(Vec3.atLowerCornerOf(blockPos))
    
    val heldStack = player.getItemInHand(hand)
    val boxes = manipulatorType.boxesFor(facing.opposite)

    boxes.forEachIndexed { i, box ->
      if (box.inflate(BOX_EXPAND).contains(hitPos)) {
        val stack = stacks[i]

        if (heldStack.isEmpty && !stack.isEmpty) {
          // Remove a module from the manipulator
          if (!player.isCreative) {
            val offset = Vec3.atLowerCornerOf(worldPosition)
              .add(Vec3(facing.opposite.step()).scale(OFFSET))
            Containers.dropItemStack(world, offset.x, offset.y, offset.z, stack)
          }
          
          stacks[i] = ItemStack.EMPTY
          stackHash = Helpers.hashStacks(stacks)
          markForUpdate()
          
          return InteractionResult.SUCCESS
        } else if (stack.isEmpty && !heldStack.isEmpty && heldStack.item is IModuleHandler) {
          // Insert a module into the manipulator
          stacks[i] = heldStack.copy()
          stacks[i].count = 1
          stackHash = Helpers.hashStacks(stacks)
          
          if (!player.isCreative) {
            heldStack.shrink(1)
            // TODO: Sufficient to just decrement without setting the inventory stack to empty? Should be.
          }
          
          markForUpdate()
          
          return InteractionResult.SUCCESS
        }
      }
    }
    
    return InteractionResult.PASS
  }

  override fun unload() {
    super.unload()
    runner.reset() // TODO: Verify this is sufficient, survives clearRemoved, etc
  }

  override fun broken() {
    super.broken()
    Containers.dropContents(level, worldPosition, stacks) // Will already filter out empty ItemStacks in spawn check
    stacks.clear()
    stackHash = 0
  }

  fun incrementRotation(tickDelta: Float): Float {
    if (offset < 0) offset = (Helpers.RANDOM.nextDouble() * 360).toFloat()
    rotation += tickDelta
    return rotation + offset
  }

  override fun getOwningProfile() = profile

  fun setOwningProfile(profile: GameProfile?) {
    this.profile = profile
  }

  companion object {
    fun tick(world: Level, pos: BlockPos, state: BlockState, be: ManipulatorBlockEntity) {
      be.runner.update()
    }
  }
}
