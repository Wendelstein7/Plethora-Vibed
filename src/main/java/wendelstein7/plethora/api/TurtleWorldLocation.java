package wendelstein7.plethora.api;

import dan200.computercraft.api.turtle.ITurtleAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import org.apache.commons.lang3.builder.ToStringBuilder;
import wendelstein7.plethora.api.reference.ConstantReference;

import javax.annotation.Nonnull;
import java.util.Objects;

/**
 * A world location for turtles
 */
public class TurtleWorldLocation implements ConstantReference<IWorldLocation>, IWorldLocation {
	private final ITurtleAccess turtle;

	public TurtleWorldLocation(@Nonnull ITurtleAccess turtle) {
		Objects.requireNonNull(turtle, "entity cannot be null");
		this.turtle = turtle;
	}

	@Nonnull
	@Override
	public Level getWorld() {
		return turtle.getLevel();
	}

	@Nonnull
	@Override
	public BlockPos getPos() {
		return turtle.getPosition();
	}

	@Nonnull
	@Override
	public Vec3 getLoc() {
		BlockPos pos = turtle.getPosition();
		return new Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
	}

	@Nonnull
	@Override
	public AABB getBounds() {
		BlockPos pos = turtle.getPosition();
		return new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1);
	}

	@Nonnull
	@Override
	public IWorldLocation get() {
		return this;
	}

	@Nonnull
	@Override
	public IWorldLocation safeGet() {
		return new WorldLocation(getWorld(), getLoc());
	}

	@Override
	public String toString() {
		return new ToStringBuilder(this)
			.append("turtle", turtle)
			.append("world", getWorld())
			.append("loc", getLoc())
			.toString();
	}
}
