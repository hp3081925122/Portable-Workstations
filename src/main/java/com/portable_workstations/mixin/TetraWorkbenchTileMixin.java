package com.portable_workstations.mixin;

import com.portable_workstations.common.PortableWorkstationsTetra;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import se.mickelus.tetra.blocks.workbench.WorkbenchTile;

@Mixin(WorkbenchTile.class)
public abstract class TetraWorkbenchTileMixin {
    @Inject(method = {"setChanged", "m_6596_"}, at = @At("RETURN"), remap = false)
    private void portableWorkstations$saveTileChanged(CallbackInfo callbackInfo) {
        PortableWorkstationsTetra.tileChanged((WorkbenchTile) (Object) this);
    }

    @Redirect(
            method = {"getAvailableActions", "performAction"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"
            ),
            require = 0
    )
    private BlockState portableWorkstations$redirectGetBlockState(Level level, BlockPos pos) {
        WorkbenchTile self = (WorkbenchTile) (Object) this;
        if (PortableWorkstationsTetra.isVirtualPosition(pos) && pos.equals(self.getBlockPos())) {
            return self.getBlockState();
        }
        return level.getBlockState(pos);
    }
}
