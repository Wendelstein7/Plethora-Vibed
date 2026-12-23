package io.sc3.plethora.gameplay.modules;

import com.mojang.authlib.GameProfile;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public abstract class BindableModuleItem extends ModuleItem {
    public BindableModuleItem(String itemName, Properties settings) {
        super(itemName, settings);
    }

    public InteractionResultHolder<ItemStack> onBindableModuleUse(Level world, Player player, InteractionHand hand) {
        return InteractionResultHolder.success(player.getItemInHand(hand));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // TODO: Check module blacklist here

        if (world.isClientSide) return InteractionResultHolder.success(stack);

        GameProfile profile = player.getGameProfile();
        if (player.isShiftKeyDown() && !profile.getName().startsWith("[") && profile.getId() != null) {
            CompoundTag nbt = stack.getOrCreateTag();

            if (profile.equals(ModuleContextHelpers.getProfile(stack))) {
                // Remove the binding if we're already bound
                nbt.remove("id_lower");
                nbt.remove("id_upper");
                nbt.remove("bound_name");
                // If our tag is now empty, clear it - turtle/pocket upgrades require NBT to be exactly the same as the
                // template item.
                // TODO: Is this still the case in 1.18 CC? Can we alter this behaviour?
                if (nbt.isEmpty()) stack.setTag(null);

                player.displayClientMessage(Component.translatable(getDescriptionId() + ".cleared", player.getName()), true);
            } else {
                // Otherwise, bind to the current player
                UUID id = profile.getId();
                nbt.putLong("id_lower", id.getLeastSignificantBits());
                nbt.putLong("id_upper", id.getMostSignificantBits());
                nbt.putString("bound_name", profile.getName());

                player.displayClientMessage(Component.translatable(getDescriptionId() + ".bound", player.getName()), true);
            }
        } else {
            return onBindableModuleUse(world, player, hand);
        }

        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
        super.appendHoverText(stack, world, tooltip, context);

        String boundName = ModuleContextHelpers.getEntityName(stack);
        if (boundName != null) {
            tooltip.add(Component.translatable(getDescriptionId() + ".binding", boundName));
        }
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        // New in 1.18: Show a glint on bound modules to help the user differentiate them from unbound ones, at least
        // if/while CC still prevents you from equipping bound modules.
        return ModuleContextHelpers.getUuid(stack) != null;
    }
}
