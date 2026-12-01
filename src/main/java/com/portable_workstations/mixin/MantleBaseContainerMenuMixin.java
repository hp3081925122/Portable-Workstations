package com.portable_workstations.mixin;

import com.portable_workstations.client.PortableWorkstationsTinkersClient;
import com.portable_workstations.common.PortableWorkstationsTinkers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.mantle.inventory.BaseContainerMenu;

@Mixin(value = BaseContainerMenu.class, remap = false)
public abstract class MantleBaseContainerMenuMixin {
    @Shadow @Final protected BlockEntity tile;

    @Inject(method = "getTileEntityFromBuf", at = @At("HEAD"), cancellable = true, remap = false)
    private static <TILE extends BlockEntity> void portableWorkstations$createVirtualTile(
            FriendlyByteBuf buf, Class<TILE> type, CallbackInfoReturnable<TILE> callbackInfo) {
        if (buf == null) {
            return;
        }
        buf.markReaderIndex();
        BlockPos pos = buf.readBlockPos();
        if (PortableWorkstationsTinkers.isVirtualPosition(pos)) {
            TILE virtualTile = DistExecutor.unsafeCallWhenOn(Dist.CLIENT, () -> () -> PortableWorkstationsTinkersClient.createClientTile(pos, type));
            callbackInfo.setReturnValue(virtualTile);
            return;
        }
        buf.resetReaderIndex();
    }

    @Inject(method = {"stillValid", "m_6875_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void portableWorkstations$allowVirtualPosition(Player player, CallbackInfoReturnable<Boolean> callbackInfo) {
        if (this.tile != null && PortableWorkstationsTinkers.isVirtualPosition(this.tile.getBlockPos())) {
            callbackInfo.setReturnValue(true);
        }
    }
}
