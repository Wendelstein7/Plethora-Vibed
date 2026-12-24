package wendelstein7.plethora.core;

import com.mojang.authlib.GameProfile;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.api.turtle.*;
import dan200.computercraft.api.upgrades.MutableUpgradeHandle;
import dan200.computercraft.api.upgrades.UpgradeType;
import net.minecraft.world.item.Item;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import wendelstein7.plethora.util.Tuple;
import net.minecraft.core.Direction;
import wendelstein7.plethora.api.IPlayerOwnable;
import wendelstein7.plethora.api.IWorldLocation;
import wendelstein7.plethora.api.TurtleWorldLocation;
import wendelstein7.plethora.api.method.ContextKeys;
import wendelstein7.plethora.api.module.IModuleAccess;
import wendelstein7.plethora.api.module.IModuleContainer;
import wendelstein7.plethora.api.module.IModuleHandler;
import wendelstein7.plethora.api.module.SingletonModuleContainer;
import wendelstein7.plethora.api.reference.ConstantReference;
import wendelstein7.plethora.api.reference.IReference;
import wendelstein7.plethora.api.reference.Reference;
import wendelstein7.plethora.core.executor.TaskRunner;
import wendelstein7.plethora.gameplay.registry.Registration.ModTurtleUpgradeTypes;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;
import java.util.Objects;

/**
 * Wraps a module item as a turtle upgrade.
 */
public class TurtleUpgradeModule extends AbstractUpgradeModule implements ITurtleUpgrade {
	public TurtleUpgradeModule(@Nonnull Item item) {
		super(item);
	}

	@Nonnull
	@Override
	public UpgradeType<? extends ITurtleUpgrade> getType() {
		return ModTurtleUpgradeTypes.MODULE;
	}

	@Nonnull
	@Override
	public TurtleUpgradeType getUpgradeType() {
		return TurtleUpgradeType.PERIPHERAL;
	}

	protected boolean isBlacklisted() {
		return false;
		// TODO: Module blacklist
//		String moduleName = handler.getModule().toString();
//		return ConfigCore.Blacklist.blacklistModulesTurtle.contains(moduleName) || ConfigCore.Blacklist.blacklistModules.contains(moduleName);
	}

	@Override
	public IPeripheral createPeripheral(@Nonnull final ITurtleAccess turtle, @Nonnull final TurtleSide side) {
		if (isBlacklisted()) return null;

		MethodRegistry registry = MethodRegistry.instance;
		IModuleHandler handler = getHandler();

		final TurtleModuleAccess access = new TurtleModuleAccess(turtle, side, handler);

		final IModuleContainer container = access.getContainer();
		IReference<IModuleContainer> containerRef = new ConstantReference<>() {
      @Nonnull
      @Override
      public IModuleContainer get() throws LuaException {
        var upgrade = turtle.isRemoved() ? null : turtle.getUpgrade(side);
        if (upgrade == null || upgrade.getUpgrade() != TurtleUpgradeModule.this) throw new LuaException("The upgrade is gone");
        return container;
      }

      @Nonnull
      @Override
      public IModuleContainer safeGet() {
        // This may be called from the computer thread, where we can't check the current upgrade.
        return container;
      }
    };

		ContextFactory<IModuleContainer> factory = ContextFactory.of(container, containerRef)
			.withCostHandler(DefaultCostHandler.get(turtle))
			.withModules(container, containerRef)
			.addContext(ContextKeys.ORIGIN, new TurtlePlayerOwnable(turtle))
			.addContext(ContextKeys.ORIGIN, new TurtleWorldLocation(turtle))
			.addContext(ContextKeys.ORIGIN, turtle, Reference.id(turtle));

		handler.getAdditionalContext(getStack(), access, factory);

		Tuple<List<RegisteredMethod<?>>, List<UnbakedContext<?>>> paired = registry.getMethodsPaired(factory.getBaked());
		if (paired.getA().isEmpty()) return null;

		AttachableWrapperPeripheral peripheral = new AttachableWrapperPeripheral(handler.getModule().toString(), this, paired, new TaskRunner(), factory.getAttachments());
		access.wrapper = peripheral;
		return peripheral;
	}

	@Nonnull
	@Override
	public TurtleCommandResult useTool(@Nonnull ITurtleAccess turtle, @Nonnull TurtleSide side, @Nonnull MutableUpgradeHandle<ITurtleUpgrade> handle, @Nonnull TurtleVerb verb, @Nonnull Direction direction) {
		return TurtleCommandResult.failure("Cannot use tool");
	}

	@Override
	public void update(@Nonnull ITurtleAccess turtle, @Nonnull TurtleSide side, @Nonnull MutableUpgradeHandle<ITurtleUpgrade> handle) {
		IPeripheral peripheral = turtle.getPeripheral(side);
		if (peripheral instanceof MethodWrapperPeripheral) {
			((MethodWrapperPeripheral) peripheral).getRunner().update();
		}
	}

	private static final class TurtleModuleAccess implements IModuleAccess {
		private AttachableWrapperPeripheral wrapper;

		private final ITurtleAccess access;
		private final UpgradeModuleData data;
		private final IWorldLocation location;
		private final IModuleContainer container;

		private TurtleModuleAccess(ITurtleAccess access, TurtleSide side, IModuleHandler handler) {
			this.access = access;
			data = new UpgradeModuleData(() -> access.isRemoved() ? null : access.getUpgrade(side));
			location = new TurtleWorldLocation(access);
			container = new SingletonModuleContainer(handler.getModule());
		}

		@Nonnull
		@Override
		public Object getOwner() {
			return access;
		}

		@Nonnull
		@Override
		public IWorldLocation getLocation() {
			return location;
		}

		@Nonnull
		@Override
		public IModuleContainer getContainer() {
			return container;
		}

		@Nonnull
		@Override
		public CompoundTag getData() {
			return data.get();
		}

		@Nonnull
		@Override
		public MinecraftServer getServer() {
			return Objects.requireNonNull(location.getWorld().getServer()); // TODO
		}

		@Override
		public void markDataDirty() {
			data.save();
		}

		@Override
		public void queueEvent(@Nonnull String event, @Nullable Object... args) {
			if (wrapper != null) wrapper.queueEvent(event, args);
		}
	}

	public static class TurtlePlayerOwnable implements ConstantReference<TurtlePlayerOwnable>, IPlayerOwnable {
		private final ITurtleAccess access;

		public TurtlePlayerOwnable(ITurtleAccess access) {
			this.access = access;
		}

		@Nullable
		@Override
		public GameProfile getOwningProfile() {
			return access.getOwningPlayer();
		}

		@Nonnull
		@Override
		public TurtlePlayerOwnable get() {
			return this;
		}

		@Nonnull
		@Override
		public TurtlePlayerOwnable safeGet() {
			return this;
		}
	}
}
