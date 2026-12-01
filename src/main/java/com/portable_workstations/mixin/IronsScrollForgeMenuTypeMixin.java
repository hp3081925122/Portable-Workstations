package com.portable_workstations.mixin;

import com.portable_workstations.common.PortableWorkstationsIronsSpellbooks;
import io.redspace.ironsspellbooks.block.scroll_forge.ScrollForgeTile;
import io.redspace.ironsspellbooks.gui.scroll_forge.ScrollForgeMenu;
import io.redspace.ironsspellbooks.registries.MenuRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MenuType.class, remap = false)
public abstract class IronsScrollForgeMenuTypeMixin {
    @Inject(
            method = "create(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/network/RegistryFriendlyByteBuf;)Lnet/minecraft/world/inventory/AbstractContainerMenu;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void portableWorkstations$createVirtualScrollForgeMenu(
            int windowId, Inventory playerInv, RegistryFriendlyByteBuf extraData, CallbackInfoReturnable<AbstractContainerMenu> callbackInfo) {
        if ((Object) this != MenuRegistry.SCROLL_FORGE_MENU.get() || extraData == null || extraData.readableBytes() < Long.BYTES) {
            return;
        }
        extraData.markReaderIndex();
        BlockPos pos = extraData.readBlockPos();
        if (PortableWorkstationsIronsSpellbooks.isScrollForgeVirtualPos(pos)) {
            ScrollForgeTile virtualTile = PortableWorkstationsIronsSpellbooks.createClientScrollForgeTile(pos, playerInv.player.level());
            if (virtualTile != null) {
                callbackInfo.setReturnValue(new ScrollForgeMenu(windowId, playerInv, virtualTile));
                return;
            }
        }
        extraData.resetReaderIndex();
    }
}
