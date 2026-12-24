package wendelstein7.plethora.mixin;

import net.minecraft.server.level.ServerPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ServerPlayerGameMode.class)
public interface ServerPlayerInteractionManagerAccessor {
    @Accessor("isDestroyingBlock")
    void setMining(boolean mining);

    @Accessor("lastSentState")
    int getBlockBreakingProgress();
    @Accessor("lastSentState")
    void setBlockBreakingProgress(int progress);
}
