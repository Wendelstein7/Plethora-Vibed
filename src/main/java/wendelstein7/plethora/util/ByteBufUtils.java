package wendelstein7.plethora.util;

import io.netty.buffer.ByteBuf;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class ByteBufUtils {
	public static void writeVec3d(ByteBuf buf, @Nonnull Vec3 vec) {
		buf.writeFloat((float) vec.x);
		buf.writeFloat((float) vec.y);
		buf.writeFloat((float) vec.z);
	}

	@Nonnull
	public static Vec3 readVec3d(ByteBuf buf) {
		return new Vec3(buf.readFloat(), buf.readFloat(), buf.readFloat());
	}

	public static void writeOptVec3d(ByteBuf buf, @Nullable Vec3 vec) {
		if (vec == null) {
			buf.writeBoolean(false);
		} else {
			buf.writeBoolean(true);
			writeVec3d(buf, vec);
		}
	}

	@Nullable
	public static Vec3 readOptVec3d(ByteBuf buf) {
		return buf.readBoolean() ? readVec3d(buf) : null;
	}

	public static void writeVec2d(ByteBuf buf, Vec2d vec) {
		buf.writeFloat((float) vec.x());
		buf.writeFloat((float) vec.y());
	}

	public static Vec2d readVec2d(ByteBuf buf) {
		return new Vec2d(buf.readFloat(), buf.readFloat());
	}
}
