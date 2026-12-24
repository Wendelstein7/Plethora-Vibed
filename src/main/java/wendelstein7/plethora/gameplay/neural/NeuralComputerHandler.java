package wendelstein7.plethora.gameplay.neural;

import dan200.computercraft.shared.ModRegistry;
import dan200.computercraft.shared.computer.core.ServerComputer;
import dan200.computercraft.shared.computer.core.ServerComputerRegistry;
import dan200.computercraft.shared.computer.core.ServerContext;
import dan200.computercraft.shared.computer.items.ServerComputerReference;
import dan200.computercraft.shared.util.DataComponentUtil;
import dan200.computercraft.shared.util.IDAssigner;
import dan200.computercraft.shared.util.NonNegativeId;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import wendelstein7.plethora.gameplay.registry.ModDataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import static wendelstein7.plethora.Plethora.log;

/**
 * Attempt to get computers from items
 */
public class NeuralComputerHandler {
    public static final int WIDTH = 39;
    public static final int HEIGHT = 13;

    private NeuralComputerHandler() {
    }

    /** Get the computer for a worn neural interface, creating it if it does not exist. */
    @Nonnull
    public static NeuralComputer getServer(@Nonnull ItemStack stack, LivingEntity owner, @Nonnull TrinketSlotAccess slot) {
        ServerLevel level = (ServerLevel) owner.level();

        NeuralComputer existing = tryGetServer(stack, owner);
        if (existing != null) return existing;

        int computerId = NonNegativeId.getOrCreate(
            level.getServer(), stack, ModRegistry.DataComponents.COMPUTER_ID.get(),
            NonNegativeId.Computer::new, IDAssigner.COMPUTER
        );

        NeuralComputer neural = new NeuralComputer(level, owner.position(), computerId, DataComponentUtil.getCustomName(stack));
        CustomData moduleData = stack.get(ModDataComponents.MODULE_DATA);
        if (moduleData != null) neural.readModuleData(moduleData.copyTag());

        ServerComputerRegistry registry = ServerContext.get(level.getServer()).registry();
        stack.set(ModRegistry.DataComponents.COMPUTER.get(), new ServerComputerReference(registry.getSessionID(), neural.register()));

        neural.turnOn();
        slot.inventory().setChanged();

        return neural;
    }

    /** Get the computer for a neural interface, if it is running. */
    @Nullable
    public static NeuralComputer tryGetServer(@Nonnull ItemStack stack, LivingEntity owner) {
        ServerComputerRegistry registry = ServerContext.get(((ServerLevel) owner.level()).getServer()).registry();
        ServerComputer computer = ServerComputerReference.get(stack, registry);
        if (computer == null) return null;
        if (computer instanceof NeuralComputer neural) return neural;

        log.error("Computer is not NeuralComputer but {}", computer);
        return null;
    }
}
