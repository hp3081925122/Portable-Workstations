package com.portable_workstations.mixin;

import com.portable_workstations.common.PortableWorkstationsMenuAccess;
import com.portable_workstations.common.PortableWorkstationsVirtualTiles;
import dev.shadowsoffire.placebo.menu.BlockEntityMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BlockEntityMenu.class, remap = false)
public abstract class BlockEntityMenuMixin implements PortableWorkstationsMenuAccess {
    @Shadow @Final protected BlockEntity tile;
    @Shadow @Final protected BlockPos pos;

    @Override
    public BlockPos portableWorkstations$getPos() {
        return this.pos;
    }

    @Override
    public BlockEntity portableWorkstations$getTile() {
        return this.tile;
    }

    @Redirect(
            method = "<init>",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;getBlockEntity(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"
            ),
            remap = false
    )
    private BlockEntity portableWorkstations$redirectGetBlockEntity(Level level, BlockPos pos) {
        if (PortableWorkstationsVirtualTiles.isVirtualPosition(pos)) {
            BlockEntity virtualTile = PortableWorkstationsVirtualTiles.consumeVirtualTile(pos, level);
            if (virtualTile != null) {
                return virtualTile;
            }
        }
        return level.getBlockEntity(pos);
    }

    @Inject(method = "stillValid", at = @At("HEAD"), cancellable = true, remap = false)
    private void portableWorkstations$allowVirtualPosition(Player player, CallbackInfoReturnable<Boolean> callbackInfo) {
        if (PortableWorkstationsVirtualTiles.isVirtualPosition(this.pos)) {
            callbackInfo.setReturnValue(true);
        }
    }
}
