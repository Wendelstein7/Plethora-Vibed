package wendelstein7.plethora.core;

import com.mojang.authlib.GameProfile;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.api.pocket.IPocketAccess;
import dan200.computercraft.api.pocket.IPocketUpgrade;
import dan200.computercraft.api.upgrades.MutableUpgradeHandle;
import dan200.computercraft.api.upgrades.UpgradeType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.resources.Identifier;
import wendelstein7.plethora.util.Tuple;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import org.apache.commons.lang3.builder.ToStringBuilder;
import wendelstein7.plethora.api.EntityWorldLocation;
import wendelstein7.plethora.api.IPlayerOwnable;
import wendelstein7.plethora.api.IWorldLocation;
import wendelstein7.plethora.api.method.ContextKeys;
import wendelstein7.plethora.api.method.IAttachable;
import wendelstein7.plethora.api.module.IModuleAccess;
import wendelstein7.plethora.api.module.IModuleContainer;
import wendelstein7.plethora.api.module.IModuleHandler;
import wendelstein7.plethora.api.module.SingletonModuleContainer;
import wendelstein7.plethora.api.reference.ConstantReference;
import wendelstein7.plethora.api.reference.IReference;
import wendelstein7.plethora.core.executor.TaskRunner;
import wendelstein7.plethora.gameplay.registry.Registration.ModPocketUpgradeTypes;
import wendelstein7.plethora.util.PlayerHelpers;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;
import java.util.Objects;

/**
 * Wraps a module item as a pocket upgrade.
 */
public class PocketUpgradeModule extends AbstractUpgradeModule implements IPocketUpgrade {
	public PocketUpgradeModule(@Nonnull Item item) {
		super(item);
	}

	@Nonnull
	@Override
	public UpgradeType<? extends IPocketUpgrade> getType() {
		return ModPocketUpgradeTypes.MODULE;
	}

	@Override
	public IPeripheral createPeripheral(@Nonnull final IPocketAccess pocket) {
		final IModuleHandler handler = getHandler();
		final Identifier thisModule = handler.getModule();

		String moduleName = thisModule.toString();
		// TODO: Check module blacklist
//		if (ConfigCore.Blacklist.blacklistModulesPocket.contains(moduleName) || ConfigCore.Blacklist.blacklistModules.contains(moduleName)) {
//			return null;
//		}

		MethodRegistry registry = MethodRegistry.instance;

		final Entity entity = pocket.getEntity();
    if (entity == null) return null;

		final PocketModuleAccess access = new PocketModuleAccess(pocket, handler);
		final IModuleContainer container = access.getContainer();
		IReference<IModuleContainer> containerRef = new ConstantReference<IModuleContainer>() {
			@Nonnull
			@Override
			public IModuleContainer get() throws LuaException {
				var upgrade = pocket.isActive() ? pocket.getUpgrade() : null;
				if (upgrade == null || upgrade.getUpgrade() != PocketUpgradeModule.this) {
					throw new LuaException("The upgrade is gone");
				}
				return container;
			}

			@Nonnull
			@Override
			public IModuleContainer safeGet() {
				// This may be called from the computer thread, where we can't check the current upgrade.
				return container;
			}
		};

		IWorldLocation location = new LastEntityLocation(pocket);

		ContextFactory<IModuleContainer> factory = ContextFactory.of(container, containerRef)
			.withCostHandler(DefaultCostHandler.get(entity))
			.withModules(container, containerRef)
			.addContext(ContextKeys.ORIGIN, new PocketPlayerOwnable(access))
			.addContext(ContextKeys.ORIGIN, location)
			.addContext(ContextKeys.ORIGIN, entity, new ConstantReference<Entity>() {
				@Nonnull
				@Override
				public Entity get() throws LuaException {
					Entity accessEntity = pocket.getEntity();

					// TODO: Just do a null check?
					if (accessEntity != entity) throw new LuaException("Entity has changed");
					return accessEntity;
				}

				@Nonnull
				@Override
				public Entity safeGet() {
					// This may be called from the computer thread, where we can't get the current entity.
					return entity;
				}
			});

		handler.getAdditionalContext(getStack(), access, factory);

		Tuple<List<RegisteredMethod<?>>, List<UnbakedContext<?>>> paired = registry.getMethodsPaired(factory.getBaked());
		return paired.getA().isEmpty() ? null : new PocketPeripheral(this, access, paired, factory.getAttachments());
	}

	@Override
	public void update(@Nonnull IPocketAccess access, @Nonnull MutableUpgradeHandle<IPocketUpgrade> handle, @Nullable IPeripheral peripheral) {
		if (peripheral == null) {
			// There is no entity while crafting the upgrade, or while on a lectern. Try again now that there is one.
			if (access.getEntity() != null) access.invalidatePeripheral();
		} else if (peripheral instanceof PocketPeripheral methodWrapper) {
			// Invalidate peripheral
			if (methodWrapper.getEntity() != access.getEntity()) {
				access.invalidatePeripheral();
			}

			// Update the task runner
			methodWrapper.getRunner().update();
		}
	}

	private static final class PocketPeripheral extends AttachableWrapperPeripheral {
		private final Entity entity;

		public PocketPeripheral(
			PocketUpgradeModule owner, PocketModuleAccess access,
			Tuple<List<RegisteredMethod<?>>, List<UnbakedContext<?>>> methods,
			List<IAttachable> attachments
		) {
			super(owner.getHandler().getModule().toString(), owner, methods, new TaskRunner(), attachments);
			entity = access.entity;
			access.wrapper = this;
		}

		public Entity getEntity() {
			return entity;
		}

		@Override
		public boolean equals(IPeripheral other) {
			return super.equals(other) && other instanceof PocketPeripheral && entity == ((PocketPeripheral) other).entity;
		}
	}

	private static final class PocketModuleAccess implements IModuleAccess {
		private AttachableWrapperPeripheral wrapper;

		private final UpgradeModuleData data;
		private final Entity entity;
		private final IWorldLocation location;
		private final IModuleContainer container;

		private PocketModuleAccess(IPocketAccess access, IModuleHandler handler) {
			entity = access.getEntity();
			location = new EntityWorldLocation(entity);
			data = new UpgradeModuleData(() -> access.isActive() ? access.getUpgrade() : null);
			container = new SingletonModuleContainer(handler.getModule());
		}

		@Nonnull
		@Override
		public Entity getOwner() {
			return entity;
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

	public static class PocketPlayerOwnable implements ConstantReference<PocketPlayerOwnable>, IPlayerOwnable {
		private final PocketModuleAccess access;

		public PocketPlayerOwnable(PocketModuleAccess access) {
			this.access = access;
		}

		@Nullable
		@Override
		public GameProfile getOwningProfile() {
			return PlayerHelpers.getProfile(access.getOwner());
		}

		@Nonnull
		@Override
		public PocketPlayerOwnable get() {
			return this;
		}

		@Nonnull
		@Override
		public PocketPlayerOwnable safeGet() {
			return this;
		}
	}

	private static class LastEntityLocation implements IWorldLocation {
		private final IPocketAccess pocket;
		private Entity lastEntity;

		LastEntityLocation(IPocketAccess pocket) {
			this.pocket = pocket;
			lastEntity = pocket.getEntity();
		}

		@Nonnull
		@Override
		public Level getWorld() {
			return lastEntity.level();
		}

		@Nonnull
		@Override
		public BlockPos getPos() {
			return lastEntity.blockPosition();
		}

		@Nonnull
		@Override
		public Vec3 getLoc() {
			return lastEntity.position();
		}

		@Nonnull
		@Override
		public AABB getBounds() {
			return lastEntity.getBoundingBox(); // TODO: Can collision bounding box be used here? Is it even needed?
		}

		@Nonnull
		@Override
		public IWorldLocation get() throws LuaException {
			Entity entity = pocket.getEntity();
			if (entity == null) throw new LuaException("Entity is not there");
			lastEntity = entity;
			return this;
		}

		@Nonnull
		@Override
		public IWorldLocation safeGet() {
			return this;
		}

		@Override
		public boolean isConstant() {
			return true;
		}

		@Override
		public String toString() {
			return new ToStringBuilder(this)
				.append("pocket", pocket)
				.append("lastEntity", lastEntity)
				.append("world", getWorld())
				.append("loc", getLoc())
				.toString();
		}
	}
}
