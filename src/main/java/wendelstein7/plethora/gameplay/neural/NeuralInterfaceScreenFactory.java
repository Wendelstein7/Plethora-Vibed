package wendelstein7.plethora.gameplay.neural;

import dan200.computercraft.shared.computer.core.ServerComputer;
import dan200.computercraft.shared.network.container.ComputerContainerData;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class NeuralInterfaceScreenFactory implements ExtendedMenuProvider<ComputerContainerData> {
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

    @Override
    public NeuralInterfaceScreenHandler createMenu(int syncId, Inventory inv, Player player) {
        return NeuralInterfaceScreenHandler.of(syncId, inv, parent, stack, computer);
    }

    @Override
    public ComputerContainerData getScreenOpeningData(ServerPlayer player) {
        return new ComputerContainerData(computer, stack);
    }
}
