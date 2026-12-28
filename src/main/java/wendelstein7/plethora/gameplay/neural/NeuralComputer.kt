package wendelstein7.plethora.gameplay.neural

import dan200.computercraft.api.pocket.IPocketUpgrade
import dan200.computercraft.core.computer.ComputerSide
import dan200.computercraft.impl.UpgradeData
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
import wendelstein7.plethora.gameplay.registry.ModDataComponents.NEURAL_UPGRADE_DATA
import wendelstein7.plethora.util.Helpers
import net.minecraft.core.BlockPos
import net.minecraft.core.NonNullList
import net.minecraft.core.component.DataComponentPatch
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.item.component.ItemContainerContents
import net.minecraft.world.phys.Vec3
import java.lang.ref.WeakReference
import java.util.concurrent.ConcurrentHashMap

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

  /** The neural interface this computer belongs to, as of the last update. */
  private var neuralStack = ItemStack.EMPTY

  /** The inventory that [stacks] was read from. */
  private var inventory: ItemContainerContents? = null
  private val stacks = NonNullList.withSize(INV_SIZE, ItemStack.EMPTY)

  @Volatile
  var moduleHash = 0
    private set

  private val moduleData: MutableMap<Identifier, CompoundTag> = ConcurrentHashMap()

  @Volatile
  private var moduleDataDirty = false

  val executor = TaskRunner()

  private val peripherals = arrayOfNulls<NeuralPocketAccess>(PERIPHERAL_SIZE)

  fun readModuleData(nbt: CompoundTag) {
    for (key in nbt.keySet()) {
      // This is part of the item, so it can contain anything. An error would crash the server every time it is ticked.
      val id = Identifier.tryParse(key) ?: continue
      moduleData[id] = nbt.getCompoundOrEmpty(key)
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

    this.neuralStack = neuralStack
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

  /** The slots are in the same order as the sides, but without the back - which is used by the modules. */
  private fun getSide(slot: Int) = ComputerSide.valueOf(if (slot < BACK) slot else slot + 1)

  private fun updatePeripheral(slot: Int) {
    val side = getSide(slot)

    // Clear the old one first, so nothing is left behind if building the new one fails.
    peripherals[slot] = null
    setPeripheral(side, null)

    val upgrade = NeuralHelpers.getUpgrade(level.registryAccess(), stacks[slot]) ?: return
    val data = neuralStack.get(NEURAL_UPGRADE_DATA)?.get(slot) ?: DataComponentPatch.EMPTY
    val access = NeuralPocketAccess(this, slot, side, UpgradeData.of(upgrade.upgradeHolder, upgrade.item, data))
    peripherals[slot] = access
    access.invalidatePeripheral()
  }

  fun hasUpgrade(slot: Int, access: NeuralPocketAccess) = peripherals[slot] === access

  /** Get the neural interface, or throw an error if it is no longer worn. */
  fun requireStack(): ItemStack {
    check(level.server.isSameThread) { "Must be called from the main thread" }
    val owner = entity?.get()
    check(owner != null && NeuralHelpers.getStack(owner).orElse(null) === neuralStack) { "Neural interface is not active" }
    return neuralStack
  }

  /** Save the item and data of an upgrade after it has changed these, or remove the upgrade if it is null. */
  fun saveUpgrade(slot: Int, upgrade: UpgradeData<IPocketUpgrade>?) {
    val neuralStack = requireStack()

    // Others may have changed the inventory since we last read it, so only touch our own slot.
    val current = neuralStack.getOrDefault(NEURAL_INVENTORY, ItemContainerContents.EMPTY)
    val items = NonNullList.withSize(INV_SIZE, ItemStack.EMPTY)
    current.copyInto(items)
    check(ItemStack.matches(items[slot], stacks[slot])) { "Upgrade is no longer present" }

    val item = upgrade?.item?.create() ?: ItemStack.EMPTY
    if (!ItemStack.matches(item, stacks[slot])) {
      items[slot] = item
      stacks[slot] = item.copy()
      val contents = ItemContainerContents.fromItems(items)
      if (inventory === current) inventory = contents
      neuralStack.set(NEURAL_INVENTORY, contents)
    }

    val data = neuralStack.getOrDefault(NEURAL_UPGRADE_DATA, emptyMap()) - slot +
      if (upgrade == null || upgrade.data.isEmpty) emptyMap() else mapOf(slot to upgrade.data)
    if (data.isEmpty()) neuralStack.remove(NEURAL_UPGRADE_DATA) else neuralStack.set(NEURAL_UPGRADE_DATA, data)

    entity?.get()?.let(NeuralHelpers::getSlot)?.ifPresent { it.setChanged() }
  }

  fun removeUpgrade(slot: Int) {
    saveUpgrade(slot, null)
    peripherals[slot] = null
    setPeripheral(getSide(slot), null)
  }
}
