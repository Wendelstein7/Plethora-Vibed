package io.sc3.plethora.gameplay.neural;

import dan200.computercraft.shared.computer.core.ServerComputer;
import dan200.computercraft.shared.network.container.ComputerContainerData;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public class NeuralInterfaceScreenFactory implements ExtendedScreenHandlerFactory {
    public enum TargetType {
        PLAYER, ENTITY
    }

    private final LivingEntity parent;
    private final ItemStack stack;
    private final ServerComputer computer;

    public NeuralInterfaceScreenFactory(LivingEntity parent, ItemStack stack, ServerComputer computer) {
        this.parent = parent;
        this.stack = stack;
        this.computer = computer;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("gui.plethora.neuralInterface.title");
    }

    @Nullable
    @Override
    public NeuralInterfaceScreenHandler createMenu(int syncId, Inventory inv, Player player) {
        return NeuralInterfaceScreenHandler.of(syncId, inv, parent, stack, computer);
    }

    @Override
    public void writeScreenOpeningData(ServerPlayer player, FriendlyByteBuf buf) {
        new ComputerContainerData(computer, stack).toBytes(buf);
    }

    public static NeuralInterfaceScreenHandler fromPacket(int syncId, Inventory inv, FriendlyByteBuf buf) {
        return NeuralInterfaceScreenHandler.of(syncId, inv, new ComputerContainerData(buf));
    }
}
