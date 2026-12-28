package wendelstein7.plethora.gameplay.modules.scanner;

import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.LuaException;
import wendelstein7.plethora.api.IWorldLocation;
import wendelstein7.plethora.api.WorldLocation;
import wendelstein7.plethora.api.method.FutureMethodResult;
import wendelstein7.plethora.api.method.IContext;
import wendelstein7.plethora.api.method.IUnbakedContext;
import wendelstein7.plethora.api.module.IModuleContainer;
import wendelstein7.plethora.api.module.SubtargetedModuleMethod;
import wendelstein7.plethora.api.reference.BlockReference;
import wendelstein7.plethora.gameplay.modules.RangeInfo;
import wendelstein7.plethora.integration.vanilla.meta.block.BlockStateMeta;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import static wendelstein7.plethora.api.method.ArgumentExt.assertIntBetween;
import static wendelstein7.plethora.api.method.ContextKeys.ORIGIN;
import static wendelstein7.plethora.core.ContextHelpers.fromContext;
import static wendelstein7.plethora.gameplay.registry.PlethoraModules.SCANNER_M;
import static wendelstein7.plethora.gameplay.registry.PlethoraModules.SCANNER_S;

public class ScannerMethods {
    public static final SubtargetedModuleMethod<IWorldLocation> SCAN = SubtargetedModuleMethod.of(
        "scan", SCANNER_M, IWorldLocation.class,
        "function():ScannedBlock[] -- Get all blocks nearby. Those in chunks which are not loaded are `minecraft:void_air`.",
        ScannerMethods::scan
    );
    private static FutureMethodResult scan(@Nonnull IUnbakedContext<IModuleContainer> unbaked,
                                           @Nonnull IArguments args) throws LuaException {
        ScannerMethodContext ctx = getContext(unbaked);
        return ctx.context.getCostHandler().await(ctx.range.getBulkCost(), () -> {
            // We may have waited for energy, so the module can be gone or somewhere else by now
            ScannerMethodContext current = getContext(unbaked);
            BlockPos pos = current.loc.getPos();
            return FutureMethodResult.result(
                scan(current.loc.getWorld(), pos.getX(), pos.getY(), pos.getZ(), current.range.getRange()));
        });
    }

    /** Get a block without loading its chunk, as that would take a long time (or even generate it). */
    private static BlockState getLoadedBlock(Level world, BlockPos pos) {
        return world.hasChunkAt(pos) ? world.getBlockState(pos) : Blocks.VOID_AIR.defaultBlockState();
    }

    private static List<Map<String, ?>> scan(Level world, int x, int y, int z, int radius) {
        int size = radius * 2 + 1;
        List<Map<String, ?>> result = new ArrayList<>(size * size * size);
        Map<Block, String> names = new IdentityHashMap<>();
        BlockPos.MutableBlockPos subPos = new BlockPos.MutableBlockPos();
        for (int oX = x - radius; oX <= x + radius; oX++) {
            for (int oY = y - radius; oY <= y + radius; oY++) {
                for (int oZ = z - radius; oZ <= z + radius; oZ++) {
                    BlockState block = getLoadedBlock(world, subPos.set(oX, oY, oZ));

                    HashMap<String, Object> data = new HashMap<>(6);
                    data.put("x", oX - x);
                    data.put("y", oY - y);
                    data.put("z", oZ - z);

                    data.put("name", names.computeIfAbsent(block.getBlock(),
                        it -> BuiltInRegistries.BLOCK.getKey(it).toString()));

                    BlockStateMeta.fillBasicMeta(data, block);

                    result.add(data);
                }
            }
        }

        return result;
    }

    public static final SubtargetedModuleMethod<IWorldLocation> GET_BLOCK_META = SubtargetedModuleMethod.of(
        "getBlockMeta", SCANNER_M, IWorldLocation.class,
        "function(x:integer, y:integer, z:integer):BlockMeta -- Get metadata about a single block nearby.",
        ScannerMethods::getBlockMeta
    );
    private static FutureMethodResult getBlockMeta(@Nonnull IUnbakedContext<IModuleContainer> unbaked,
                                                   @Nonnull IArguments args) throws LuaException {
        ScannerMethodContext ctx = getContext(unbaked);
        int radius = ctx.range.getRange();

        int x = assertIntBetween(args, 0, -radius, radius, "X coordinate out of bounds (%s)");
        int y = assertIntBetween(args, 1, -radius, radius, "Y coordinate out of bounds (%s)");
        int z = assertIntBetween(args, 2, -radius, radius, "Z coordinate out of bounds (%s)");

        BlockPos pos = ctx.loc.getPos().offset(x, y, z);
        if (!ctx.loc.getWorld().hasChunkAt(pos)) throw new LuaException("This block is not loaded");

        return FutureMethodResult.result(ctx.context
            .makeChild(new BlockReference(new WorldLocation(ctx.loc.getWorld(), pos)))
            .getMeta());
    }

    private record ScannerMethodContext(IContext<IModuleContainer> context, IWorldLocation loc, RangeInfo range) {}
    private static ScannerMethodContext getContext(@Nonnull IUnbakedContext<IModuleContainer> unbaked) throws LuaException {
        IContext<IModuleContainer> ctx = unbaked.bake();
        IWorldLocation location = fromContext(ctx, IWorldLocation.class, ORIGIN);
        RangeInfo range = fromContext(ctx, RangeInfo.class, SCANNER_S);
        return new ScannerMethodContext(ctx, location, range);
    }
}
