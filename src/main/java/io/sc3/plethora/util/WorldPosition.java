package io.sc3.plethora.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.lang.ref.WeakReference;
import java.util.Objects;

public final class WorldPosition {
    private final ResourceKey<Level> worldKey;
    private WeakReference<Level> world;
    private final Vec3 pos;

    public WorldPosition(@Nonnull Level world, @Nonnull Vec3 pos) {
        Objects.requireNonNull(world, "world cannot be null");
        Objects.requireNonNull(pos, "pos cannot be null");

        worldKey = world.dimension();
        this.world = new WeakReference<>(world);
        this.pos = pos;
    }

    private WorldPosition(ResourceKey<Level> worldKey, @Nonnull Vec3 pos) {
        this.worldKey = worldKey;
        world = new WeakReference<>(null);
        this.pos = pos;
    }

    public WorldPosition(@Nonnull Level world, @Nonnull BlockPos pos) {
        Objects.requireNonNull(world, "world cannot be null");
        Objects.requireNonNull(pos, "pos cannot be null");

        worldKey = world.dimension();
        this.world = new WeakReference<>(world);
        this.pos = new Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
    }

    public WorldPosition(@Nonnull Level world, double x, double y, double z) {
        this(world, new Vec3(x, y, z));
    }

    @Nullable
    public Level getWorld() {
        return world.get();
    }

    @Nullable
    public Level getWorld(MinecraftServer server) {
        Level world = this.world.get();
        Level worldByKey = server.getLevel(worldKey);

        if (world == null && worldByKey != null) {
            this.world = new WeakReference<>(world = worldByKey);
        }

        return world;
    }

    public ResourceKey<Level> getWorldKey() {
        return worldKey;
    }

    @Nonnull
    public Vec3 getPos() {
        return pos;
    }

    public CompoundTag serializeNbt() {
        CompoundTag tag = new CompoundTag();
        tag.putString("dim", worldKey.toString());
        tag.putDouble("x", pos.x);
        tag.putDouble("y", pos.y);
        tag.putDouble("z", pos.z);
        return tag;
    }

    public static WorldPosition deserializeNbt(CompoundTag nbt) {
        return new WorldPosition(
            ResourceKey.create(Registries.DIMENSION, new ResourceLocation(nbt.getString("worldKey"))),
            new Vec3(nbt.getDouble("x"), nbt.getDouble("y"), nbt.getDouble("z"))
        );
    }
}
