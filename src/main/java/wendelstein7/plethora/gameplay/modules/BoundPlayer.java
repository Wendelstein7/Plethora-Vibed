package wendelstein7.plethora.gameplay.modules;

import com.mojang.authlib.GameProfile;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.UUID;

/** The player that a module is bound to. */
public record BoundPlayer(UUID id, String name) {
    public static final Codec<BoundPlayer> CODEC = RecordCodecBuilder.create(i -> i.group(
        UUIDUtil.CODEC.fieldOf("id").forGetter(BoundPlayer::id),
        Codec.STRING.fieldOf("name").forGetter(BoundPlayer::name)
    ).apply(i, BoundPlayer::new));

    public static final StreamCodec<ByteBuf, BoundPlayer> STREAM_CODEC = StreamCodec.composite(
        UUIDUtil.STREAM_CODEC, BoundPlayer::id,
        ByteBufCodecs.STRING_UTF8, BoundPlayer::name,
        BoundPlayer::new
    );

    public static BoundPlayer of(GameProfile profile) {
        return new BoundPlayer(profile.id(), profile.name());
    }

    public GameProfile toProfile() {
        return new GameProfile(id, name);
    }
}
