package io.sc3.plethora.gameplay.neural;

import dan200.computercraft.api.ComputerCraftAPI;
import dan200.computercraft.shared.computer.core.ServerComputer;
import dan200.computercraft.shared.computer.core.ServerComputerRegistry;
import dan200.computercraft.shared.computer.core.ServerContext;
import dan200.computercraft.shared.util.IDAssigner;
import dev.emi.trinkets.api.SlotReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;

import javax.annotation.Nonnull;

import static io.sc3.plethora.Plethora.log;

/**
 * Attempt to get computers from items
 */
public class NeuralComputerHandler {
    public static final int WIDTH = 39;
    public static final int HEIGHT = 13;

    private static final String SESSION_ID = "session_id";
    private static final String INSTANCE_ID = "instance_id";
    public static final String COMPUTER_ID = "id";
    public static final String ITEMS = "items";
    public static final String DIRTY = "dirty";
    public static final String MODULE_DATA = "module_data";

    private NeuralComputerHandler() {
    }

    public static NeuralComputer getServer(@Nonnull ItemStack stack, LivingEntity owner, @Nonnull SlotReference slot) {
        CompoundTag nbt = stack.getOrCreateTag();

        final ServerComputerRegistry manager = ServerContext.get(owner.getServer()).registry();
        final int sessionId = manager.getSessionID();

        NeuralComputer neural = null;
        if (nbt.contains(SESSION_ID) && nbt.hasUUID(INSTANCE_ID)) {
            ServerComputer computer = manager.get(nbt.getInt(SESSION_ID), nbt.getUUID(INSTANCE_ID));
            if (computer instanceof NeuralComputer neuralComputer) {
                neural = neuralComputer;
            } else if(computer != null) {
                log.error("Computer is not NeuralComputer but " + computer);
            }
        }

        if (neural == null) {
            int computerId = nbt.contains(COMPUTER_ID)
                ? nbt.getInt(COMPUTER_ID)
                : ComputerCraftAPI.createUniqueNumberedSaveDir(owner.getServer(), IDAssigner.COMPUTER);

            String label = stack.hasCustomHoverName() ? stack.getHoverName().getString() : null;
            neural = new NeuralComputer((ServerLevel)owner.getCommandSenderWorld(), owner.position(), computerId, label);
            neural.readModuleData(nbt.getCompound(MODULE_DATA));

            nbt.putInt(SESSION_ID, sessionId);
            nbt.putUUID(INSTANCE_ID, neural.register());
            nbt.putInt(COMPUTER_ID, computerId);

            neural.turnOn();
            slot.inventory().setChanged();
        }

        return neural;
    }

    public static NeuralComputer tryGetServer(@Nonnull ItemStack stack, LivingEntity player) {
        CompoundTag nbt = stack.getTag();
        if(nbt == null || !nbt.contains(SESSION_ID) || !nbt.hasUUID(INSTANCE_ID)) return null;

        final ServerComputerRegistry manager = ServerContext.get(player.getServer()).registry();
        var computer = manager.get(nbt.getInt(SESSION_ID), nbt.getUUID(INSTANCE_ID));
        if(computer == null) {
            return null;
        } else if (computer instanceof NeuralComputer neuralComputer) {
            return neuralComputer;
        } else {
            log.error("Computer is not NeuralComputer but " + computer);
            return null;
        }
    }
}
