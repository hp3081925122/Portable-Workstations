package com.portable_workstations.client;

import com.portable_workstations.common.PortableWorkstationsTetra;
import com.portable_workstations.common.WorkstationType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import se.mickelus.tetra.blocks.workbench.WorkbenchContainer;
import se.mickelus.tetra.blocks.workbench.WorkbenchTile;

public final class PortableWorkstationsTetraClient {
    private PortableWorkstationsTetraClient() {
    }

    public static WorkbenchTile createClientTile(BlockPos pos) {
        Minecraft minecraft = Minecraft.getInstance();
        return PortableWorkstationsTetra.createClientTile(pos, minecraft.level);
    }

    public static void applyWorkbenchState() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || !(minecraft.player.containerMenu instanceof WorkbenchContainer container)) {
            return;
        }
        WorkbenchTile tile = container.getTileEntity();
        if (tile == null) {
            return;
        }
        WorkstationType type = PortableWorkstationsTetra.virtualType(tile.getBlockPos());
        if (type == null) {
            return;
        }
        ItemStack stack = PortableWorkstationsTetra.clientStack(type);
        CompoundTag state = BlockItem.getBlockEntityData(stack);
        if (state != null) {
            tile.load(state);
            container.updateSlots();
        }
    }
}
