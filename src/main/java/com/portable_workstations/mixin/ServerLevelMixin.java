package com.portable_workstations.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @Inject(method = "sendBlockUpdated", at = @At("HEAD"), cancellable = true)
    private void portableWorkstations$skipVirtualBlockUpdate(BlockPos pos, BlockState oldState, BlockState newState, int flags, CallbackInfo callbackInfo) {
        if (pos != null && pos.getY() == -65 && pos.getZ() == 0 && pos.getX() < 0 && pos.getX() >= -64) {
            callbackInfo.cancel();
        }
    }
}
