package com.portable_workstations.mixin;

import com.portable_workstations.common.PortableWorkstationsIronsSpellbooks;
import io.redspace.ironsspellbooks.gui.scroll_forge.ScrollForgeMenu;
import io.redspace.ironsspellbooks.network.ScrollForgeSelectSpellPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Supplier;

@Mixin(value = ScrollForgeSelectSpellPacket.class, remap = false)
public abstract class IronsScrollForgeSelectSpellPacketMixin {
    @Shadow @Final private BlockPos pos;
    @Shadow @Final private String spellId;

    @Inject(method = "handle", at = @At("HEAD"), cancellable = true, remap = false)
    private void portableWorkstations$handleVirtualScrollForge(
            Supplier<NetworkEvent.Context> supplier, CallbackInfoReturnable<Boolean> callbackInfo) {
        if (!PortableWorkstationsIronsSpellbooks.isVirtualPosition(this.pos)) {
            return;
        }
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer sender = context.getSender();
            if (sender != null && sender.containerMenu instanceof ScrollForgeMenu menu
                    && menu.blockEntity != null
                    && this.pos.equals(menu.blockEntity.getBlockPos())) {
                menu.blockEntity.setRecipeSpell(this.spellId);
            }
        });
        callbackInfo.setReturnValue(true);
    }
}
