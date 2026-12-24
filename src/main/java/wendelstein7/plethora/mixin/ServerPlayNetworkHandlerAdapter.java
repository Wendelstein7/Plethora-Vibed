package wendelstein7.plethora.mixin;

import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ServerGamePacketListenerImpl.class)
public interface ServerPlayNetworkHandlerAdapter {
    @Accessor("aboveGroundTickCount")
    void setFloatingTicks(int ticks);
}
