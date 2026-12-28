package wendelstein7.plethora.gameplay.modules.kinetic;

import dan200.computercraft.api.turtle.*;
import dan200.computercraft.api.upgrades.MutableUpgradeHandle;
import dan200.computercraft.api.upgrades.UpgradeType;
import net.minecraft.world.item.Item;
import wendelstein7.plethora.util.Tuple;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.Direction;
import wendelstein7.plethora.api.IPlayerOwnable;
import wendelstein7.plethora.core.TurtleUpgradeModule;
import wendelstein7.plethora.gameplay.PlethoraFakePlayer;
import wendelstein7.plethora.gameplay.registry.Registration.ModTurtleUpgradeTypes;
import wendelstein7.plethora.integration.PlayerInteractionHelpers;
import wendelstein7.plethora.integration.computercraft.TurtleFakePlayerProvider;

import javax.annotation.Nonnull;

public class KineticTurtleUpgrade extends TurtleUpgradeModule {
    public KineticTurtleUpgrade(@Nonnull Item item) {
        super(item);
    }

    @Nonnull
    @Override
    public UpgradeType<? extends ITurtleUpgrade> getType() {
        return ModTurtleUpgradeTypes.KINETIC_AUGMENT;
    }

    @Nonnull
    @Override
    public TurtleUpgradeType getUpgradeType() {
        return TurtleUpgradeType.BOTH;
    }

    @Nonnull
    @Override
    public TurtleCommandResult useTool(@Nonnull ITurtleAccess turtle, @Nonnull TurtleSide side, @Nonnull MutableUpgradeHandle<ITurtleUpgrade> handle, @Nonnull TurtleVerb verb, @Nonnull Direction direction) {
        // TODO: Check module blacklist

        IPlayerOwnable ownable = new TurtlePlayerOwnable(turtle);
        PlethoraFakePlayer fakePlayer = TurtleFakePlayerProvider.getPlayer(turtle, ownable);

        // Sync the turtle's inventory with the fake player
        TurtleFakePlayerProvider.load(fakePlayer, turtle, direction);

        try {
            HitResult baseHit = TurtleFakePlayerProvider.raycast(fakePlayer, turtle, direction);

            if (verb == TurtleVerb.DIG && baseHit.getType() == HitResult.Type.BLOCK) {
                BlockHitResult hit = (BlockHitResult) baseHit;
                Block block = turtle.getLevel().getBlockState(hit.getBlockPos()).getBlock();
                Tuple<Boolean, String> result;

                // We dig multiple times to make up for the delay that turtle.dig results in. Stop once the block is
                // broken, or if we can't break it. Other mods may only refuse this at the end.
                int attempts = 0;
                do {
                    result = fakePlayer.dig(hit.getBlockPos(), hit.getDirection());
                } while (result.getA() && ++attempts < 4 && turtle.getLevel().getBlockState(hit.getBlockPos()).is(block));

                return toResult(result);
            } else if (verb == TurtleVerb.ATTACK && baseHit.getType() == HitResult.Type.ENTITY) {
                EntityHitResult hit = (EntityHitResult) baseHit;
                return toResult(PlayerInteractionHelpers.attack(fakePlayer, hit.getEntity(), hit));
            } else {
                return TurtleCommandResult.failure("Nothing to do here");
            }
        } finally {
            fakePlayer.stopUsingItem();

            TurtleFakePlayerProvider.unload(fakePlayer, turtle);
            fakePlayer.updateCooldown();
        }
    }

    private static TurtleCommandResult toResult(Tuple<Boolean, String> result) {
        return result.getA()
            ? TurtleCommandResult.success(new Object[]{ result.getB() })
            : TurtleCommandResult.failure(result.getB());
    }
}
