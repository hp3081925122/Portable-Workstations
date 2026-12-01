package com.portable_workstations.mixin;

import com.portable_workstations.Portable_workstations;
import com.portable_workstations.common.PortableBrewingStandBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BrewingStandBlockEntity.class)
public abstract class BrewingStandBlockEntityMixin {
    @Redirect(
            method = "serverTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"
            )
    )
    private static boolean portableWorkstations$skipPortableSetBlock(
            Level level, BlockPos pos, BlockState state, int flags,
            Level tickLevel, BlockPos tickPos, BlockState tickState, BrewingStandBlockEntity blockEntity) {
        if (blockEntity instanceof PortableBrewingStandBlockEntity) {
            Portable_workstations.LOGGER.debug("Skipped world setBlock for portable brewing stand at {}", pos);
            return false;
        }
        return level.setBlock(pos, state, flags);
    }
}
