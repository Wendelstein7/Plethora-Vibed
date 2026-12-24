package wendelstein7.plethora.gameplay.manipulator

import wendelstein7.plethora.gameplay.BaseBlockWithEntity
import wendelstein7.plethora.gameplay.manipulator.ManipulatorType.MARK_1
import wendelstein7.plethora.gameplay.registry.Registration.ModBlockEntities.MANIPULATOR_MARK_1
import wendelstein7.plethora.gameplay.registry.Registration.ModBlockEntities.MANIPULATOR_MARK_2
import wendelstein7.plethora.util.PlayerHelpers
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.EnumProperty
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level

class ManipulatorBlock(settings: Properties, val type: ManipulatorType) : BaseBlockWithEntity(settings) {
  init {
    registerDefaultState(stateDefinition.any()
      .setValue(FACING, Direction.DOWN))
  }

  override fun createBlockStateDefinition(properties: StateDefinition.Builder<Block, BlockState>) {
    properties.add(FACING)
  }

  override fun getStateForPlacement(ctx: BlockPlaceContext): BlockState = defaultBlockState()
    .setValue(FACING, ctx.clickedFace.opposite)

  override fun newBlockEntity(pos: BlockPos, state: BlockState) = ManipulatorBlockEntity(
    if (type == MARK_1) MANIPULATOR_MARK_1 else MANIPULATOR_MARK_2,
    pos,
    state,
    type
  )

  override fun setPlacedBy(world: Level, pos: BlockPos, state: BlockState, placer: LivingEntity?, itemStack: ItemStack) {
    super.setPlacedBy(world, pos, state, placer, itemStack)
    val be = world.getBlockEntity(pos)
    if (be is ManipulatorBlockEntity) {
      be.owningProfile = placer?.let(PlayerHelpers::getProfile)
    }
  }

  override fun getShape(state: BlockState, world: BlockGetter, pos: BlockPos, context: CollisionContext) =
    when (state.getValue(FACING)) {
      Direction.DOWN  -> DOWN_SHAPE
      Direction.UP    -> UP_SHAPE
      Direction.NORTH -> NORTH_SHAPE
      Direction.SOUTH -> SOUTH_SHAPE
      Direction.WEST  -> WEST_SHAPE
      Direction.EAST  -> EAST_SHAPE
    }

  override fun <T : BlockEntity> getTicker(
    world: Level,
    state: BlockState,
    type: BlockEntityType<T>
  ) : BlockEntityTicker<T>? {
    if (world.isClientSide()) return null
    val be = if (this.type == MARK_1) MANIPULATOR_MARK_1 else MANIPULATOR_MARK_2
    return createTickerHelper(type, be, ManipulatorBlockEntity::tick)
  }

  companion object {
    @JvmField
    val FACING: EnumProperty<Direction> = BlockStateProperties.FACING

    const val OFFSET     = 10.0 / 16.0
    const val PIX        = 1 / 16.0
    const val BOX_EXPAND = 0.002

    private val DOWN_SHAPE  = box(0.0, 0.0, 0.0, 16.0, 10.0, 16.0)
    private val UP_SHAPE    = box(0.0, 6.0, 0.0, 16.0, 16.0, 16.0)
    private val NORTH_SHAPE = box(0.0, 0.0, 0.0, 16.0, 16.0, 10.0)
    private val SOUTH_SHAPE = box(0.0, 0.0, 6.0, 16.0, 16.0, 16.0)
    private val WEST_SHAPE  = box(0.0, 0.0, 0.0, 10.0, 16.0, 16.0)
    private val EAST_SHAPE  = box(6.0, 0.0, 0.0, 16.0, 16.0, 16.0)
  }
}
