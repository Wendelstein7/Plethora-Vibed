package wendelstein7.plethora.gameplay.registry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import wendelstein7.plethora.Plethora;
import wendelstein7.plethora.gameplay.modules.BoundPlayer;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.HashMap;
import java.util.Map;
import java.util.function.UnaryOperator;

public final class ModDataComponents {
    /** The level of a {@link wendelstein7.plethora.gameplay.modules.LevelableModuleItem}. */
    public static final DataComponentType<Integer> MODULE_LEVEL = register("module_level", b -> b
        .persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** The player a {@link wendelstein7.plethora.gameplay.modules.BindableModuleItem} is bound to. */
    public static final DataComponentType<BoundPlayer> BOUND_PLAYER = register("bound_player", b -> b
        .persistent(BoundPlayer.CODEC).networkSynchronized(BoundPlayer.STREAM_CODEC));

    /** The peripherals and modules in a neural interface. */
    public static final DataComponentType<ItemContainerContents> NEURAL_INVENTORY = register("neural_inventory", b -> b
        .persistent(ItemContainerContents.CODEC).networkSynchronized(ItemContainerContents.STREAM_CODEC));

    /** Data stored by the peripherals in a neural interface, for each slot which has any. */
    public static final DataComponentType<Map<Integer, DataComponentPatch>> NEURAL_UPGRADE_DATA = register("neural_upgrade_data", b -> b
        .persistent(Codec.unboundedMap(Codec.STRING.comapFlatMap(ModDataComponents::parseSlot, String::valueOf), DataComponentPatch.CODEC))
        .networkSynchronized(ByteBufCodecs.map(HashMap::new, ByteBufCodecs.VAR_INT, DataComponentPatch.STREAM_CODEC)));

    /**
     * Data stored by modules. In a neural interface this is a compound for each module, keyed by module ID. In a turtle
     * or pocket computer upgrade, it is the data of the upgrade's only module.
     */
    public static final DataComponentType<CustomData> MODULE_DATA = register("module_data", b -> b
        .persistent(CustomData.CODEC).networkSynchronized(CustomData.STREAM_CODEC));

    private ModDataComponents() {
    }

    private static DataResult<Integer> parseSlot(String slot) {
        try {
            return DataResult.success(Integer.valueOf(slot));
        } catch (NumberFormatException e) {
            return DataResult.error(() -> "Invalid slot " + slot);
        }
    }

    /** Forces the static initialisers to run. */
    static void init() {
    }

    private static <T> DataComponentType<T> register(String name, UnaryOperator<DataComponentType.Builder<T>> builder) {
        return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE,
            Identifier.fromNamespaceAndPath(Plethora.modId, name),
            builder.apply(DataComponentType.builder()).build());
    }
}
