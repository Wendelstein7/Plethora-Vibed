package wendelstein7.plethora.gameplay.modules;

import com.mojang.authlib.GameProfile;
import wendelstein7.plethora.gameplay.registry.ModDataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public abstract class BindableModuleItem extends ModuleItem {
    public BindableModuleItem(String itemName, Properties settings) {
        super(itemName, settings);
    }

    public InteractionResult onBindableModuleUse(Level world, Player player, InteractionHand hand) {
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult use(Level world, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // TODO: Check module blacklist here

        if (world.isClientSide()) return InteractionResult.SUCCESS;

        GameProfile profile = player.getGameProfile();
        if (!player.isShiftKeyDown() || profile.name().startsWith("[") || profile.id() == null) {
            return onBindableModuleUse(world, player, hand);
        }

        BoundPlayer newBinding = BoundPlayer.of(profile);
        String message;
        if (newBinding.equals(stack.get(ModDataComponents.BOUND_PLAYER))) {
            // Remove the binding if we're already bound
            stack.remove(ModDataComponents.BOUND_PLAYER);
            message = ".cleared";
        } else {
            // Otherwise, bind to the current player
            stack.set(ModDataComponents.BOUND_PLAYER, newBinding);
            message = ".bound";
        }

        player.sendOverlayMessage(Component.translatable(getDescriptionId() + message, player.getName()));

        return InteractionResult.SUCCESS;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);

        String boundName = ModuleContextHelpers.getEntityName(stack);
        if (boundName != null) {
            tooltip.accept(Component.translatable(getDescriptionId() + ".binding", boundName));
        }
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        // New in 1.18: Show a glint on bound modules to help the user differentiate them from unbound ones, as you can't
        // equip bound modules.
        return ModuleContextHelpers.getUuid(stack) != null;
    }
}
