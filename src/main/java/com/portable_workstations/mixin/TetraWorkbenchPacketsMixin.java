package com.portable_workstations.mixin;

import com.portable_workstations.common.PortableWorkstationsTetra;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import se.mickelus.tetra.blocks.workbench.WorkbenchContainer;
import se.mickelus.tetra.blocks.workbench.WorkbenchPacketCraft;
import se.mickelus.tetra.blocks.workbench.WorkbenchPacketTweak;
import se.mickelus.tetra.blocks.workbench.WorkbenchPacketUpdate;
import se.mickelus.tetra.blocks.workbench.action.WorkbenchActionPacket;

@Mixin({WorkbenchPacketCraft.class, WorkbenchPacketUpdate.class, WorkbenchPacketTweak.class, WorkbenchActionPacket.class})
public abstract class TetraWorkbenchPacketsMixin {
    @Redirect(
            method = "handle",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;getBlockEntity(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"
            )
    )
    private BlockEntity portableWorkstations$redirectPacketTile(Level level, BlockPos pos, Player player) {
        if (PortableWorkstationsTetra.isVirtualPosition(pos) && player.containerMenu instanceof WorkbenchContainer container) {
            return container.getTileEntity();
        }
        return level.getBlockEntity(pos);
    }
}
