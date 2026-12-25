package wendelstein7.plethora.integration.vanilla.peripherals

import dan200.computercraft.api.lua.LuaException
import dan200.computercraft.api.peripheral.IPeripheral
import dan200.computercraft.api.peripheral.PeripheralLookup
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import wendelstein7.plethora.api.WorldLocation
import wendelstein7.plethora.api.method.ContextKeys
import wendelstein7.plethora.api.module.IModuleAccess
import wendelstein7.plethora.api.module.IModuleContainer
import wendelstein7.plethora.api.module.ModuleHandlers
import wendelstein7.plethora.api.module.SingletonModuleContainer
import wendelstein7.plethora.api.reference.ConstantReference
import wendelstein7.plethora.core.AttachableWrapperPeripheral
import wendelstein7.plethora.core.ContextFactory
import wendelstein7.plethora.api.method.IAttachable
import wendelstein7.plethora.core.RegisteredMethod
import wendelstein7.plethora.core.UnbakedContext
import wendelstein7.plethora.util.Tuple
import wendelstein7.plethora.core.MethodRegistry
import wendelstein7.plethora.core.executor.TaskRunner

/** Blocks which can be used as a module are also a peripheral when they are in the world, with the same methods. */
object BlockModulePeripheral {
  fun register() {
    PeripheralLookup.get().registerForBlocks(
      { world, pos, state, _, _ -> if (world is ServerLevel) getPeripheral(world, pos.immutable(), state.block) else null },
      Blocks.NOTE_BLOCK, Blocks.DAYLIGHT_DETECTOR
    )
  }

  private fun getPeripheral(world: ServerLevel, pos: BlockPos, block: Block): IPeripheral? {
    val handler = ModuleHandlers.get(block.asItem()) ?: return null
    val location = WorldLocation(world, pos)
    val container = SingletonModuleContainer(handler.module)
    val containerRef = object : ConstantReference<IModuleContainer> {
      override fun get(): IModuleContainer {
        if (!world.isLoaded(pos) || !world.getBlockState(pos).`is`(block)) throw LuaException("The block is no longer there")
        return container
      }

      // This may be called from the computer thread, where we can't check the world
      override fun safeGet() = container
    }

    val factory = ContextFactory.of(container, containerRef)
      .withModules(container, containerRef)
      .addContext(ContextKeys.ORIGIN, location)
    handler.getAdditionalContext(ItemStack(block), Access(world, block, location, container), factory)

    val methods = MethodRegistry.instance.getMethodsPaired(factory.baked)
    return BlockPeripheral(world, pos, handler.module.toString(), block, methods, factory.attachments)
  }

  private class BlockPeripheral(
    private val world: ServerLevel, private val pos: BlockPos, name: String, block: Block,
    methods: Tuple<List<RegisteredMethod<*>>, List<UnbakedContext<*>>>, attachments: Collection<IAttachable>
  ) : AttachableWrapperPeripheral(name, block, methods, TaskRunner.SHARED, attachments) {
    // This is what CC uses to check whether a peripheral has changed. A turtle can turn from one block to another one of
    // the same kind.
    override fun equals(other: IPeripheral?) =
      super.equals(other) && other is BlockPeripheral && world === other.world && pos == other.pos
  }

  /** These modules neither have data nor events. */
  private class Access(
    private val world: ServerLevel, private val block: Block, private val location: WorldLocation,
    private val container: IModuleContainer
  ) : IModuleAccess {
    override fun getOwner() = block
    override fun getLocation() = location
    override fun getContainer() = container
    override fun getData() = CompoundTag()
    override fun getServer() = world.server
    override fun markDataDirty() {}
    override fun queueEvent(event: String, vararg args: Any?) {}
  }
}
