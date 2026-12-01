package com.portable_workstations.mixin;

import com.portable_workstations.common.PortableWorkstationsIronsSpellbooks;
import io.redspace.ironsspellbooks.gui.scroll_forge.ScrollForgeMenu;
import io.redspace.ironsspellbooks.network.ScrollForgeSelectSpellPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ScrollForgeSelectSpellPacket.class, remap = false)
public abstract class IronsScrollForgeSelectSpellPacketMixin {
    @Shadow @Final private BlockPos pos;
    @Shadow @Final private String spellId;

    @Inject(method = "handle", at = @At("HEAD"), cancellable = true, remap = false)
    private static void portableWorkstations$handleVirtualScrollForge(
            ScrollForgeSelectSpellPacket packet, IPayloadContext context, CallbackInfo callbackInfo) {
        IronsScrollForgeSelectSpellPacketMixin self = (IronsScrollForgeSelectSpellPacketMixin) (Object) packet;
        BlockPos targetPos = self.pos;
        if (!PortableWorkstationsIronsSpellbooks.isScrollForgeVirtualPos(targetPos)) {
            return;
        }
        String selectedSpellId = self.spellId;
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player.containerMenu instanceof ScrollForgeMenu menu
                    && menu.blockEntity != null
                    && targetPos.equals(menu.blockEntity.getBlockPos())) {
                menu.blockEntity.setRecipeSpell(selectedSpellId);
            }
        });
        callbackInfo.cancel();
    }
}
