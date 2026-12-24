package wendelstein7.plethora.core;

import dan200.computercraft.api.upgrades.MutableUpgradeHandle;
import wendelstein7.plethora.gameplay.registry.ModDataComponents;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.component.CustomData;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.function.Supplier;

/**
 * The {@linkplain wendelstein7.plethora.api.module.IModuleAccess#getData() module data} of a turtle or pocket upgrade. The
 * upgrade's own data is immutable, so this keeps a mutable copy, and writes it back when it is marked as dirty.
 */
final class UpgradeModuleData {
    private final Supplier<? extends MutableUpgradeHandle<?>> upgrade;
    private @Nullable CompoundTag data;

    UpgradeModuleData(Supplier<? extends MutableUpgradeHandle<?>> upgrade) {
        this.upgrade = upgrade;
    }

    @Nonnull
    CompoundTag get() {
        if (data == null) {
            MutableUpgradeHandle<?> handle = upgrade.get();
            CustomData stored = handle == null ? null
                : handle.getData().get(DataComponentMap.EMPTY, ModDataComponents.MODULE_DATA);
            data = stored == null ? new CompoundTag() : stored.copyTag();
        }
        return data;
    }

    void save() {
        MutableUpgradeHandle<?> handle = upgrade.get();
        if (handle != null) handle.setData(withData(handle.getData(), get()));
    }

    private static DataComponentPatch withData(DataComponentPatch patch, CompoundTag data) {
        PatchedDataComponentMap components = PatchedDataComponentMap.fromPatch(DataComponentMap.EMPTY, patch);
        if (data.isEmpty()) {
            components.remove(ModDataComponents.MODULE_DATA);
        } else {
            components.set(ModDataComponents.MODULE_DATA, CustomData.of(data));
        }
        return components.asPatch();
    }
}
