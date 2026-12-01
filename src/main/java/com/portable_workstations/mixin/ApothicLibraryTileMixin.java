package com.portable_workstations.mixin;

import com.portable_workstations.common.PortableWorkstationsVirtualTiles;
import dev.shadowsoffire.apothic_enchanting.library.EnchLibraryTile;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EnchLibraryTile.class, remap = false)
public abstract class ApothicLibraryTileMixin {
    @Inject(method = "depositBook", at = @At("RETURN"), remap = false)
    private void portableWorkstations$saveDeposit(ItemStack book, CallbackInfo callbackInfo) {
        PortableWorkstationsVirtualTiles.notifyTileChanged((BlockEntity) (Object) this);
    }

    @Inject(method = "extractEnchant", at = @At("RETURN"), remap = false)
    private void portableWorkstations$saveExtraction(ItemStack stack, Holder<Enchantment> ench, int level, CallbackInfo callbackInfo) {
        PortableWorkstationsVirtualTiles.notifyTileChanged((BlockEntity) (Object) this);
    }
}
