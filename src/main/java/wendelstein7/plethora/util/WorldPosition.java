package wendelstein7.plethora.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.lang.ref.WeakReference;
import java.util.Objects;

public final class WorldPosition {
    public static final Codec<WorldPosition> CODEC = RecordCodecBuilder.create(i -> i.group(
        Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(WorldPosition::getWorldKey),
        Vec3.CODEC.fieldOf("pos").forGetter(WorldPosition::getPos)
    ).apply(i, WorldPosition::new));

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
}
