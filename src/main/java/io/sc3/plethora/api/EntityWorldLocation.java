package io.sc3.plethora.api;

import dan200.computercraft.api.lua.LuaException;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import org.apache.commons.lang3.builder.ToStringBuilder;
import io.sc3.plethora.api.reference.ConstantReference;

import javax.annotation.Nonnull;
import java.util.Objects;

public class EntityWorldLocation implements ConstantReference<IWorldLocation>, IWorldLocation {
    private final Entity entity;

    public EntityWorldLocation(Entity entity) {
        Objects.requireNonNull(entity, "entity cannot be null");
        this.entity = entity;
    }

    @Nonnull
    @Override
    public Level getWorld() {
        return entity.getCommandSenderWorld();
    }

    @Nonnull
    @Override
    public BlockPos getPos() {
        Vec3 eyePos = entity.getEyePosition();
        return BlockPos.containing(eyePos.x, eyePos.y, eyePos.z);
    }

    @Nonnull
    @Override
    public Vec3 getLoc() {
        return entity.getEyePosition();
    }

    @Nonnull
    @Override
    public AABB getBounds() {
        // TODO: Necessary to include the collision one here? This is only used for .suck() as far as I can tell
        return entity.getBoundingBox();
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
            .append("entity", entity)
            .append("world", getWorld())
            .append("loc", getLoc())
            .toString();
    }
}
