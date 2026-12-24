package wendelstein7.plethora.gameplay.neural

import dan200.computercraft.core.computer.ComputerSide
import dan200.computercraft.shared.computer.core.ComputerFamily.ADVANCED
import dan200.computercraft.shared.computer.core.ServerComputer
import dan200.computercraft.shared.computer.core.TerminalSize
import wendelstein7.plethora.Plethora
import wendelstein7.plethora.core.executor.TaskRunner
import wendelstein7.plethora.gameplay.neural.NeuralComputerHandler.HEIGHT
import wendelstein7.plethora.gameplay.neural.NeuralComputerHandler.WIDTH
import wendelstein7.plethora.gameplay.neural.NeuralHelpers.BACK
import wendelstein7.plethora.gameplay.neural.NeuralHelpers.INV_SIZE
import wendelstein7.plethora.gameplay.neural.NeuralHelpers.PERIPHERAL_SIZE
import wendelstein7.plethora.gameplay.registry.ModDataComponents.MODULE_DATA
import wendelstein7.plethora.gameplay.registry.ModDataComponents.NEURAL_INVENTORY
import wendelstein7.plethora.util.Helpers
import net.minecraft.core.BlockPos
import net.minecraft.core.NonNullList
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.item.component.ItemContainerContents
import net.minecraft.world.phys.Vec3
import java.lang.ref.WeakReference

class NeuralComputer(
  world: ServerLevel,
  pos: Vec3,
  computerId: Int,
  label: String?
) : ServerComputer(
  world,
  BlockPos.containing(pos),
  properties(computerId, ADVANCED).label(label).terminalSize(TerminalSize(WIDTH, HEIGHT))
) {
  var entity: WeakReference<LivingEntity>? = null
    private set

  /** The position of the owner. Unlike the owner's own position, this may be read from the computer thread. */
  @Volatile
  var ownerPosition: Vec3 = pos
    private set

  /** The inventory that [stacks] was read from. */
  private var inventory: ItemContainerContents? = null
  private val stacks = NonNullList.withSize(INV_SIZE, ItemStack.EMPTY)

  @Volatile
  var moduleHash = 0
    private set

  private val moduleData: MutableMap<Identifier, CompoundTag> = HashMap()

  @Volatile
  private var moduleDataDirty = false

  val executor = TaskRunner()

  private val peripherals = arrayOfNulls<NeuralPocketAccess>(PERIPHERAL_SIZE)

  fun readModuleData(nbt: CompoundTag) {
    for (key in nbt.keySet()) {
      moduleData[Identifier.parse(key)] = nbt.getCompoundOrEmpty(key)
    }
  }

  fun getModuleData(id: Identifier): CompoundTag =
    moduleData.getOrPut(id) { CompoundTag() }

  fun markModuleDataDirty() {
    moduleDataDirty = true
  }

  /**
   * Update and sync peripherals
   *
   * @param owner The owner of the current peripherals
   * @param neuralStack The neural interface this computer belongs to
   * @return Whether [neuralStack] was changed
   */
  fun update(owner: LivingEntity, neuralStack: ItemStack): Boolean {
    val ownerChanged = entity?.get() !== owner
    if (ownerChanged) entity = if (owner.isAlive) WeakReference(owner) else null

    setPosition(owner.level() as ServerLevel, owner.blockPosition())
    ownerPosition = owner.position()

    // Sync changed slots
    val changed = readInventory(neuralStack)

    for (slot in 0 until PERIPHERAL_SIZE) {
      if (ownerChanged || changed[slot]) {
        try {
          updatePeripheral(slot)
        } catch (e: Exception) {
          Plethora.log.error("Failed to build peripheral for slot $slot", e)
        }
      }

      peripherals[slot]?.update()
    }

    // If the modules have changed.
    if (ownerChanged || (PERIPHERAL_SIZE until INV_SIZE).any { changed[it] }) {
      try {
        setPeripheral(ComputerSide.BACK, NeuralHelpers.buildModules(this, stacks, owner))
      } catch (e: Exception) {
        Plethora.log.error("Failed to build peripheral for modules", e)
      }
    }

    executor.update()

    if (!moduleDataDirty) return false
    moduleDataDirty = false

    val nbt = CompoundTag()
    for ((key, value) in moduleData) {
      if (!value.isEmpty) nbt.put(key.toString(), value.copy())
    }

    if (nbt.isEmpty) {
      neuralStack.remove(MODULE_DATA)
    } else {
      neuralStack.set(MODULE_DATA, CustomData.of(nbt))
    }
    return true
  }

  /** Update [stacks] from the neural interface's item, returning which slots have changed. */
  private fun readInventory(neuralStack: ItemStack): BooleanArray {
    val changed = BooleanArray(INV_SIZE)

    val newInventory = neuralStack.getOrDefault(NEURAL_INVENTORY, ItemContainerContents.EMPTY)
    if (newInventory === inventory) return changed
    inventory = newInventory

    val newStacks = NonNullList.withSize(INV_SIZE, ItemStack.EMPTY)
    newInventory.copyInto(newStacks)
    for (slot in 0 until INV_SIZE) {
      if (ItemStack.matches(stacks[slot], newStacks[slot])) continue
      stacks[slot] = newStacks[slot]
      changed[slot] = true
    }

    moduleHash = Helpers.hashStacks(stacks.subList(PERIPHERAL_SIZE, INV_SIZE))
    return changed
  }

  private fun updatePeripheral(slot: Int) {
    // The slots are in the same order as the sides, but without the back - which is used by the modules.
    val side = ComputerSide.valueOf(if (slot < BACK) slot else slot + 1)

    // Clear the old one first, so nothing is left behind if building the new one fails.
    peripherals[slot] = null
    setPeripheral(side, null)

    val upgrade = NeuralHelpers.getUpgrade(level.registryAccess(), stacks[slot]) ?: return
    val access = NeuralPocketAccess(this, side, upgrade)
    peripherals[slot] = access
    access.invalidatePeripheral()
  }
}
