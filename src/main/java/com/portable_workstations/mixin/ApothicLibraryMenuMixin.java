package com.portable_workstations.mixin;

import com.portable_workstations.common.PortableWorkstationsMenuAccess;
import com.portable_workstations.common.PortableWorkstationsVirtualTiles;
import dev.shadowsoffire.apothic_enchanting.library.EnchLibraryContainer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = EnchLibraryContainer.class, remap = false)
public abstract class ApothicLibraryMenuMixin {
    @Inject(method = "stillValid", at = @At("HEAD"), cancellable = true, remap = false)
    private void portableWorkstations$allowVirtualPosition(Player player, CallbackInfoReturnable<Boolean> callbackInfo) {
        if (PortableWorkstationsVirtualTiles.isVirtualPosition(((PortableWorkstationsMenuAccess) this).portableWorkstations$getPos())) {
            callbackInfo.setReturnValue(true);
        }
    }
}
