package io.sc3.plethora.gameplay.modules;

import com.mojang.authlib.GameProfile;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import io.sc3.plethora.util.EntityHelpers;

import javax.annotation.Nullable;
import java.util.UUID;

import static net.minecraft.nbt.Tag.TAG_ANY_NUMERIC;
import static net.minecraft.nbt.Tag.TAG_STRING;

public class ModuleContextHelpers {
    @Nullable
    public static UUID getUuid(ItemStack stack) {
        CompoundTag nbt = stack.getTag();
        if (nbt == null
            || !nbt.contains("id_lower", TAG_ANY_NUMERIC)
            || !nbt.contains("id_upper", TAG_ANY_NUMERIC)) return null;
        return new UUID(nbt.getLong("id_upper"), nbt.getLong("id_lower"));
    }

    public static GameProfile getProfile(ItemStack stack) {
        CompoundTag nbt = stack.getTag();
        UUID uuid = getUuid(stack);
        if (nbt == null || uuid == null) return null;
        return new GameProfile(uuid, nbt.getString("bound_name"));
    }

    public static Entity getEntity(MinecraftServer server, ItemStack stack) {
        CompoundTag nbt = stack.getTag();
        UUID uuid = getUuid(stack);
        if (nbt == null || uuid == null) return null;
        return EntityHelpers.getEntityFromUuid(server, uuid);
    }

    public static String getEntityName(ItemStack stack) {
        CompoundTag nbt = stack.getTag();
        return nbt != null && nbt.contains("bound_name", TAG_STRING) ? nbt.getString("bound_name") : null;
    }

    public static int getLevel(ItemStack stack) {
        return LevelableModuleItem.getLevel(stack);
    }
}
