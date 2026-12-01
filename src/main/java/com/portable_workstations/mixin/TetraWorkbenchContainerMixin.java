package com.portable_workstations.mixin;

import com.portable_workstations.client.PortableWorkstationsTetraClient;
import com.portable_workstations.common.PortableWorkstationsTetra;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import se.mickelus.tetra.blocks.workbench.WorkbenchContainer;
import se.mickelus.tetra.blocks.workbench.WorkbenchTile;

@Mixin(value = WorkbenchContainer.class, remap = false)
public abstract class TetraWorkbenchContainerMixin {
    @Shadow private WorkbenchTile workbench;

    @Inject(method = "create", at = @At("HEAD"), cancellable = true, remap = false)
    private static void portableWorkstations$createVirtualContainer(
            int windowId, BlockPos pos, Inventory inv, CallbackInfoReturnable<WorkbenchContainer> callbackInfo) {
        if (PortableWorkstationsTetra.isVirtualPosition(pos)) {
            WorkbenchTile virtualTile = PortableWorkstationsTetraClient.createClientTile(pos);
            if (virtualTile != null) {
                callbackInfo.setReturnValue(new WorkbenchContainer(windowId, virtualTile, inv, Minecraft.getInstance().player));
            }
        }
    }

    @Inject(method = {"stillValid", "m_6875_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void portableWorkstations$allowVirtualPosition(Player player, CallbackInfoReturnable<Boolean> callbackInfo) {
        if (this.workbench != null && PortableWorkstationsTetra.isVirtualPosition(this.workbench.getBlockPos())) {
            callbackInfo.setReturnValue(true);
        }
    }
}
