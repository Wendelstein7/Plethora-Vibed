package wendelstein7.plethora.gameplay.neural;

import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.peripheral.IDynamicPeripheral;
import dan200.computercraft.api.pocket.IPocketUpgrade;
import dan200.computercraft.impl.PocketUpgrades;
import dan200.computercraft.impl.UpgradeData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.resources.Identifier;
import wendelstein7.plethora.gameplay.modules.LevelableModuleItem;
import wendelstein7.plethora.util.Tuple;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import org.jetbrains.annotations.Nullable;
import wendelstein7.plethora.api.EntityWorldLocation;
import wendelstein7.plethora.api.IWorldLocation;
import wendelstein7.plethora.api.method.ContextKeys;
import wendelstein7.plethora.api.method.CostHelpers;
import wendelstein7.plethora.api.method.ICostHandler;
import wendelstein7.plethora.api.module.BasicModuleContainer;
import wendelstein7.plethora.api.module.IModuleAccess;
import wendelstein7.plethora.api.module.IModuleContainer;
import wendelstein7.plethora.api.module.IModuleHandler;
import wendelstein7.plethora.api.module.ModuleHandlers;
import wendelstein7.plethora.api.reference.ConstantReference;
import wendelstein7.plethora.api.reference.IReference;
import wendelstein7.plethora.core.*;
import wendelstein7.plethora.gameplay.modules.ModulePeripheral;
import wendelstein7.plethora.gameplay.registry.Registration;
import wendelstein7.plethora.integration.trinkets.TrinketsIntegration;

import javax.annotation.Nonnull;
import java.util.*;

import static wendelstein7.plethora.Plethora.config;
import static wendelstein7.plethora.api.reference.Reference.entity;

public class NeuralHelpers {
    public static final int MODULE_SIZE = 5;
    public static final int PERIPHERAL_SIZE = 5;

    public static final int INV_SIZE = MODULE_SIZE + PERIPHERAL_SIZE;

    public static final int BACK = 2;

    /**
     * Get the slot of the neural interface somebody is wearing. Only one of them is active, even when wearing several.
     * It can't be put on as a helmet when using Trinkets, but may still be there if that was only installed afterwards.
     */
    public static Optional<WornSlot> getSlot(LivingEntity entity) {
        WornSlot trinket = TrinketsIntegration.findWorn(entity, Registration.ModItems.NEURAL_INTERFACE);
        if (trinket != null) return Optional.of(trinket);

        // Mobs can have one on their head, such as by using commands, but only players can use it.
        if (!(entity instanceof Player player)) return Optional.empty();
        WornSlot helmet = new WornSlot.Helmet(player);
        return helmet.get().is(Registration.ModItems.NEURAL_INTERFACE) ? Optional.of(helmet) : Optional.empty();
    }

    public static Optional<ItemStack> getStack(LivingEntity entity) {
        return getSlot(entity).map(WornSlot::get).filter(stack -> !stack.isEmpty());
    }

    /** Get the pocket upgrade for an item, if there is one. */
    @Nullable
    public static UpgradeData<IPocketUpgrade> getUpgrade(HolderLookup.Provider registries, @Nonnull ItemStack stack) {
        return stack.isEmpty() ? null : PocketUpgrades.instance().get(registries, stack);
    }

    public static boolean isItemValid(HolderLookup.Provider registries, int slot, @Nonnull ItemStack stack) {
        if (stack.isEmpty()) return false;

        if (slot < PERIPHERAL_SIZE) {
            // Check if the item stack is a peripheral by checking if it is included in the allowed peripherals list and
            // is registered as a pocket computer upgrade. This may be made more extensible in the future.
            Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
            return getUpgrade(registries, stack) != null
                && config.neuralInterface.peripheralItemIds.contains(id.toString());
        } else {
            return ModuleHandlers.get(stack) != null;
        }
    }

    public static IDynamicPeripheral buildModules(final NeuralComputer computer,
                                                  final NonNullList<ItemStack> inventory, Entity owner) {
        final NonNullList<ItemStack> stacks = NonNullList.withSize(MODULE_SIZE, ItemStack.EMPTY);
        Set<Identifier> modules = new HashSet<>();
        List<Tuple<IModuleHandler, ItemStack>> moduleHandlers = new ArrayList<>();
        final int moduleHash = computer.getModuleHash();

        for (int i = 0; i < MODULE_SIZE; i++) {
            ItemStack stack = inventory.get(PERIPHERAL_SIZE + i);
            if (stack.isEmpty()) continue;

            stacks.set(i, stack = stack.copy());

            IModuleHandler moduleHandler = ModuleHandlers.get(stack);
            if (moduleHandler == null) continue;

            Identifier module = moduleHandler.getModule();
            // TODO: Check module blacklist

            modules.add(module);
            moduleHandlers.add(new Tuple<>(moduleHandler, stack));
        }

        if (modules.isEmpty()) return null;

        final IModuleContainer container = new BasicModuleContainer(modules);
        Map<Identifier, NeuralAccess> accessMap = new HashMap<>();

        ICostHandler cost = CostHelpers.getCostHandler(owner);
        IReference<IModuleContainer> containerRef = new ConstantReference<IModuleContainer>() {
            @Nonnull
            @Override
            public IModuleContainer get() throws LuaException {
                for (int i = 0; i < MODULE_SIZE; i++) {
                    ItemStack oldStack = stacks.get(i);
                    ItemStack newStack = inventory.get(PERIPHERAL_SIZE + i);
                    if (!oldStack.isEmpty() && !ItemStack.isSameItem(oldStack, newStack)) {
                        IModuleHandler moduleHandler = Objects.requireNonNull(ModuleHandlers.get(oldStack));
                        throw new LuaException("The " + moduleHandler.getModule() + " module has been removed");
                    }
                }
                return container;
            }

            @Nonnull
            @Override
            public IModuleContainer safeGet() throws LuaException {
                if (moduleHash != computer.getModuleHash()) {
                    throw new LuaException("A module has changed");
                }

                return container;
            }
        };

        ContextFactory<IModuleContainer> builder = ContextFactory.of(container, containerRef)
            .withCostHandler(cost)
            .withModules(container, containerRef)
            .addContext(ContextKeys.ORIGIN, new EntityWorldLocation(owner))
            .addContext(ContextKeys.ORIGIN, owner, entity(owner));

        // The last module of each kind is used, so make sure that is the one with the longest range.
        moduleHandlers.sort(Comparator.comparingInt(handler -> LevelableModuleItem.getLevel(handler.getB())));
        for (Tuple<IModuleHandler, ItemStack> handler : moduleHandlers) {
            Identifier module = handler.getA().getModule();
            NeuralAccess access = accessMap.get(module);
            if (access == null) {
                accessMap.put(module, access = new NeuralAccess(owner, computer, handler.getA(), container));
            }

            handler.getA().getAdditionalContext(handler.getB(), access, builder);
        }

        Tuple<List<RegisteredMethod<?>>, List<UnbakedContext<?>>> paired
            = MethodRegistry.instance.getMethodsPaired(builder.getBaked());
        if (paired.getA().isEmpty()) return null;

        ModulePeripheral peripheral = new ModulePeripheral("neuralInterface", owner, paired, computer.getExecutor(), builder.getAttachments(), moduleHash);
        for (NeuralAccess access : accessMap.values()) {
            access.wrapper = peripheral;
        }
        return peripheral;
    }

    private static final class NeuralAccess implements IModuleAccess {
        private AttachableWrapperPeripheral wrapper;

        private final Entity owner;
        private final NeuralComputer computer;
        private final Identifier module;
        private final IModuleContainer container;
        private final IWorldLocation location;

        private NeuralAccess(Entity owner, NeuralComputer computer, IModuleHandler module, IModuleContainer container) {
            this.owner = owner;
            this.computer = computer;
            this.module = module.getModule();
            this.container = container;
            location = new EntityWorldLocation(owner);
        }

        @Nonnull
        @Override
        public Object getOwner() {
            return owner;
        }

        @Nonnull
        @Override
        public IWorldLocation getLocation() {
            return location;
        }

        @Nonnull
        @Override
        public IModuleContainer getContainer() {
            return container;
        }

        @Nonnull
        @Override
        public CompoundTag getData() {
            return computer.getModuleData(module);
        }

        @Nonnull
        @Override
        public MinecraftServer getServer() {
            return Objects.requireNonNull(owner.level().getServer());
        }

        @Override
        public void markDataDirty() {
            computer.markModuleDataDirty();
        }

        @Override
        public void queueEvent(@Nonnull String event, @Nullable Object... args) {
            if (wrapper != null) wrapper.queueEvent(event, args);
        }
    }
}
