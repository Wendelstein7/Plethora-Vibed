package io.sc3.plethora.gameplay.modules;

import com.mojang.authlib.GameProfile;
import io.sc3.plethora.gameplay.registry.ModDataComponents;
import io.sc3.plethora.util.EntityHelpers;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.UUID;

public class ModuleContextHelpers {
    @Nullable
    public static UUID getUuid(ItemStack stack) {
        BoundPlayer bound = stack.get(ModDataComponents.BOUND_PLAYER);
        return bound == null ? null : bound.id();
    }

    @Nullable
    public static GameProfile getProfile(ItemStack stack) {
        BoundPlayer bound = stack.get(ModDataComponents.BOUND_PLAYER);
        return bound == null ? null : bound.toProfile();
    }

    @Nullable
    public static Entity getEntity(MinecraftServer server, ItemStack stack) {
        UUID uuid = getUuid(stack);
        return uuid == null ? null : EntityHelpers.getEntityFromUuid(server, uuid);
    }

    @Nullable
    public static String getEntityName(ItemStack stack) {
        BoundPlayer bound = stack.get(ModDataComponents.BOUND_PLAYER);
        return bound == null ? null : bound.name();
    }

    public static int getLevel(ItemStack stack) {
        return LevelableModuleItem.getLevel(stack);
    }
}
