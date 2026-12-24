package wendelstein7.plethora.core;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import dan200.computercraft.api.upgrades.UpgradeBase;
import wendelstein7.plethora.api.module.IModuleHandler;
import wendelstein7.plethora.api.module.ModuleHandlers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import javax.annotation.Nonnull;
import java.util.Objects;
import java.util.function.Function;

/**
 * The common properties of module items used as turtle or pocket computer upgrades.
 */
public abstract class AbstractUpgradeModule implements UpgradeBase {
    private static final Codec<Item> MODULE_ITEM_CODEC = BuiltInRegistries.ITEM.byNameCodec().validate(item ->
        ModuleHandlers.get(item) != null
            ? DataResult.success(item)
            : DataResult.error(() -> "Item " + item + " is not a valid module handler"));

    private final Item item;
    private final IModuleHandler handler;
    private final Ingredient ingredient;
    private final Component adjective;

    protected AbstractUpgradeModule(@Nonnull Item item) {
        this.item = item;
        this.handler = Objects.requireNonNull(ModuleHandlers.get(item), "Item is not a module");
        this.ingredient = Ingredient.of(item);
        this.adjective = Component.translatable(item.getDescriptionId() + ".adjective");
    }

    public static <T extends AbstractUpgradeModule> MapCodec<T> codec(Function<Item, T> factory) {
        return MODULE_ITEM_CODEC.fieldOf("item").xmap(factory, AbstractUpgradeModule::getItem);
    }

    @Nonnull
    public final Item getItem() {
        return item;
    }

    @Nonnull
    public final IModuleHandler getHandler() {
        return handler;
    }

    @Nonnull
    protected final ItemStack getStack() {
        return new ItemStack(item);
    }

    @Nonnull
    @Override
    public final Component getAdjective() {
        return adjective;
    }

    @Nonnull
    @Override
    public final Ingredient getCraftingIngredient() {
        return ingredient;
    }

    /** Only plain modules can be equipped. Otherwise, bindings and module levels would be lost or ignored. */
    @Override
    public final boolean isItemSuitable(@Nonnull ItemStack stack) {
        return stack.getComponentsPatch().isEmpty();
    }
}
