package io.sc3.plethora.gameplay.neural;

import dan200.computercraft.shared.computer.core.ServerComputer;
import dev.emi.trinkets.api.SlotReference;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.util.Tuple;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.level.Level;
import io.sc3.plethora.gameplay.BaseItem;

import javax.annotation.Nonnull;
import java.util.Optional;

public class NeuralConnectorItem extends BaseItem {
    public NeuralConnectorItem(Properties settings) {
        super("neuralConnector", settings);
    }

    @Override
    @Nonnull
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        Optional<Tuple<SlotReference, ItemStack>> optNeuralSlotPair = NeuralHelpers.getSlot(player);
        if (optNeuralSlotPair.isEmpty()) return InteractionResultHolder.fail(stack);
        Tuple<SlotReference, ItemStack> slotPair = optNeuralSlotPair.get();

        if (!world.isClientSide) {
            ServerComputer computer = NeuralComputerHandler.getServer(slotPair.getB(), player, slotPair.getA());
            computer.turnOn();

            // We prevent the neural connector from opening when they're already using an interface. This
            // prevents the GUI becoming unusable when one gets in a right-click loop due to a broken program.
            if (!(player.containerMenu instanceof NeuralInterfaceScreenHandler)) {
                player.openMenu(new NeuralInterfaceScreenFactory(player, slotPair.getB(), computer));
            }
        }

        return InteractionResultHolder.success(stack);
    }

    // TODO: itemInteractionForEntity
    // TODO: onEntityInteract
}
