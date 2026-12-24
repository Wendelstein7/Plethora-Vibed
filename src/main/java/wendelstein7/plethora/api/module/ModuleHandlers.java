package wendelstein7.plethora.api.module;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Finds the module an item provides. This is either the item itself, if it implements {@link IModuleHandler}, or a handler
 * which was registered for an item of somebody else (such as Minecraft's clock).
 */
public final class ModuleHandlers {
	private static final Map<Item, IModuleHandler> handlers = new LinkedHashMap<>();

	private ModuleHandlers() {
	}

	/** Make an existing item a module. This should be done while initialising, before any world is loaded. */
	public static void register(@Nonnull Item item, @Nonnull IModuleHandler handler) {
		Objects.requireNonNull(item, "item cannot be null");
		Objects.requireNonNull(handler, "handler cannot be null");
		if (item instanceof IModuleHandler || handlers.putIfAbsent(item, handler) != null) {
			throw new IllegalArgumentException(item + " is already a module");
		}
	}

	/** All items which were made a module with {@link #register}. */
	@Nonnull
	public static Collection<Item> getRegisteredItems() {
		return Collections.unmodifiableCollection(handlers.keySet());
	}

	@Nullable
	public static IModuleHandler get(@Nonnull Item item) {
		return item instanceof IModuleHandler handler ? handler : handlers.get(item);
	}

	@Nullable
	public static IModuleHandler get(@Nonnull ItemStack stack) {
		return stack.isEmpty() ? null : get(stack.getItem());
	}
}
