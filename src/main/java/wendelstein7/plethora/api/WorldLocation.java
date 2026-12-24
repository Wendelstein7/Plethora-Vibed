package wendelstein7.plethora.api;

import dan200.computercraft.api.lua.LuaException;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import org.apache.commons.lang3.NotImplementedException;
import org.apache.commons.lang3.builder.ToStringBuilder;
import wendelstein7.plethora.api.reference.ConstantReference;

import javax.annotation.Nonnull;
import java.util.Objects;

public final class WorldLocation implements ConstantReference<IWorldLocation>, IWorldLocation {
    private final Level world;
    private final BlockPos pos;
    private final Vec3 loc;

    public WorldLocation(@Nonnull Level world, @Nonnull BlockPos pos) {
        Objects.requireNonNull(world, "world cannot be null");
        Objects.requireNonNull(pos, "pos cannot be null");

        this.world = world;
        this.pos = pos.immutable();
        loc = new Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
    }

    public WorldLocation(@Nonnull Level world, @Nonnull Vec3 pos) {
        Objects.requireNonNull(world, "world cannot be null");
        Objects.requireNonNull(pos, "pos cannot be null");

        this.world = world;
        this.pos = BlockPos.containing(pos.x, pos.y + 0.5, pos.z);
        loc = pos;
    }

    @Nonnull
    @Override
    public Level getWorld() {
        return world;
    }

    @Nonnull
    @Override
    public BlockPos getPos() {
        return pos;
    }

    @Nonnull
    @Override
    public Vec3 getLoc() {
        return loc;
    }

    @Nonnull
    @Override
    public AABB getBounds() {
        throw new NotImplementedException("Not implemented");
    }

    @Nonnull
    @Override
    public IWorldLocation get() throws LuaException {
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
            .append("world", world)
            .append("loc", loc)
            .toString();
    }
}
