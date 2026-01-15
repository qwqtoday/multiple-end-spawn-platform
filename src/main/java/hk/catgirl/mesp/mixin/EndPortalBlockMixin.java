package hk.catgirl.mesp.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndPortalBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(EndPortalBlock.class)
public class EndPortalBlockMixin {
    @ModifyVariable(
            method = "getPortalDestination",
            at = @At(value = "STORE", ordinal = 0),
            ordinal = 1
    )
    private BlockPos modifyEndPortalDestination(
            BlockPos value,
            @Local(argsOnly = true) ServerLevel serverLevel,
            @Local(argsOnly = true) BlockPos portalPos

    ) {
        ResourceKey<Level> resourceKey = serverLevel.dimension() == Level.END ? Level.OVERWORLD : Level.END;
        boolean bl = resourceKey == Level.END;
        System.out.println(bl);
        return bl ? findCenterEndPortalBlock(serverLevel, portalPos) : value;
    }

    @Unique
    private BlockPos findCenterEndPortalBlock(ServerLevel level, BlockPos startPos) {
        int portalBlockCount = 0;
        BlockPos sumPos = BlockPos.ZERO;

        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                BlockPos p = startPos.offset(dx, 0, dz);
                if (level.getBlockState(p).getBlock() == Blocks.END_PORTAL) {
                    portalBlockCount++;
                    sumPos = sumPos.offset(p.getX(), 0, p.getZ());
                }
            }
        }

        if (portalBlockCount == 0) {
            return startPos;
        }

        int cx = Math.round((float) sumPos.getX() / portalBlockCount);
        int cz = Math.round((float) sumPos.getZ() / portalBlockCount);

        return new BlockPos(cx, 64, cz);
    }
}
