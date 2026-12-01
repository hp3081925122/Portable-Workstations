package com.portable_workstations.mixin;

import com.aetherteam.aether.blockentity.AbstractAetherFurnaceBlockEntity;
import com.portable_workstations.common.PortableAetherMarker;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 拦截便携天境祭坛与冷冻机后台 tick 及槽位更新时的真实世界方块与同步调用。
 */
@Mixin(AbstractAetherFurnaceBlockEntity.class)
public abstract class AetherFurnaceBlockEntityMixin extends BlockEntity {
    protected AetherFurnaceBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Redirect(
            method = "serverTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"
            )
    )
    private static boolean portableWorkstations$skipPortableSetBlock(
            Level level, BlockPos pos, BlockState state, int flags,
            Level tickLevel, BlockPos tickPos, BlockState tickState, AbstractAetherFurnaceBlockEntity blockEntity) {
        if (blockEntity instanceof PortableAetherMarker) {
            return false;
        }
        return level.setBlock(pos, state, flags);
    }

    @Redirect(
            method = "serverTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/aetherteam/aether/blockentity/AbstractAetherFurnaceBlockEntity;setChanged(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V"
            )
    )
    private static void portableWorkstations$skipPortableSetChanged(
            Level level, BlockPos pos, BlockState state,
            Level tickLevel, BlockPos tickPos, BlockState tickState, AbstractAetherFurnaceBlockEntity blockEntity) {
        if (blockEntity instanceof PortableAetherMarker) {
            return;
        }
        BlockEntity.setChanged(level, pos, state);
    }

    @Redirect(
            method = "setItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;sendBlockUpdated(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;I)V"
            )
    )
    private void portableWorkstations$skipPortableSendBlockUpdated(
            Level level, BlockPos pos, BlockState oldState, BlockState newState, int flags) {
        if ((Object) this instanceof PortableAetherMarker) {
            return;
        }
        level.sendBlockUpdated(pos, oldState, newState, flags);
    }
}
