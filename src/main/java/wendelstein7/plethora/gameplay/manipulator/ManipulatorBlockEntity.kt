package wendelstein7.plethora.gameplay.manipulator

import com.mojang.authlib.GameProfile
import wendelstein7.plethora.api.IPlayerOwnable
import wendelstein7.plethora.api.module.ModuleHandlers
import wendelstein7.plethora.core.executor.TaskRunner
import wendelstein7.plethora.gameplay.BaseBlockEntity
import wendelstein7.plethora.gameplay.manipulator.ManipulatorBlock.Companion.BOX_EXPAND
import wendelstein7.plethora.gameplay.manipulator.ManipulatorBlock.Companion.OFFSET
import wendelstein7.plethora.util.Helpers
import wendelstein7.plethora.util.PlayerHelpers
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionHand
import net.minecraft.resources.Identifier
import net.minecraft.world.ContainerHelper
import net.minecraft.world.Containers
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput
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

  private val moduleData = mutableMapOf<Identifier, CompoundTag>()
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

  fun getModuleData(id: Identifier): CompoundTag = moduleData[id]
    ?: CompoundTag().also { moduleData[id] = it }

  fun markModuleDataDirty() {
    setChanged()
    val world = level ?: return
    val pos = getBlockPos()
    val state = world.getBlockState(pos)
    world.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL)
  }

  override fun saveAdditional(output: ValueOutput) {
    super.saveAdditional(output)

    // Manipulator type (Mark I, Mark II)
    output.putInt("type", manipulatorType.ordinal)

    // Serialise the owner of the manipulator, used for tracking who fired a laser etc.
    PlayerHelpers.writeProfile(output, profile)

    // Manipulator's stored modules
    ContainerHelper.saveAllItems(output, stacks)

    // Any additional data stored by the modules in the manipulator
    val data = CompoundTag()
    for ((key, value) in moduleData) {
      if (!value.isEmpty) data.put(key.toString(), value.copy())
    }
    if (!data.isEmpty) output.store("data", CompoundTag.CODEC, data)
  }

  override fun loadAdditional(input: ValueInput) {
    super.loadAdditional(input)

    input.getInt("type").ifPresent { manipulatorType = ManipulatorType.entries[it and 1] }

    profile = PlayerHelpers.readProfile(input)

    stacks.clear()
    ContainerHelper.loadAllItems(input, stacks)
    stackHash = Helpers.hashStacks(stacks)

    moduleData.clear()
    input.read("data", CompoundTag.CODEC).ifPresent { data ->
      for (key in data.keySet()) {
        val id = Identifier.tryParse(key) ?: continue
        moduleData[id] = data.getCompoundOrEmpty(key)
      }
    }
  }

  override fun onUse(player: Player, hand: InteractionHand, hit: BlockHitResult): InteractionResult {
    if (!player.mayBuild()) return InteractionResult.PASS
    if (player.level().isClientSide()) return InteractionResult.SUCCESS
    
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
              .add(facing.opposite.unitVec3.scale(OFFSET))
            Containers.dropItemStack(world, offset.x, offset.y, offset.z, stack)
          }
          
          stacks[i] = ItemStack.EMPTY
          stackHash = Helpers.hashStacks(stacks)
          markForUpdate()
          
          return InteractionResult.SUCCESS
        } else if (stack.isEmpty && !heldStack.isEmpty && ModuleHandlers.get(heldStack) != null) {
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
    level?.let { Containers.dropContents(it, worldPosition, stacks) } // Will already filter out empty ItemStacks in spawn check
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
