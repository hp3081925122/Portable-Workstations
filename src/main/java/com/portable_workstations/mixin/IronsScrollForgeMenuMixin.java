package com.portable_workstations.mixin;

import com.portable_workstations.common.PortableWorkstationsIronsSpellbooks;
import io.redspace.ironsspellbooks.block.scroll_forge.ScrollForgeTile;
import io.redspace.ironsspellbooks.gui.scroll_forge.ScrollForgeMenu;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ScrollForgeMenu.class, remap = false)
public abstract class IronsScrollForgeMenuMixin {
    @Shadow @Final public ScrollForgeTile blockEntity;

    @Inject(method = {"stillValid", "m_6875_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void portableWorkstations$allowVirtualPosition(Player player, CallbackInfoReturnable<Boolean> callbackInfo) {
        if (this.blockEntity != null && PortableWorkstationsIronsSpellbooks.isVirtualPosition(this.blockEntity.getBlockPos())) {
            callbackInfo.setReturnValue(true);
        }
    }
}
