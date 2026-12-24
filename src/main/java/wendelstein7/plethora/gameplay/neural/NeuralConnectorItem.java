package wendelstein7.plethora.gameplay.neural;

import dan200.computercraft.shared.computer.core.ServerComputer;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import wendelstein7.plethora.gameplay.BaseItem;

import javax.annotation.Nonnull;

public class NeuralConnectorItem extends BaseItem {
    public NeuralConnectorItem(Properties settings) {
        super("neuralConnector", settings);
    }

    @Override
    @Nonnull
    public InteractionResult use(Level world, Player player, InteractionHand hand) {
        TrinketSlotAccess slot = NeuralHelpers.getSlot(player).orElse(null);
        if (slot == null) return InteractionResult.FAIL;

        if (!world.isClientSide()) {
            ItemStack stack = slot.get();
            ServerComputer computer = NeuralComputerHandler.getServer(stack, player, slot);
            computer.turnOn();

            // We prevent the neural connector from opening when they're already using an interface. This
            // prevents the GUI becoming unusable when one gets in a right-click loop due to a broken program.
            if (!(player.containerMenu instanceof NeuralInterfaceScreenHandler)) {
                player.openMenu(new NeuralInterfaceScreenFactory(player, stack, computer));
            }
        }

        return InteractionResult.SUCCESS;
    }

    // TODO: itemInteractionForEntity
    // TODO: onEntityInteract
}
