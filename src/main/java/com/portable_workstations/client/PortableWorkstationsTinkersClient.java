package com.portable_workstations.client;

import com.portable_workstations.common.PortableWorkstationsTinkers;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class PortableWorkstationsTinkersClient {
    private PortableWorkstationsTinkersClient() {
    }

    public static <T extends BlockEntity> T createClientTile(BlockPos pos, Class<T> expectedClass) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return null;
        }
        BlockEntity tile = PortableWorkstationsTinkers.createClientTile(pos, minecraft.level);
        return expectedClass.isInstance(tile) ? expectedClass.cast(tile) : null;
    }
}
