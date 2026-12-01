package com.portable_workstations.mixin;

import com.portable_workstations.common.PortableWorkstationsApotheosis;
import dev.shadowsoffire.apotheosis.ench.library.EnchLibraryTile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EnchLibraryTile.class, remap = false)
public abstract class ApotheosisLibraryTileMixin {
    @Inject(method = "depositBook", at = @At("RETURN"), remap = false)
    private void portableWorkstations$saveDeposit(ItemStack book, CallbackInfo callbackInfo) {
        PortableWorkstationsApotheosis.libraryChanged((EnchLibraryTile) (Object) this);
    }

    @Inject(method = "extractEnchant", at = @At("RETURN"), remap = false)
    private void portableWorkstations$saveExtraction(ItemStack stack, Enchantment enchantment, int level, CallbackInfo callbackInfo) {
        PortableWorkstationsApotheosis.libraryChanged((EnchLibraryTile) (Object) this);
    }
}
