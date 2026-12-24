package wendelstein7.plethora.test

import dan200.computercraft.api.lua.LuaFunction
import dan200.computercraft.api.peripheral.IPeripheral
import dan200.computercraft.api.pocket.AbstractPocketUpgrade
import dan200.computercraft.api.pocket.IPocketAccess
import dan200.computercraft.api.pocket.IPocketUpgrade
import dan200.computercraft.api.upgrades.MutableUpgradeHandle
import dan200.computercraft.api.upgrades.UpgradeType
import net.minecraft.core.Registry
import net.minecraft.core.component.DataComponentPatch
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.Ingredient
import wendelstein7.plethora.Plethora

/** A pocket upgrade (a book) which remembers a note, can rename its own item, and can use itself up. */
object TestUpgrade : AbstractPocketUpgrade("upgrade.plethora-test.notebook", Ingredient.of(Items.BOOK)) {
  private val TYPE: UpgradeType<TestUpgrade> = UpgradeType.simple(this)

  fun register() {
    @Suppress("UNCHECKED_CAST")
    val registry = BuiltInRegistries.REGISTRY.getValue(IPocketUpgrade.typeRegistry().identifier()) as Registry<UpgradeType<out IPocketUpgrade>>
    Registry.register(registry, Identifier.fromNamespaceAndPath("plethora-test", "notebook"), TYPE)
    Plethora.config.neuralInterface.peripheralItemIds.add("minecraft:book")
  }

  override fun getType() = TYPE
  override fun createPeripheral(access: IPocketAccess): IPeripheral = Notebook(access)

  class Notebook(private val access: IPocketAccess) : IPeripheral {
    private val handle: MutableUpgradeHandle<IPocketUpgrade> get() = access.upgrade ?: throw IllegalStateException("No upgrade")

    override fun getType() = "notebook"
    override fun equals(other: IPeripheral?) = this === other

    // We are only interested in the data being kept, so use any component which has text
    @LuaFunction(mainThread = true)
    fun read(): String? = handle.get(DataComponents.CUSTOM_NAME)?.string

    @LuaFunction(mainThread = true)
    fun write(note: String) {
      handle.data = DataComponentPatch.builder().set(DataComponents.CUSTOM_NAME, Component.literal(note)).build()
    }

    @LuaFunction(mainThread = true)
    fun rename(name: String) {
      handle.setItem(ItemStack(Items.BOOK).also { it.set(DataComponents.CUSTOM_NAME, Component.literal(name)) })
    }

    @LuaFunction(mainThread = true)
    fun useUp() = handle.remove()
  }
}
