package io.sc3.plethora.api.module;

import dan200.computercraft.api.client.TransformedModel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import io.sc3.plethora.api.method.IContextBuilder;

import javax.annotation.Nonnull;

/**
 * A capability which provides a module
 */
public interface IModuleHandler {
    /**
     * Get the module from this item
     *
     * @return The module.
     */
    @Nonnull
    ResourceLocation getModule();

    /**
     * Used to get additional context from a stack
     *
     * @param stack   The stack to get additional context for.
     * @param access  The module access we are using.
     * @param builder The builder to add additional context to.
     */
    void getAdditionalContext(@Nonnull ItemStack stack, @Nonnull IModuleAccess access, @Nonnull IContextBuilder builder);

    /**
     * Get a model from this stack
     *
     * @return A baked model and its transformation
     * @see TransformedModel
     */
    @Nonnull
    @Environment(EnvType.CLIENT)
    TransformedModel getModel();
}
