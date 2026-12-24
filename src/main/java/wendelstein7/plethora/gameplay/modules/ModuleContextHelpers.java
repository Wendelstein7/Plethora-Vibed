package wendelstein7.plethora.gameplay.modules;

import com.mojang.authlib.GameProfile;
import wendelstein7.plethora.gameplay.registry.ModDataComponents;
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
    public static String getEntityName(ItemStack stack) {
        BoundPlayer bound = stack.get(ModDataComponents.BOUND_PLAYER);
        return bound == null ? null : bound.name();
    }

    public static int getLevel(ItemStack stack) {
        return LevelableModuleItem.getLevel(stack);
    }
}
