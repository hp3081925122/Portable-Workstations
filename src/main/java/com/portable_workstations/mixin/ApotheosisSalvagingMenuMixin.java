package com.portable_workstations.mixin;

import com.portable_workstations.common.PortableWorkstationsApotheosis;
import com.portable_workstations.common.PortableWorkstationsMenuAccess;
import dev.shadowsoffire.apotheosis.adventure.affix.salvaging.SalvagingMenu;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SalvagingMenu.class, remap = false)
public abstract class ApotheosisSalvagingMenuMixin {
    @Inject(method = {"stillValid", "m_6875_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void portableWorkstations$allowVirtualPosition(Player player, CallbackInfoReturnable<Boolean> callbackInfo) {
        if (PortableWorkstationsApotheosis.isVirtualPosition(((PortableWorkstationsMenuAccess) this).portableWorkstations$getPos())) {
            callbackInfo.setReturnValue(true);
        }
    }
}
