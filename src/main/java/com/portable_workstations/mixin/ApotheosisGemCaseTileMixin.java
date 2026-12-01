package com.portable_workstations.mixin;

import com.portable_workstations.common.PortableWorkstationsVirtualTiles;
import dev.shadowsoffire.apotheosis.socket.gem.Gem;
import dev.shadowsoffire.apotheosis.socket.gem.Purity;
import dev.shadowsoffire.apotheosis.socket.gem.storage.GemCaseTile;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = GemCaseTile.class, remap = false)
public abstract class ApotheosisGemCaseTileMixin {
    @Inject(method = "depositGem", at = @At("RETURN"), remap = false)
    private void portableWorkstations$saveDeposit(ItemStack gem, CallbackInfo callbackInfo) {
        PortableWorkstationsVirtualTiles.notifyTileChanged((BlockEntity) (Object) this);
    }

    @Inject(method = "extractGem", at = @At("RETURN"), remap = false)
    private void portableWorkstations$saveExtraction(DynamicHolder<Gem> gem, Purity purity, int count, CallbackInfoReturnable<ItemStack> callbackInfo) {
        PortableWorkstationsVirtualTiles.notifyTileChanged((BlockEntity) (Object) this);
    }

    @Inject(method = "upgradeGem", at = @At("RETURN"), remap = false)
    private void portableWorkstations$saveUpgrade(DynamicHolder<Gem> gem, Purity purity, Container matInv, CallbackInfoReturnable<Boolean> callbackInfo) {
        PortableWorkstationsVirtualTiles.notifyTileChanged((BlockEntity) (Object) this);
    }
}
